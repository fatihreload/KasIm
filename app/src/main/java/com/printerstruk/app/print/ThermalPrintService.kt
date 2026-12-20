package com.printerstruk.app.print

import android.annotation.SuppressLint
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import android.print.PrintJobId
import android.print.PrinterCapabilitiesInfo
import android.print.PrinterId
import android.print.PrinterInfo
import android.printservice.PrintJob
import android.printservice.PrintService
import android.printservice.PrinterDiscoverySession
import com.printerstruk.app.Prefs
import com.printerstruk.app.printer.BluetoothUtils
import com.printerstruk.app.printer.EscPosBuilder
import com.printerstruk.app.printer.PageProcessor
import com.printerstruk.app.printer.Paper
import com.printerstruk.app.printer.PrinterConnection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Collections

/**
 * Layanan cetak Android. Dengan layanan ini, printer Bluetooth muncul di menu Cetak
 * milik Chrome dan aplikasi lain (Bagikan > Cetak).
 *
 * Alurnya: Android mengirim dokumen PDF → dirender per halaman → ruang kosong dibuang →
 * diubah menjadi hitam-putih → dikirim ke printer dengan perintah ESC/POS.
 */
class ThermalPrintService : PrintService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val cancelledJobs: MutableSet<PrintJobId> = Collections.synchronizedSet(HashSet())
    @Volatile private var activeJobId: PrintJobId? = null

    override fun onCreatePrinterDiscoverySession(): PrinterDiscoverySession = ThermalDiscoverySession(this)

    override fun onRequestCancelPrintJob(printJob: PrintJob) {
        cancelledJobs.add(printJob.id)
        // Bila pekerjaan ini sedang mengirim data ke printer, putuskan agar tidak tersangkut selamanya.
        if (activeJobId == printJob.id) PrinterConnection.abortWrite()
        if (printJob.isQueued || printJob.isStarted) printJob.cancel()
    }

    override fun onPrintJobQueued(printJob: PrintJob) {
        if (!printJob.isQueued) return
        printJob.start()

        // Semua data PrintJob wajib dibaca di thread utama.
        val prefs = Prefs(this)
        val jobId = printJob.id
        val info = printJob.info
        val address = info.printerId?.localId
        val media = info.attributes.mediaSize
        val paper = paperForMedia(media?.id) ?: prefs.paper
        // Bagian lebar halaman yang dipakai Chrome untuk margin 1 cm (dibuang saat mencetak).
        val pageWidthMm = (media?.widthMils ?: 0) / MILS_PER_MM
        val marginFraction = if (pageWidthMm > 30.0) CHROME_MARGIN_MM / pageWidthMm else 0.0
        val copies = info.copies.coerceIn(1, 10)
        val data: ParcelFileDescriptor? = printJob.document.data
        val autoCrop = prefs.chromeAutoCrop
        val dither = prefs.chromeDither

        if (address == null || data == null) {
            data?.close()
            printJob.fail("Dokumen atau printer tidak ditemukan.")
            return
        }

        scope.launch {
            val error: String? = withContext(PrinterConnection.dispatcher) {
                try {
                    printDocument(jobId, data, address, paper, copies, autoCrop, dither, marginFraction)
                    null
                } catch (e: Exception) {
                    e.message ?: "Gagal mencetak."
                } catch (e: OutOfMemoryError) {
                    "Memori HP tidak cukup. Pilih ukuran kertas \"pendek\" lalu coba lagi."
                }
            }
            if (printJob.isCancelled || printJob.isCompleted || printJob.isFailed) {
                cancelledJobs.remove(jobId)
                return@launch
            }
            if (cancelledJobs.remove(jobId)) {
                printJob.cancel()
            } else if (error == null) {
                printJob.complete()
            } else {
                printJob.fail(error)
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    /** Dijalankan di thread printer (bukan thread utama). */
    @Throws(IOException::class)
    private fun printDocument(
        jobId: PrintJobId,
        data: ParcelFileDescriptor,
        address: String,
        paper: Paper,
        copies: Int,
        autoCrop: Boolean,
        dither: Boolean,
        marginFraction: Double
    ) {
        // 1. Simpan PDF ke file sementara (PdfRenderer butuh file yang bisa dibaca bolak-balik).
        val pdf = File.createTempFile("cetak", ".pdf", cacheDir)
        activeJobId = jobId
        try {
            ParcelFileDescriptor.AutoCloseInputStream(data).use { input ->
                FileOutputStream(pdf).use { output -> input.copyTo(output) }
            }

            // 2. Render setiap halaman (2x lebih tajam), olah, lalu susun perintah ESC/POS.
            val builder = EscPosBuilder().init()
            var pages = 0
            val renderWidth = paper.dots * 2
            val marginPx = (renderWidth * marginFraction).toInt()
            PdfRasterizer.renderPages(pdf, renderWidth) { gray ->
                val image = PageProcessor.process(gray, paper.dots, autoCrop, dither, marginPx)
                if (image != null) {
                    builder.image(image)
                    pages++
                }
                !cancelledJobs.contains(jobId)
            }
            if (cancelledJobs.contains(jobId)) return
            if (pages == 0) throw IOException("Dokumen kosong, tidak ada yang dicetak.")
            builder.feed(4)
            val bytes = builder.build()

            // 3. Kirim ke printer.
            sendToPrinter(address, bytes, copies)
        } finally {
            activeJobId = null
            pdf.delete()
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendToPrinter(address: String, bytes: ByteArray, copies: Int) {
        if (!BluetoothUtils.hasPermission(this)) {
            throw IOException("Izin Bluetooth belum diberikan. Buka aplikasi Kasir Pintar sekali untuk mengizinkan.")
        }
        val adapter = BluetoothUtils.adapter(this) ?: throw IOException("HP ini tidak memiliki Bluetooth.")
        if (!adapter.isEnabled) throw IOException("Bluetooth mati. Nyalakan Bluetooth lalu coba lagi.")

        val reused = PrinterConnection.isConnected && PrinterConnection.deviceAddress == address
        var openedHere = !reused
        if (reused) {
            // Sambungan milik KasIm bisa sudah basi (printer sempat mati atau tidur). Uji dulu dengan perintah
            // reset kecil; bila gagal, sambung ulang. Perintah ini belum mencetak apa pun, jadi aman diulang.
            try {
                PrinterConnection.write(byteArrayOf(0x1B, 0x40))
            } catch (e: IOException) {
                PrinterConnection.disconnect()
                openedHere = true
            }
        }
        if (openedHere) {
            val device = try {
                adapter.getRemoteDevice(address)
            } catch (e: IllegalArgumentException) {
                throw IOException("Alamat printer tidak valid.")
            }
            try {
                PrinterConnection.connect(adapter, device)
            } catch (e: IOException) {
                throw IOException("Tidak bisa terhubung ke printer. Pastikan printer menyala dan tidak dipakai HP lain.")
            }
        }
        try {
            repeat(copies) { PrinterConnection.write(bytes) }
        } catch (e: IOException) {
            PrinterConnection.disconnect()
            throw IOException("Koneksi ke printer terputus saat mencetak. Cek kertas, tutup printer, dan baterai, lalu coba lagi.")
        }
        if (openedHere) {
            // Beri waktu data terkirim penuh sebelum koneksi ditutup, agar printer bisa dipakai aplikasi lain.
            Thread.sleep((1500L + bytes.size.toLong() * copies / 10).coerceAtMost(8000L))
            PrinterConnection.disconnect()
        }
    }

    companion object {
        private const val MILS_PER_MM = 1000.0 / 25.4

        /** Chrome selalu menambah margin 1 cm di kiri & kanan halaman. */
        private const val CHROME_MARGIN_MM = 10

        fun paperForMedia(mediaId: String?): Paper? = when {
            mediaId == null -> null
            mediaId.startsWith("PS80") -> Paper.MM80
            mediaId.startsWith("PS58") -> Paper.MM58
            else -> null
        }

        /**
         * Ukuran kertas yang ditawarkan ke Chrome.
         * Lebar halaman = lebar cetak + margin Chrome (2 x 1 cm), sehingga area isi halaman
         * sama dengan lebar cetak printer (58 mm → 48 mm). Margin itu dibuang lagi saat mencetak,
         * jadi hasil cetak berukuran asli. Panjang halaman tidak masalah karena ruang kosong dibuang.
         */
        fun mediaSizes(paper: Paper): List<PrintAttributes.MediaSize> {
            val prefix = if (paper == Paper.MM80) "PS80" else "PS58"
            val normal = mils(paper.printableMm + 2 * CHROME_MARGIN_MM)
            val small = mils(paper.printableMm + 2 * CHROME_MARGIN_MM + 20)
            return listOf(
                // Tinggi halaman harus cukup panjang untuk dokumen web. Nilai lama 600 mils
                // hanya sekitar 15 mm sehingga Chrome memecah/memotong halaman menjadi
                // potongan sangat pendek dan sebagian dokumen tidak tercetak.
                PrintAttributes.MediaSize("${prefix}_STD", "Struk ${paper.label}", normal, mils(10000)),
                PrintAttributes.MediaSize("${prefix}_PENDEK", "Struk ${paper.label} (pendek)", normal, mils(3000)),
                PrintAttributes.MediaSize("${prefix}_KECIL", "Struk ${paper.label} (tulisan kecil)", small, mils(10000))
            )
        }

        private fun mils(mm: Int): Int = (mm * MILS_PER_MM).toInt()
    }
}

/** Mencari printer untuk menu Cetak: printer Bluetooth yang sudah dipasangkan dan printer pilihan di aplikasi. */
class ThermalDiscoverySession(private val service: ThermalPrintService) : PrinterDiscoverySession() {

    override fun onStartPrinterDiscovery(priorityList: List<PrinterId>) {
        val printers = buildPrinters(withCapabilities = false)
        if (printers.isNotEmpty()) addPrinters(printers)
    }

    override fun onStopPrinterDiscovery() {}

    override fun onValidatePrinters(printerIds: List<PrinterId>) {}

    override fun onStartPrinterStateTracking(printerId: PrinterId) {
        // Saat printer dipilih di menu Cetak, Android meminta detail kemampuan printer.
        val info = buildPrinters(withCapabilities = true).firstOrNull { it.id == printerId }
        if (info != null) addPrinters(listOf(info))
    }

    override fun onStopPrinterStateTracking(printerId: PrinterId) {}

    override fun onDestroy() {}

    private fun buildPrinters(withCapabilities: Boolean): List<PrinterInfo> {
        val prefs = Prefs(service)
        val saved = prefs.lastPrinter
        val devices = BluetoothUtils.pairedDevices(service)
            .filter { BluetoothUtils.looksLikePrinter(it) || it.address == saved }
        return devices.map { device ->
            val id = service.generatePrinterId(device.address)
            val builder = PrinterInfo.Builder(id, BluetoothUtils.displayName(device), PrinterInfo.STATUS_IDLE)
                .setDescription("KasIm · Bluetooth · ${prefs.paper.label}")
            if (withCapabilities) builder.setCapabilities(capabilities(id, prefs.paper))
            builder.build()
        }
    }

    private fun capabilities(id: PrinterId, paper: Paper): PrinterCapabilitiesInfo {
        val builder = PrinterCapabilitiesInfo.Builder(id)
        ThermalPrintService.mediaSizes(paper).forEachIndexed { i, size -> builder.addMediaSize(size, i == 0) }
        builder.addResolution(PrintAttributes.Resolution("R203", "203 dpi", 203, 203), true)
        builder.setColorModes(PrintAttributes.COLOR_MODE_MONOCHROME, PrintAttributes.COLOR_MODE_MONOCHROME)
        builder.setMinMargins(PrintAttributes.Margins.NO_MARGINS)
        return builder.build()
    }
}
