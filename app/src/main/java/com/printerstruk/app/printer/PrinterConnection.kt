package com.printerstruk.app.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.os.SystemClock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import java.io.IOException
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/**
 * Koneksi Bluetooth Classic (SPP) ke printer thermal.
 * Semua operasi bersifat blocking, jadi jalankan di [dispatcher] (satu thread khusus printer)
 * agar pekerjaan cetak tidak saling bertabrakan.
 * Izin BLUETOOTH_CONNECT diperiksa oleh MainActivity sebelum memanggil method di sini.
 */
@SuppressLint("MissingPermission")
object PrinterConnection {

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private const val CHUNK_SIZE = 512
    private const val CHUNK_DELAY_MS = 20L

    // Data besar (gambar) dikirim lebih pelan supaya buffer printer murah tidak meluap dan membuang data.
    private const val BIG_DATA_BYTES = 4096
    private const val BIG_CHUNK_SIZE = 192
    private const val BIG_CHUNK_DELAY_MS = 18L
    private const val SETTLE_MS = 150L

    val dispatcher: CoroutineDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()

    // Pengiriman yang tersangkut (printer berhenti membaca: kertas habis, tutup terbuka, mati di tengah jalan)
    // akan memblokir thread printer dan semua cetakan sesudahnya. Pengawas ini memutus koneksi bila tidak
    // ada kemajuan selama [WRITE_STALL_MS], sehingga pekerjaan gagal dengan pesan jelas dan antrean bebas lagi.
    private const val WRITE_STALL_MS = 20_000L
    private val watchdog: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "printer-watchdog").apply { isDaemon = true }
    }
    @Volatile private var writing = false
    @Volatile private var lastProgressAt = 0L

    @Volatile private var socket: BluetoothSocket? = null
    @Volatile private var output: OutputStream? = null

    @Volatile var deviceName: String? = null
        private set
    @Volatile var deviceAddress: String? = null
        private set

    val isConnected: Boolean get() = socket != null && output != null

    @Throws(IOException::class)
    fun connect(adapter: BluetoothAdapter?, device: BluetoothDevice) {
        disconnect()
        try {
            adapter?.cancelDiscovery()
        } catch (ignored: SecurityException) {
            // Di Android 12+ butuh izin SCAN; tidak wajib, jadi diabaikan.
        }

        // Beberapa printer hanya mau salah satu cara koneksi, jadi dicoba bergantian.
        val attempts = listOf<() -> BluetoothSocket>(
            { device.createRfcommSocketToServiceRecord(SPP_UUID) },
            { device.createInsecureRfcommSocketToServiceRecord(SPP_UUID) },
            {
                device.javaClass
                    .getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                    .invoke(device, 1) as BluetoothSocket
            }
        )

        var lastError: Exception? = null
        for (create in attempts) {
            var s: BluetoothSocket? = null
            try {
                s = create()
                s.connect()
                socket = s
                output = s.outputStream
                deviceName = device.name ?: device.address
                deviceAddress = device.address
                return
            } catch (e: Exception) {
                lastError = e
                try {
                    s?.close()
                } catch (ignored: IOException) {
                }
            }
        }
        throw IOException("Gagal terhubung ke printer", lastError)
    }

    /** Mengirim data sedikit demi sedikit agar buffer printer tidak meluap. */
    @Throws(IOException::class)
    fun write(data: ByteArray) {
        val out = output ?: throw IOException("Printer belum terhubung")
        val big = data.size > BIG_DATA_BYTES
        val chunk = if (big) BIG_CHUNK_SIZE else CHUNK_SIZE
        val delay = if (big) BIG_CHUNK_DELAY_MS else CHUNK_DELAY_MS
        lastProgressAt = SystemClock.elapsedRealtime()
        writing = true
        val guard = watchdog.scheduleWithFixedDelay({
            if (writing && SystemClock.elapsedRealtime() - lastProgressAt > WRITE_STALL_MS) abortWrite()
        }, 2, 2, TimeUnit.SECONDS)
        try {
            var offset = 0
            while (offset < data.size) {
                val len = minOf(chunk, data.size - offset)
                out.write(data, offset, len)
                out.flush()
                lastProgressAt = SystemClock.elapsedRealtime()
                offset += len
                if (offset < data.size) Thread.sleep(delay)
            }
            // Beri printer waktu menghabiskan buffer sebelum pekerjaan berikutnya / koneksi ditutup.
            if (big) Thread.sleep(SETTLE_MS)
        } finally {
            writing = false
            guard.cancel(false)
        }
    }

    /**
     * Memutus paksa koneksi bila sedang ada pengiriman data, sehingga pengiriman yang tersangkut
     * langsung gagal (IOException) dan thread printer bebas lagi. Aman dipanggil dari thread mana pun.
     */
    fun abortWrite() {
        if (!writing) return
        try {
            socket?.close()
        } catch (ignored: IOException) {
        }
    }

    fun disconnect() {
        try {
            output?.close()
        } catch (ignored: IOException) {
        }
        try {
            socket?.close()
        } catch (ignored: IOException) {
        }
        output = null
        socket = null
        deviceName = null
        deviceAddress = null
    }
}
