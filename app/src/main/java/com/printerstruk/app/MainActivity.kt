package com.printerstruk.app

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.speech.RecognizerIntent
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.graphics.BitmapFactory
import android.database.Cursor
import android.provider.OpenableColumns
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.print.PrintManager
import android.text.InputFilter
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.Button
import androidx.core.content.FileProvider
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.card.MaterialCardView
import com.printerstruk.app.IconAlertDialogBuilder as MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.android.material.textfield.TextInputLayout
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions
import com.printerstruk.app.activation.ActivationActivity
import com.printerstruk.app.activation.LicenseManager
import com.printerstruk.app.customer.Customer
import com.printerstruk.app.customer.CustomerSearch
import com.printerstruk.app.customer.CustomerStats
import com.printerstruk.app.customer.CustomerStatsCalc
import com.printerstruk.app.customer.CustomerStore
import com.printerstruk.app.customer.EvidencePhotoStore
import com.printerstruk.app.debt.Debt
import com.printerstruk.app.debt.DebtStore
import com.printerstruk.app.management.SupplierDebtStore
import com.printerstruk.app.management.SupplierDebt
import com.printerstruk.app.management.Expense
import com.printerstruk.app.management.ExpenseStore
import com.printerstruk.app.management.StockMovementStore
import com.printerstruk.app.management.LostItem
import com.printerstruk.app.management.LostItemStore
import com.printerstruk.app.management.StockCheckEntry
import com.printerstruk.app.management.StockCheckRecord
import com.printerstruk.app.management.StockCheckStore
import com.printerstruk.app.management.ReturnItem
import com.printerstruk.app.management.PendingItem
import com.printerstruk.app.management.PendingMatch
import com.printerstruk.app.management.PendingOrder
import com.printerstruk.app.management.PendingOrderStore
import com.printerstruk.app.management.CashFloatDay
import com.printerstruk.app.management.CashCalc
import com.printerstruk.app.management.ActivityLogStore
import com.printerstruk.app.management.CashInMovementStore
import com.printerstruk.app.management.CashFloatStore
import com.printerstruk.app.management.CashSummary
import com.printerstruk.app.loyalty.Discount
import com.printerstruk.app.loyalty.DiscountType
import com.printerstruk.app.loyalty.LoyaltyCalc
import com.printerstruk.app.loyalty.LoyaltySettings
import com.printerstruk.app.loyalty.LoyaltyStore
import com.printerstruk.app.loyalty.Pricing
import com.printerstruk.app.management.ReturnItemStore
import com.printerstruk.app.management.PurchaseImportStore
import com.printerstruk.app.management.LocalBackup
import com.printerstruk.app.databinding.ActivityMainBinding
import com.printerstruk.app.databinding.DialogCustomerBinding
import com.printerstruk.app.databinding.DialogCustomerPickerBinding
import com.printerstruk.app.databinding.ItemCustomerRowBinding
import com.printerstruk.app.databinding.ItemProductTileBinding
import com.printerstruk.app.databinding.ItemProductUnitBinding
import com.printerstruk.app.databinding.DialogProductBinding
import com.printerstruk.app.databinding.DialogPinBinding
import com.printerstruk.app.databinding.DialogProductPickerBinding
import com.printerstruk.app.databinding.DialogTelegramBinding
import com.printerstruk.app.databinding.ItemHistoryHeaderBinding
import com.printerstruk.app.databinding.ItemProductRowBinding
import com.printerstruk.app.databinding.ItemReceiptRowBinding
import com.printerstruk.app.databinding.DialogTrafficBinding
import com.printerstruk.app.databinding.ItemRecentRowBinding
import com.printerstruk.app.printer.Align
import com.printerstruk.app.printer.BluetoothUtils
import com.printerstruk.app.printer.CodeGenerator
import com.printerstruk.app.printer.CodeLabel
import com.printerstruk.app.printer.CodeType
import com.printerstruk.app.printer.ImageUtils
import com.printerstruk.app.printer.MonoImage
import com.printerstruk.app.printer.Paper
import com.printerstruk.app.printer.PrintJobs
import com.printerstruk.app.printer.PrinterConnection
import com.printerstruk.app.printer.TextSize
import com.printerstruk.app.product.ExpiryOps
import com.printerstruk.app.product.Product
import com.printerstruk.app.product.ProductImageStore
import com.printerstruk.app.product.SellUnit
import com.printerstruk.app.product.ProductList
import com.printerstruk.app.product.ProductSearch
import com.printerstruk.app.product.ProductCategoryStore
import com.printerstruk.app.product.ProductStore
import com.printerstruk.app.product.RestockAdvisor
import com.printerstruk.app.product.StockOps
import com.printerstruk.app.receipt.CartOps
import com.printerstruk.app.receipt.ReceiptData
import com.printerstruk.app.receipt.ReceiptFormatter
import com.printerstruk.app.receipt.PrintLine
import com.printerstruk.app.receipt.ReceiptItem
import com.printerstruk.app.sales.CreditSales
import com.printerstruk.app.sales.PayMethod
import com.printerstruk.app.sales.CashierVoice
import com.printerstruk.app.sales.Period
import com.printerstruk.app.sales.PeriodKind
import com.printerstruk.app.sales.Periods
import com.printerstruk.app.sales.RecapFormatter
import com.printerstruk.app.sales.Sale
import com.printerstruk.app.sales.SaleStore
import com.printerstruk.app.sales.SalesRecap
import com.printerstruk.app.sales.Traffic
import com.printerstruk.app.sales.TrafficCalc
import com.printerstruk.app.security.OwnerPin
import com.printerstruk.app.security.OwnerPinManager
import com.printerstruk.app.security.SecuritySettingsStore
import com.printerstruk.app.security.PinCheck
import com.printerstruk.app.security.PrefsKeyValueStore
import com.printerstruk.app.store.StoreLogoStore
import com.printerstruk.app.store.AppBackgroundStore
import com.printerstruk.app.store.StoreType
import com.printerstruk.app.telegram.TelegramApi
import com.printerstruk.app.telegram.TelegramFormat
import com.printerstruk.app.telegram.TelegramMode
import com.printerstruk.app.telegram.TelegramReporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : AppCompatActivity() {

    // Pemeriksaan berkala agar sesi trial berakhir tepat waktu meskipun aplikasi tetap terbuka.
    private val trialExpiryHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val trialExpiryCheck = object : Runnable {
        override fun run() {
            if (!isFinishing && !LicenseManager.isActivated(this@MainActivity) &&
                !LicenseManager.isTrialActive(this@MainActivity)) {
                startActivity(Intent(this@MainActivity, ActivationActivity::class.java))
                finish()
                return
            }
            if (!isFinishing) trialExpiryHandler.postDelayed(this, 1000L)
        }
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: Prefs
    private lateinit var cashierVoice: CashierVoice

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var pairedDevices: List<BluetoothDevice> = emptyList()
    private var busy = false

    private val items = mutableListOf<ReceiptItem>()
    private var logo: MonoImage? = null
    private var sourceBitmap: Bitmap? = null
    private var processedImage: MonoImage? = null
    private var imageJob: Job? = null
    private var printWebView: WebView? = null  // disimpan agar tidak terhapus selama proses cetak

    private lateinit var productStore: ProductStore
    private var products: List<Product> = emptyList()
    private var productSelectionMode = false
    private val productCategoryStore by lazy { ProductCategoryStore(this) }
    /** Filter kategori di halaman Produk: null = semua produk, ProductSearch.NO_CATEGORY = tanpa kategori. */
    private var productCategoryFilter: String? = null
    private val selectedProductIds = linkedSetOf<Long>()
    private var scanCallback: ((String) -> Unit)? = null
    private var pendingScanOptions: ScanOptions? = null

    private lateinit var customerStore: CustomerStore
    private val evidencePhotoStore by lazy { EvidencePhotoStore(this) }
    private val productImageStore by lazy { ProductImageStore(this) }
    private val storeLogoStore by lazy { StoreLogoStore(this) }
    private val appBackgroundStore by lazy { AppBackgroundStore(this) }
    private var backgroundDialog: androidx.appcompat.app.AlertDialog? = null

    // Gambar produk: hasil kamera/galeri dikompres ke file sementara, lalu diserahkan ke dialog produk.
    private var pendingProductPhotoCameraFile: File? = null
    private var pendingProductPhotoCallback: ((File) -> Unit)? = null

    private val productPhotoCameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val photo = pendingProductPhotoCameraFile
        val callback = pendingProductPhotoCallback
        pendingProductPhotoCameraFile = null
        pendingProductPhotoCallback = null
        if (saved && photo != null && photo.exists() && callback != null) {
            runCatching { productImageStore.loadForCrop(photo) }
                .onSuccess { showProductCropDialog(it, callback) }
                .onFailure { toast("Gagal memproses gambar: ${it.message}") }
        }
        photo?.delete()
    }

    private val productPhotoGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val callback = pendingProductPhotoCallback
        pendingProductPhotoCallback = null
        if (uri != null && callback != null) {
            runCatching { productImageStore.loadForCrop(uri) }
                .onSuccess { showProductCropDialog(it, callback) }
                .onFailure { toast("Gagal memproses gambar: ${it.message}") }
        }
    }

    private val productPhotoPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchProductPhotoCamera() else toast("Izin kamera ditolak. Gunakan \"Pilih dari galeri\".")
    }

    /** Logo toko: gambar dipilih dari galeri, dikecilkan, lalu disimpan sebagai logo Beranda. */
    private val storeLogoGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) { runCatching { storeLogoStore.save(uri) } }
                result
                    .onSuccess {
                        refreshHomeLogo()
                        toast("Logo toko berhasil disimpan")
                    }
                    .onFailure { toast("Gagal memproses logo: ${it.message}") }
            }
        }
    }
    /** Latar belakang: gambar diunggah dari galeri, dikecilkan, lalu langsung dipakai. */
    private val backgroundGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) { runCatching { appBackgroundStore.saveCustom(uri) } }
                result
                    .onSuccess {
                        applyAppBackground()
                        toast("Latar belakang berhasil diganti")
                    }
                    .onFailure { toast("Gagal memproses gambar: ${it.message}") }
            }
        }
    }
    private var pendingEvidenceCameraFile: File? = null
    private var pendingEvidenceCallback: ((String) -> Unit)? = null
    private var pendingEvidencePrefix: String = "evidence"
    private var customers: List<Customer> = emptyList()
    private var customerStats: Map<Long, CustomerStats> = emptyMap()
    private var customersJob: Job? = null
    /** Pelanggan yang sedang berbelanja (null = pelanggan umum). */
    private var currentCustomer: Customer? = null

    private lateinit var saleStore: SaleStore
    private lateinit var debtStore: DebtStore
    private lateinit var supplierDebtStore: SupplierDebtStore
    private var debts: List<Debt> = emptyList()
    private var showOnlyUnpaidDebts = true
    private lateinit var expenseStore: ExpenseStore
    private lateinit var activityLog: ActivityLogStore
    private lateinit var cashFloatStore: CashFloatStore
    private lateinit var cashInMovementStore: CashInMovementStore
    private var cashPromptChecked = false
    private lateinit var stockMovementStore: StockMovementStore
    private lateinit var lostItemStore: LostItemStore
    private lateinit var stockCheckStore: StockCheckStore
    private lateinit var returnItemStore: ReturnItemStore
    private lateinit var pendingOrderStore: PendingOrderStore
    private lateinit var loyaltyStore: LoyaltyStore
    private var loyalty: LoyaltySettings = LoyaltySettings()
    private var appliedDiscount: Discount? = null
    private var pointsWanted = 0
    private val pointBalanceCache = java.util.concurrent.ConcurrentHashMap<Pair<Long, Long>, Int>()
    private lateinit var purchaseImportStore: PurchaseImportStore
    private var pendingReceiptPhoto: File? = null
    private lateinit var ownerPin: OwnerPinManager
    private lateinit var securitySettings: SecuritySettingsStore
    private var appSecurityUnlocked = false
    private var skipPinOfferOnce = false
    private var pinOfferShowing = false
    private var securityPromptShowing = false
    /** Penjualan yang sudah tersimpan untuk daftar barang saat ini (agar cetak ulang tidak tercatat dua kali). */
    private var currentSale: Sale? = null
    /** DP dari pesanan nanti yang dialokasikan ke transaksi aktif. */
    private var pendingSalePrepaid: Long = 0L
    private var payMethod: String = PayMethod.CASH
    private var currentSaleKey: String? = null
    private var historyKind = PeriodKind.TODAY
    private var customPeriod: Period? = null
    private var historyShown: List<Sale> = emptyList()
    private var historyJob: Job? = null
    private var archiveStart: Long = 0L
    private var archiveEnd: Long = 0L
    private var archiveQuery: String = ""
    private var archiveKind: String = "ALL"

    /** Halaman yang sedang dibuka; elemen pertama = menu bawah yang aktif. */
    private val pageStack = ArrayList<Page>()
    private var syncingNav = false
    private var homeJob: Job? = null
    private var homeTraffic: Traffic? = null
    private var homeYesterdaySoFar = 0

    // Animasi (lihat Motion.kt)
    private var shownPage: Page? = null
    private var navForward = true
    private var skipFirstPageAnim = false
    private var themeSwitching = false
    private val pressScale by lazy { Motion.PressScale(this) }

    private val paper: Paper get() = prefs.paper

    // ---------- Izin & hasil dari layar lain ----------

    private val receiptCameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val photo = pendingReceiptPhoto
        pendingReceiptPhoto = null
        if (saved && photo != null && photo.exists()) processReceiptPhoto(Uri.fromFile(photo))
        else toast("Foto struk tidak jadi diambil")
    }

    private val receiptGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) processReceiptPhoto(uri)
    }

    private val evidenceCameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val photo = pendingEvidenceCameraFile
        val callback = pendingEvidenceCallback
        pendingEvidenceCameraFile = null
        pendingEvidenceCallback = null
        if (saved && photo != null && photo.exists() && callback != null) {
            runCatching { evidencePhotoStore.save(photo, pendingEvidencePrefix) }
                .onSuccess { callback(it) }
                .onFailure { toast("Gagal memproses foto: ${it.message}") }
        }
        photo?.delete()
    }

    private val evidenceGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val callback = pendingEvidenceCallback
        pendingEvidenceCallback = null
        if (uri != null && callback != null) {
            runCatching { evidencePhotoStore.save(uri, pendingEvidencePrefix) }
                .onSuccess { callback(it) }
                .onFailure { toast("Gagal memproses foto: ${it.message}") }
        }
    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                refreshDevices(requestIfNeeded = true)
            } else {
                setStatus("Izin Bluetooth ditolak. Izinkan di Pengaturan > Aplikasi > KasIm Kasir Pintar.", R.color.status_error)
            }
        }

    private val enableBluetoothLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            refreshDevices(requestIfNeeded = false)
        }

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) onImagePicked(uri)
        }

    /** Memilih PDF atau TXT melalui pemilih dokumen Android. */
    private val pickDocumentLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) onDocumentPicked(uri)
        }

    /** Meminta lokasi penyimpanan PDF struk, lalu menawarkan berbagi ke WhatsApp. */
    private var pendingReceiptPdf: ByteArray? = null
    private var pendingReceiptPdfName: String = "Struk-KasPin.pdf"
    private var pendingReceiptData: ReceiptData? = null
    private val saveReceiptPdfLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri: Uri? ->
            val bytes = pendingReceiptPdf
            val data = pendingReceiptData
            pendingReceiptPdf = null
            pendingReceiptData = null
            if (uri == null || bytes == null || data == null) {
                toast("Penyimpanan PDF dibatalkan. Transaksi belum disimpan.")
                return@registerForActivityResult
            }
            runCatching {
                contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: error("Tidak dapat membuka lokasi penyimpanan.")
                recordSale(data, printed = false) { startNewTransaction() }
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = android.content.ClipData.newUri(contentResolver, pendingReceiptPdfName, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(share, "Kirim PDF struk"))
            }.onFailure { toast("Gagal menyimpan PDF: ${it.message}") }
        }

    private val archivePdfLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri: Uri? ->
            if (uri == null) { toast("Download dibatalkan. Tidak ada data yang dihapus."); return@registerForActivityResult }
            runCatching {
                val bytes = buildArchivePdf(archiveStart, archiveEnd, archiveQuery, archiveKind)
                contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Tidak dapat menyimpan PDF")
            }.onSuccess {
                // Dua pilihan sejajar: Hapus kategori ini (kiri) dan Jangan hapus (kanan).
                var pdfSavedDialog: androidx.appcompat.app.AlertDialog? = null
                val deleteButton = dialogActionButton("Hapus kategori ini", R.drawable.btn3d_trash) {
                    pdfSavedDialog?.dismiss()
                    deleteArchivedHistory(archiveStart, archiveEnd, archiveQuery, archiveKind)
                }.also { (it.layoutParams as LinearLayout.LayoutParams).marginEnd = dp(4) }
                val keepButton = dialogActionButton("Jangan hapus", R.drawable.btn3d_close) {
                    pdfSavedDialog?.dismiss()
                }.also { (it.layoutParams as LinearLayout.LayoutParams).marginStart = dp(4) }
                val buttonRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(dp(24), dp(12), dp(24), dp(8))
                    addView(deleteButton)
                    addView(keepButton)
                }
                pdfSavedDialog = MaterialAlertDialogBuilder(this).setTitle("PDF berhasil disimpan")
                    .setMessage("Arsip PDF kategori ${archiveKindLabel(archiveKind)} sudah tersimpan. Hapus hanya riwayat kategori ini pada periode terpilih? Kategori lain, produk, pelanggan, dan stok saat ini tetap aman.")
                    .setView(buttonRow)
                    .show()
            }.onFailure { showError("Gagal membuat PDF: ${it.message}. Data tetap aman.") }
        }

    private val createBackupLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri: Uri? ->
            if (uri != null) runCatching { LocalBackup.export(this, uri); toast("Backup berhasil disimpan") }
                .onFailure { showError("Backup gagal: ${it.message}") }
        }

    private val restoreBackupLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) MaterialAlertDialogBuilder(this)
                .setTitle("Pulihkan backup?")
                .setMessage("Data toko akan diganti sepenuhnya dengan isi backup, termasuk produk, foto, stok, pelanggan, transaksi, hutang/piutang, cicilan, pengeluaran, modal kas, riwayat, dan pengaturan. File akan diperiksa sebelum dipulihkan. Kondisi data saat ini disimpan sementara agar dapat dikembalikan jika proses gagal. Lisensi tetap terikat pada perangkat ini.")
                .setPositiveButton("Pulihkan") { _, _ ->
                    runCatching { LocalBackup.restore(this, uri) }
                        .onSuccess {
                            toast("Restore berhasil. Aplikasi akan dibuka ulang.")
                            android.os.Handler(mainLooper).postDelayed({
                                val launch = packageManager.getLaunchIntentForPackage(packageName)
                                if (launch != null) {
                                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                    startActivity(launch)
                                }
                                finishAffinity()
                            }, 700L)
                        }
                        .onFailure { showError("Restore gagal: ${it.message}") }
                }.setNegativeButton("Batal", null).showWithTopClose()
        }

    /** Hasil scan barcode dari kamera diteruskan ke [scanCallback]. */
    private val voiceProductLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) addVoiceProductToCart(spoken)
            }
        }

    private val scanLauncher =
        registerForActivityResult(ScanContract()) { result: ScanIntentResult ->
            val code = result.contents?.trim()
            val callback = scanCallback
            scanCallback = null
            if (!code.isNullOrEmpty()) callback?.invoke(code)
        }

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val options = pendingScanOptions
            pendingScanOptions = null
            if (granted && options != null) {
                launchScanner(options)
            } else {
                scanCallback = null
                showError(
                    "Izin kamera ditolak, jadi scan barcode tidak bisa dipakai.\n\n" +
                        "Untuk mengizinkan: Pengaturan HP > Aplikasi > KasIm Kasir Pintar > Izin > Kamera."
                )
            }
        }

    // ---------- Siklus hidup ----------

    override fun onCreate(savedInstanceState: Bundle?) {
        val savedTheme = getSharedPreferences("printer_struk", Context.MODE_PRIVATE)
            .getString("theme_mode", "system") ?: "system"
        AppCompatDelegate.setDefaultNightMode(when (savedTheme) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark", GlassTheme.MODE -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        })
        super.onCreate(savedInstanceState)
        if (!LicenseManager.hasAccess(this)) {
            startActivity(Intent(this, ActivationActivity::class.java))
            finish()
            return
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Setelah ganti tema / putar layar, jangan memutar animasi masuk di bawah penutup transisi.
        skipFirstPageAnim = themeSwitchSnapshot != null || savedInstanceState != null
        // Recreate karena ganti tema: pakai ulang data lama & lewati pekerjaan awal yang tidak perlu.
        val carry = themeCarry
        themeCarry = null
        val fromThemeSwitch = carry != null && themeSwitchSnapshot != null
        playThemeSwitchFade()
        if (!fromThemeSwitch) ensureDebtReminderNotifications()
        prefs = Prefs(this)
        cashierVoice = CashierVoice(this)
        StoreType.current = prefs.storeType
        runCatching { StoreSchedule.schedule(this) }
        productStore = ProductStore(this)
        products = if (fromThemeSwitch) carry!!.products else productStore.all()
        customerStore = CustomerStore(this)
        customers = if (fromThemeSwitch) carry!!.customers else customerStore.all()
        saleStore = SaleStore(this)
        debtStore = DebtStore(this)
        supplierDebtStore = SupplierDebtStore(this)
        debts = if (fromThemeSwitch) carry!!.debts else debtStore.all()
        if (!fromThemeSwitch) {
            // Penjadwalan alarm membaca berkas hutang: jangan di thread utama.
            val appCtx = applicationContext
            Thread { runCatching { DebtReminderScheduler.scheduleAll(appCtx) } }.start()
        }
        expenseStore = ExpenseStore(this)
        activityLog = ActivityLogStore(this)
        cashFloatStore = CashFloatStore(this)
        cashInMovementStore = CashInMovementStore(this)
        stockMovementStore = StockMovementStore(this)
        lostItemStore = LostItemStore(this)
        stockCheckStore = StockCheckStore(this)
        returnItemStore = ReturnItemStore(this)
        pendingOrderStore = PendingOrderStore(this)
        loyaltyStore = LoyaltyStore(this)
        loyalty = if (fromThemeSwitch) carry!!.loyalty else loyaltyStore.load()
        purchaseImportStore = PurchaseImportStore(this)
        ownerPin = OwnerPinManager(PrefsKeyValueStore(this))
        securitySettings = SecuritySettingsStore(this)
        TelegramReporter.init(this)
        TelegramReporter.onChanged = telegramListener

        val manager = getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        bluetoothAdapter = manager?.adapter

        setupPrinterCard()
        setupNavigation()
        setupReceipt()
        setupProducts()
        setupCustomers()
        setupDebts()
        setupHistory()
        setupText()
        setupImage()
        setupCode()
        setupChrome()
        setupDocument()

        // Halaman terakhir dibuka (mis. setelah tampilan dibuat ulang oleh sistem).
        val saved = savedInstanceState?.getStringArrayList(STATE_PAGES)
            ?.mapNotNull { name -> Page.values().firstOrNull { it.name == name } }
            .orEmpty()
        pageStack.clear()
        pageStack.addAll(if (saved.isNotEmpty()) saved else listOf(Page.HOME))
        showPage(pageStack.last())

        // Dibuka dari Pengaturan > Pencetakan > Tambahkan printer: langsung ke halaman Cetak dari Chrome.
        if (savedInstanceState == null && intent?.component?.className?.endsWith("AddPrinterActivity") == true) {
            openPage(Page.CHROME)
        }

        refreshDevices(requestIfNeeded = !fromThemeSwitch)
        updateConnectionUi()

        // Pemasangan baru: tampilkan panduan penggunaan satu kali saat aplikasi pertama dibuka.
        if (savedInstanceState == null && prefs.shouldShowGuide()) {
            startActivity(Intent(this, GuideActivity::class.java).putExtra(GuideActivity.EXTRA_FIRST_RUN, true))
            // Tawaran membuat PIN baru muncul setelah panduan ditutup, bukan di bawahnya.
            skipPinOfferOnce = true
        }
        if (savedInstanceState == null) handleChecklistIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleChecklistIntent(intent)
    }

    /** Notifikasi pengingat buka/tutup diketuk: langsung tampilkan daftar cek yang sesuai. */
    private fun handleChecklistIntent(source: Intent?) {
        val i = source ?: return
        val name = i.getStringExtra(StoreSchedule.EXTRA_CHECKLIST) ?: return
        i.removeExtra(StoreSchedule.EXTRA_CHECKLIST)
        val phase = runCatching { StoreSchedule.Phase.valueOf(name) }.getOrNull() ?: return
        window.decorView.post { if (!isFinishing) showChecklistDialog(phase) }
    }

    override fun onResume() {
        super.onResume()
        if (!LicenseManager.isActivated(this) && !LicenseManager.isTrialActive(this)) {
            startActivity(Intent(this, ActivationActivity::class.java))
            finish()
            return
        }
        trialExpiryHandler.removeCallbacks(trialExpiryCheck)
        trialExpiryHandler.postDelayed(trialExpiryCheck, 1000L)
        // Memperbarui daftar setelah pengguna memasangkan printer baru di pengaturan.
        val adapter = bluetoothAdapter
        if (adapter != null && hasBluetoothPermission() && adapter.isEnabled && !busy) {
            loadPairedDevices(adapter)
        }
        updateConnectionUi()
        TelegramReporter.onChanged = telegramListener
        TelegramReporter.onAppResumed()
        com.printerstruk.app.telegram.TelegramBackup.onAppResumed(applicationContext)
        updateTelegramUi()
        if (binding.scrollHome.isVisible) refreshHome()
        binding.root.removeCallbacks(homeCashTicker)
        binding.root.postDelayed(homeCashTicker, 2000L)
        if (::securitySettings.isInitialized && (securitySettings.lockAppOnReturn || (shownPage?.let { securitySettings.isLocked(it.name) } == true)) && !appSecurityUnlocked && !securityPromptShowing) {
            securityPromptShowing = true
            window.decorView.post {
                if (!isFinishing && !appSecurityUnlocked) {
                    authenticateWithBiometricOrPin("Buka KasIm", mustComplete = true) {
                        appSecurityUnlocked = true
                        securityPromptShowing = false
                    }
                } else securityPromptShowing = false
            }
        }
        if (skipPinOfferOnce) skipPinOfferOnce = false else maybeOfferPinSetup()
    }

    /**
     * Pertama kali memakai aplikasi: tawarkan membuat PIN pemilik. Boleh dilewati; setelah itu
     * ditunjukkan di mana PIN diaktifkan nanti (menu Pengaturan). Hanya muncul satu kali.
     */
    private fun maybeOfferPinSetup() {
        if (!::ownerPin.isInitialized || pinOfferShowing || prefs.pinOfferShown) return
        prefs.pinOfferShown = true
        if (ownerPin.isSet) return
        pinOfferShowing = true
        MaterialAlertDialogBuilder(this)
            .setTitle("Buat PIN pemilik?")
            .setMessage(
                "PIN dipakai untuk mengunci menu penting (hapus riwayat, ubah transaksi, Telegram, dan lainnya) " +
                    "supaya tidak dibuka sembarang orang.\n\n" +
                    "Saat ini tidak ada menu yang meminta PIN. Anda boleh membuatnya sekarang atau melewatinya."
            )
            .setCancelable(false)
            .setPositiveButton("Buat PIN") { _, _ ->
                pinOfferShowing = false
                showCreatePin(changing = false) { showPinHowToDialog(created = true) }
            }
            .setNegativeButton("Lewati") { _, _ ->
                pinOfferShowing = false
                showPinHowToDialog(created = false)
            }
            .show()
    }

    /** Petunjuk letak pengaktifan PIN dan pemilihan menu terkunci. */
    private fun showPinHowToDialog(created: Boolean) {
        MaterialAlertDialogBuilder(this)
            .setTitle(if (created) "PIN sudah dibuat" else "PIN dilewati")
            .setMessage(
                (if (created)
                    "Sekarang belum ada menu yang dikunci.\n\nPilih menu yang ingin dikunci di Lainnya › Pengaturan › Keamanan & Kunci Menu."
                else
                    "Tidak apa-apa. Kapan saja Anda bisa membuat atau mengaktifkan PIN di Lainnya › Pengaturan › PIN Pemilik.\n\n" +
                        "Setelah PIN dibuat, pilih menu yang ingin dikunci di Lainnya › Pengaturan › Keamanan & Kunci Menu.")
            )
            .setPositiveButton("Mengerti", null)
            .show()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) appSecurityUnlocked = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(STATE_PAGES, ArrayList(pageStack.map { it.name }))
    }

    override fun onPause() {
        binding.root.removeCallbacks(homeCashTicker)
        super.onPause()
        trialExpiryHandler.removeCallbacks(trialExpiryCheck)
        saveReceiptSettings()
        // Jangan kompres seluruh data aplikasi di main thread: ini membuat
        // pergantian tema (yang memicu recreate Activity) terasa tertunda.
        LocalBackup.autoBackupAsync(applicationContext)
    }

    override fun onDestroy() {
        trialExpiryHandler.removeCallbacks(trialExpiryCheck)
        if (::cashierVoice.isInitialized) cashierVoice.shutdown()
        super.onDestroy()
        if (TelegramReporter.onChanged === telegramListener) TelegramReporter.onChanged = null
        if (isFinishing) PrinterConnection.disconnect()
    }

    // ---------- Kartu printer ----------

    private fun setupPrinterCard() {
        binding.btnRefresh.setOnClickListener { refreshDevices(requestIfNeeded = true) }

        // Printer yang dipilih disimpan, dipakai juga saat mencetak dari Chrome.
        binding.spinnerPrinter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                pairedDevices.getOrNull(position)?.let { prefs.lastPrinter = it.address }
                updateChromeInfo()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnConnect.setOnClickListener {
            if (PrinterConnection.isConnected) disconnectPrinter() else connectSelected()
        }

        binding.btnTestPrint.setOnClickListener {
            val name = PrinterConnection.deviceName ?: selectedDeviceName() ?: "-"
            val currentPaper = paper
            printJob("Tes cetak") { PrintJobs.testPage(currentPaper, name) }
        }

        binding.togglePaper.check(if (paper == Paper.MM80) R.id.btnPaper80 else R.id.btnPaper58)
        binding.togglePaper.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                prefs.paper = if (checkedId == R.id.btnPaper80) Paper.MM80 else Paper.MM58
                updateImagePreview()
                binding.sectionCode.imgCodePreview.isVisible = false
            }
        }

        binding.btnBtSettings.setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            } catch (e: ActivityNotFoundException) {
                toast("Buka Pengaturan > Bluetooth secara manual.")
            }
            toast("Pasangkan printer (PIN biasanya 0000 atau 1234), lalu kembali ke aplikasi ini.")
        }
    }

    private fun hasBluetoothPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    /** Memastikan Bluetooth ada, diizinkan, dan menyala, lalu memuat printer yang sudah dipasangkan. */
    private fun refreshDevices(requestIfNeeded: Boolean) {
        val adapter = bluetoothAdapter
        if (adapter == null) {
            setStatus("HP ini tidak memiliki Bluetooth.", R.color.status_error)
            return
        }
        if (!hasBluetoothPermission()) {
            if (requestIfNeeded && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                permissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                setStatus("Aplikasi butuh izin Bluetooth.", R.color.status_error)
            }
            return
        }
        if (!adapter.isEnabled) {
            if (requestIfNeeded) {
                try {
                    enableBluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                } catch (e: Exception) {
                    setStatus("Nyalakan Bluetooth terlebih dahulu.", R.color.status_error)
                }
            } else {
                setStatus("Bluetooth mati. Nyalakan lalu tekan tombol muat ulang.", R.color.status_error)
            }
            return
        }
        loadPairedDevices(adapter)
        updateConnectionUi()
    }

    @SuppressLint("MissingPermission")
    private fun loadPairedDevices(adapter: BluetoothAdapter) {
        val previous = pairedDevices.getOrNull(binding.spinnerPrinter.selectedItemPosition)?.address
        pairedDevices = try {
            adapter.bondedDevices.orEmpty().sortedWith(
                compareByDescending<BluetoothDevice> { looksLikePrinter(it) }.thenBy { it.name ?: "" }
            )
        } catch (e: SecurityException) {
            emptyList()
        }

        val labels = if (pairedDevices.isEmpty()) {
            listOf("Belum ada perangkat yang dipasangkan")
        } else {
            pairedDevices.map { "${it.name ?: "Tanpa nama"}  (${it.address.takeLast(5)})" }
        }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPrinter.adapter = spinnerAdapter

        val wanted = PrinterConnection.deviceAddress ?: previous ?: prefs.lastPrinter
        val index = pairedDevices.indexOfFirst { it.address == wanted }
        if (index >= 0) binding.spinnerPrinter.setSelection(index)
        updateChromeInfo()
    }

    private fun looksLikePrinter(device: BluetoothDevice): Boolean = BluetoothUtils.looksLikePrinter(device)

    private fun selectedDevice(): BluetoothDevice? =
        pairedDevices.getOrNull(binding.spinnerPrinter.selectedItemPosition)

    @SuppressLint("MissingPermission")
    private fun selectedDeviceName(): String? = selectedDevice()?.let { it.name ?: it.address }

    private fun connectSelected() {
        if (busy) return
        if (!hasBluetoothPermission() || bluetoothAdapter?.isEnabled != true) {
            refreshDevices(requestIfNeeded = true)
            return
        }
        val device = selectedDevice()
        if (device == null) {
            toast("Belum ada printer. Tekan \"Pasangkan printer\" dulu.")
            return
        }
        val adapter = bluetoothAdapter
        setBusy(true, "Menghubungkan ke ${selectedDeviceName()}…")
        lifecycleScope.launch {
            val result = withContext(PrinterConnection.dispatcher) {
                runCatching { PrinterConnection.connect(adapter, device) }
            }
            setBusy(false)
            result.onSuccess {
                prefs.lastPrinter = device.address
                toast("Printer terhubung")
            }.onFailure {
                showConnectionError()
            }
            updateConnectionUi()
        }
    }

    private fun disconnectPrinter() {
        if (busy) return
        lifecycleScope.launch {
            PrinterConnection.abortWrite()   // bebaskan pengiriman yang tersangkut lebih dulu
            withContext(PrinterConnection.dispatcher) { PrinterConnection.disconnect() }
            updateConnectionUi()
        }
    }

    /**
     * Menjalankan pekerjaan cetak di latar belakang.
     * Jika printer belum terhubung, aplikasi otomatis menghubungkan printer yang dipilih.
     * [buildData] dijalankan di thread latar, jadi baca semua isian layar SEBELUM memanggil fungsi ini.
     */
    private fun printJob(label: String, onSuccess: (() -> Unit)? = null, buildData: () -> ByteArray) {
        if (busy) return
        val needConnect = !PrinterConnection.isConnected
        val device = if (needConnect) selectedDevice() else null
        if (needConnect) {
            if (!hasBluetoothPermission() || bluetoothAdapter?.isEnabled != true) {
                refreshDevices(requestIfNeeded = true)
                return
            }
            if (device == null) {
                toast("Pilih printer terlebih dahulu.")
                openPage(Page.PRINTER)
                return
            }
        }
        val adapter = bluetoothAdapter
        setBusy(true, if (needConnect) "Menghubungkan & mencetak…" else "Mencetak $label…")

        lifecycleScope.launch {
            val result = withContext(PrinterConnection.dispatcher) {
                runCatching {
                    if (device != null) PrinterConnection.connect(adapter, device)
                    val data = buildData()
                    PrinterConnection.write(data)
                }
            }
            val error = result.exceptionOrNull()
            when {
                error == null -> {
                    device?.let { prefs.lastPrinter = it.address }
                    toast("$label terkirim ke printer")
                    onSuccess?.invoke()
                }
                error is IllegalArgumentException -> showError(error.message ?: "Data tidak valid.")
                else -> {
                    // Koneksi kemungkinan putus (printer mati / di luar jangkauan).
                    withContext(PrinterConnection.dispatcher) { PrinterConnection.disconnect() }
                    showConnectionError()
                }
            }
            setBusy(false)
            updateConnectionUi()
        }
    }

    private fun setBusy(isBusy: Boolean, message: String? = null) {
        busy = isBusy
        binding.progress.isVisible = isBusy
        listOf(
            binding.btnConnect, binding.btnTestPrint, binding.btnRefresh,
            binding.sectionReceipt.btnPrintReceipt, binding.sectionText.btnPrintText,
            binding.sectionImage.btnPrintImage, binding.sectionCode.btnPrintCode,
            binding.sectionHistory.btnPrintRecap
        ).forEach { it.isEnabled = !isBusy }
        if (isBusy && message != null) setStatus(message, R.color.status_off)
    }

    private fun updateConnectionUi() {
        if (busy) return
        if (PrinterConnection.isConnected) {
            setStatus("Terhubung: ${PrinterConnection.deviceName}", R.color.status_ok)
            binding.btnConnect.text = "Putuskan"
        } else {
            binding.btnConnect.text = "Hubungkan"
            when {
                bluetoothAdapter == null -> setStatus("HP ini tidak memiliki Bluetooth.", R.color.status_error)
                !hasBluetoothPermission() -> setStatus("Aplikasi butuh izin Bluetooth.", R.color.status_error)
                bluetoothAdapter?.isEnabled != true -> setStatus("Bluetooth mati.", R.color.status_error)
                pairedDevices.isEmpty() -> setStatus("Pasangkan printer di pengaturan Bluetooth dulu.", R.color.status_off)
                else -> setStatus("Belum terhubung. Pilih printer lalu tekan Hubungkan.", R.color.status_off)
            }
        }
        updatePrinterBadges()
    }

    private fun setStatus(text: String, colorRes: Int) {
        binding.txtStatus.text = text
        binding.txtStatus.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun showConnectionError() {
        showError(
            "Tidak bisa terhubung ke printer.\n\n" +
                "• Pastikan printer menyala dan kertas terpasang.\n" +
                "• Pastikan printer sudah dipasangkan di pengaturan Bluetooth.\n" +
                "• Printer tidak sedang terhubung ke HP lain.\n" +
                "• Coba matikan-nyalakan printer, lalu ulangi."
        )
    }

    // ---------- Jenis toko: Eceran / Grosir ----------

    /** Memperbarui label tile "Jenis Toko" di Beranda dengan jenis toko yang aktif. */
    private fun updateStoreTypeTile() {
        // Menu Beranda bisa berpindah posisi, jadi label digambar ulang berdasarkan id menu, bukan kotaknya.
        renderHomeMenus()
        // Hint harga di form nota manual mengikuti jenis toko (Satuan / Renceng).
        (binding.sectionReceipt.inputItemPrice.parent.parent as? com.google.android.material.textfield.TextInputLayout)
            ?.hint = "Harga ${StoreType.baseWord} (Rp)"
    }

    /** Dialog memilih jenis toko. Eceran: hanya satuan. Grosir: renceng, pack, dus. */
    private fun showStoreTypeDialog() {
        var selected = StoreType.current
        // Dua pilihan dengan ikon 3D: Eceran (toko) dan Grosir (kardus besar).
        val options = listOf(
            arrayOf(StoreType.ECERAN, "Eceran", "Produk dijual per satuan"),
            arrayOf(StoreType.GROSIR, "Grosir", "Produk dijual per pcs, pack, dan dus")
        )
        val icons = mapOf(StoreType.ECERAN to R.drawable.more3d_store, StoreType.GROSIR to R.drawable.home3d_product)
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        val cards = HashMap<String, com.google.android.material.card.MaterialCardView>()
        fun paint() {
            cards.forEach { (type, card) ->
                val on = type == selected
                card.strokeWidth = dp(if (on) 2 else 1)
                card.strokeColor = ContextCompat.getColor(this, if (on) R.color.brand_light else R.color.outline)
            }
        }
        options.forEach { opt ->
            val type = opt[0]
            val card = com.google.android.material.card.MaterialCardView(this).apply {
                radius = dp(16).toFloat()
                cardElevation = 0f
                setCardBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.card))
                isClickable = true
                isFocusable = true
                setOnClickListener { selected = type; paint() }
            }
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
            }
            row.addView(ImageView(this).apply {
                setImageResource(icons.getValue(type))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(52), dp(52)))
            val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            texts.addView(TextView(this).apply {
                text = opt[1]
                textSize = 16f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            })
            texts.addView(TextView(this).apply {
                text = opt[2]
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            })
            row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(14) })
            card.addView(row)
            cards[type] = card
            column.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
        paint()
        MaterialAlertDialogBuilder(this)
            .setTitle("Jenis toko")
            .setView(column)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                val newType = selected
                if (newType != StoreType.current) {
                    if (items.isNotEmpty()) {
                        showError("Keranjang transaksi masih berisi barang. Selesaikan atau kosongkan dulu sebelum mengganti jenis toko, karena daftar produk eceran dan grosir terpisah.")
                        return@setPositiveButton
                    }
                    prefs.storeType = newType
                    StoreType.current = newType
                    updateStoreTypeTile()
                    refreshAfterStoreTypeChange()
                }
                toast("Jenis toko: ${StoreType.displayName}")
            }
            .showWithTopClose()
    }

    /** Dipanggil setelah jenis toko berubah; membuat ulang tampilan yang memuat satuan/pack/dus. */
    private fun refreshAfterStoreTypeChange() {
        // Daftar produk eceran dan grosir terpisah: muat daftar milik jenis toko yang baru.
        products = productStore.all()
        customers = customerStore.all()
        debts = debtStore.all()
        loyalty = loyaltyStore.load()
        customerStats = emptyMap()
        refreshHome()
        renderItems()
        renderProducts()
        renderProductGrid()
        updateTotals()
        // Pelanggan, hutang, dan riwayat juga terpisah per jenis toko.
        refreshCustomers()
        refreshDebts()
        refreshHistory()
    }

    /** Menyesuaikan kata renceng/satuan pada seluruh teks & hint di sebuah tampilan (mis. dialog produk). */
    private fun localizeUnitWords(v: View) {
        when (v) {
            is com.google.android.material.textfield.TextInputLayout -> {
                v.hint?.toString()?.let { v.hint = StoreType.localize(it) }
            }
            is EditText -> {}
            is TextView -> {
                v.text?.toString()?.let { if (it.contains("enceng")) v.text = StoreType.localize(it) }
                v.hint?.toString()?.let { if (it.contains("enceng")) v.hint = StoreType.localize(it) }
            }
        }
        if (v is ViewGroup) for (i in 0 until v.childCount) localizeUnitWords(v.getChildAt(i))
    }

    private fun showStoreNameDialog() {
        val input = EditText(this).apply {
            setText(prefs.storeName)
            hint = "Masukkan nama toko"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Ubah nama toko")
            .setMessage("Nama ini akan tampil di Beranda dan pada struk penjualan.")
            .setView(input)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                prefs.storeName = input.text?.toString()?.trim().orEmpty()
                binding.sectionHome.txtHomeStore.text = StoreNameStyle.applyWithBadge(prefs.storeName.trim().ifBlank { "Toko Saya" }, StoreType.displayName, StoreType.isGrosir)
                binding.sectionReceipt.inputStoreName.setText(prefs.storeName)
                toast("Nama toko berhasil disimpan")
            }
            .showWithTopClose()
    }


    // ---------- Aktivasi lisensi (menu Lainnya) ----------

    /** Memperbarui keterangan status lisensi pada baris "Kode Aktivasi". */
    private fun refreshActivationRow() {
        binding.sectionMore.txtActivationStatus.text = when {
            LicenseManager.isActivated(this) -> "Aktif · Lisensi Lifetime"
            LicenseManager.isTrialActive(this) -> "Masa uji coba berjalan · ketuk untuk aktivasi"
            else -> "Belum aktif · masukkan kode aktivasi"
        }
    }

    /** Dialog untuk menempel kode aktivasi tanpa harus keluar dari aplikasi. */
    private fun showActivationDialog() {
        val activated = LicenseManager.isActivated(this)
        val deviceId = LicenseManager.deviceId(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), 0)
        }
        content.addView(TextView(this).apply {
            text = if (activated) "Status: Aktif (Lisensi Lifetime)\nAplikasi sudah diaktivasi untuk perangkat ini."
            else "Status: Belum aktif\nHubungi penjual untuk mendapatkan kode, lalu tempel di bawah."
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        })
        content.addView(TextView(this).apply {
            text = "ID PERANGKAT\n$deviceId"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dp(12), 0, 0)
            setTextIsSelectable(true)
        })
        val input = EditText(this).apply {
            hint = "Tempel kode aktivasi"
            minLines = 2
            gravity = Gravity.TOP or Gravity.START
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
        }
        if (!activated) {
            content.addView(input, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) })
        }

        val builder = MaterialAlertDialogBuilder(this)
            .setTitle("Kode Aktivasi")
            .setView(content)
            .setNeutralButton("Salin ID", null)
            .setNegativeButton("Tutup", null)
        if (!activated) builder.setPositiveButton("Aktifkan", null)
        val dialog = builder.create()
        dialog.show()

        // Tombol dipasang ulang agar dialog tidak tertutup saat kode salah atau ID disalin.
        dialog.getButton(android.content.DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("ID Perangkat", deviceId))
            toast("ID perangkat disalin")
        }
        if (!activated) {
            dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val code = input.text.toString()
                if (code.isBlank()) {
                    toast("Tempel kode aktivasi terlebih dahulu")
                } else if (LicenseManager.activate(this, code)) {
                    toast("Aktivasi berhasil. Terima kasih!")
                    refreshActivationRow()
                    dialog.dismiss()
                } else {
                    toast("Kode tidak valid atau bukan untuk perangkat ini.")
                }
            }
        }
    }

    // ---------- Logo toko ----------

    /** Menampilkan logo toko di header Beranda; bila belum ada, tampil kotak ajakan "Tambah logo". */
    private fun refreshHomeLogo() {
        // Kartu logo di Beranda sudah dihapus; logo tetap bisa diatur dari menu Lainnya.
    }

    /** Pilihan logo toko: upload dari galeri, atau hapus bila sudah ada. */
    private fun showStoreLogoOptions() {
        val hasLogo = storeLogoStore.has()
        // Setiap pilihan diberi ikon 3D: galeri untuk upload, tempat sampah untuk hapus.
        val options = if (hasLogo) {
            listOf("Pilih logo baru dari galeri" to R.drawable.btn3d_photo, "Hapus logo" to R.drawable.btn3d_trash)
        } else {
            listOf("Pilih logo dari galeri" to R.drawable.btn3d_photo)
        }
        val adapter = object : android.widget.ArrayAdapter<String>(
            this, android.R.layout.simple_list_item_1, options.map { it.first }
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = super.getView(position, convertView, parent) as TextView
                row.setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                row.setPadding(dp(24), dp(12), dp(24), dp(12))
                ButtonIcons.setIcon(row, options[position].second, sizeDp = 30, gapDp = 16)
                return row
            }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Logo toko")
            .setAdapter(adapter) { _, which ->
                if (which == 0) {
                    storeLogoGalleryLauncher.launch("image/*")
                } else {
                    storeLogoStore.delete()
                    refreshHomeLogo()
                    toast("Logo toko dihapus")
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ---------- Latar belakang ----------

    /**
     * Memasang latar pilihan pengguna. Header Beranda memakai gambar penuh; seluruh layar memakai
     * gambar yang sama dengan lapisan pudar supaya tulisan di halaman lain tetap terbaca.
     * Bila memakai latar bawaan, tampilan dikembalikan seperti semula.
     */
    private fun applyAppBackground() {
        val dm = resources.displayMetrics
        val bitmap = runCatching {
            appBackgroundStore.loadSelected(minOf(dm.widthPixels, 900), minOf(dm.heightPixels, 1800))
        }.getOrNull()
        val header = binding.sectionHome.imgHomeHeaderBg
        binding.sectionMore.txtMoreBackground.text = when (val sel = appBackgroundStore.selected) {
            AppBackgroundStore.DEFAULT -> "Bawaan · pilih contoh atau upload gambar sendiri"
            AppBackgroundStore.CUSTOM -> "Gambar dari galeri"
            else -> "Contoh: ${AppBackgroundStore.SAMPLES[sel].name}"
        }
        if (appBackgroundStore.selected == AppBackgroundStore.CUSTOM && appBackgroundStore.isCustomGif()) {
            val veilColor = if (prefs.themeMode == GlassTheme.MODE) 0xFF0B1030.toInt()
                else ContextCompat.getColor(this, R.color.app_bg)
            val rootGif = appBackgroundStore.loadCustomDrawable()
            val headerGif = appBackgroundStore.loadCustomDrawable()
            if (rootGif != null && headerGif != null) {
                binding.rootLayout.background = android.graphics.drawable.LayerDrawable(arrayOf(
                    rootGif,
                    android.graphics.drawable.ColorDrawable(android.graphics.Color.argb(0xD0,
                        android.graphics.Color.red(veilColor), android.graphics.Color.green(veilColor), android.graphics.Color.blue(veilColor)))
                ))
                header.setImageDrawable(headerGif)
                header.scaleType = ImageView.ScaleType.FIT_XY
                return
            }
        }
        if (bitmap == null) {
            if (prefs.themeMode != GlassTheme.MODE) {
                binding.rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.app_bg))
                header.setImageResource(R.drawable.bg_home_header)
                header.scaleType = ImageView.ScaleType.FIT_XY
            }
            return
        }
        val veilColor = if (prefs.themeMode == GlassTheme.MODE) 0xFF0B1030.toInt()
        else ContextCompat.getColor(this, R.color.app_bg)
        // Setiap tampilan butuh Drawable sendiri karena ukurannya (bounds) berbeda.
        fun fittedDrawable() = object : android.graphics.drawable.Drawable() {
            private val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
            override fun draw(canvas: android.graphics.Canvas) {
                val b = bounds
                if (b.isEmpty) return
                val scale = maxOf(b.width().toFloat() / bitmap.width, b.height().toFloat() / bitmap.height)
                val dx = b.left + (b.width() - bitmap.width * scale) / 2f
                val dy = b.top + (b.height() - bitmap.height * scale) / 2f
                canvas.save()
                canvas.clipRect(b)
                canvas.translate(dx, dy); canvas.scale(scale, scale)
                canvas.drawBitmap(bitmap, 0f, 0f, paint)
                canvas.restore()
            }
            override fun setAlpha(alpha: Int) { paint.alpha = alpha }
            override fun setColorFilter(cf: android.graphics.ColorFilter?) { paint.colorFilter = cf }
            @Suppress("OVERRIDE_DEPRECATION")
            override fun getOpacity(): Int = android.graphics.PixelFormat.OPAQUE
        }
        binding.rootLayout.background = android.graphics.drawable.LayerDrawable(arrayOf(
            fittedDrawable(),
            android.graphics.drawable.ColorDrawable(android.graphics.Color.argb(0xD0, android.graphics.Color.red(veilColor), android.graphics.Color.green(veilColor), android.graphics.Color.blue(veilColor)))
        ))
        header.setImageDrawable(fittedDrawable())
        header.scaleType = ImageView.ScaleType.FIT_XY
    }

    /** Dialog pilihan latar: 10 contoh, upload dari galeri, dan kembali ke bawaan. */
    private fun showBackgroundDialog() {
        val store = appBackgroundStore
        val ctx = this
        val scroll = ScrollView(ctx)
        val col = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(8), dp(16), dp(8)) }
        scroll.addView(col)
        val tw = 180; val th = 320
        val selected = store.selected

        fun thumb(label: String, bitmap: Bitmap?, isSelected: Boolean, onClick: () -> Unit): View {
            val card = com.google.android.material.card.MaterialCardView(ctx).apply {
                radius = dp(12).toFloat(); cardElevation = 0f
                strokeWidth = if (isSelected) dp(3) else dp(1)
                strokeColor = ContextCompat.getColor(ctx, if (isSelected) R.color.status_ok else R.color.divider)
                setOnClickListener { onClick() }
            }
            val inner = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
            val img = ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                if (bitmap != null) setImageBitmap(bitmap) else setBackgroundColor(ContextCompat.getColor(ctx, R.color.app_bg))
            }
            inner.addView(img, LinearLayout.LayoutParams(-1, dp(110)))
            inner.addView(TextView(ctx).apply {
                text = if (isSelected) "✓ $label" else label
                textSize = 12f
                gravity = android.view.Gravity.CENTER
                setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                setPadding(dp(4), dp(6), dp(4), dp(6))
            })
            card.addView(inner)
            return card
        }

        val items = mutableListOf<View>()
        items += thumb("Bawaan", null, selected == AppBackgroundStore.DEFAULT) {
            store.selectDefault(); applyAppBackground(); backgroundDialog?.dismiss(); toast("Latar belakang dikembalikan ke bawaan")
        }
        if (store.hasCustom()) {
            items += thumb("Gambar saya", store.loadCustom(), selected == AppBackgroundStore.CUSTOM) {
                store.saveCustomSelected(); applyAppBackground(); backgroundDialog?.dismiss(); toast("Memakai gambar milik kamu")
            }
        }
        AppBackgroundStore.SAMPLES.forEachIndexed { i, s ->
            items += thumb(s.name, store.sample(i, tw, th), selected == i) {
                store.selectSample(i); applyAppBackground(); backgroundDialog?.dismiss(); toast("Latar: ${s.name}")
            }
        }
        items.chunked(2).forEach { pair ->
            val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEachIndexed { idx, v ->
                row.addView(v, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    setMargins(if (idx == 0) 0 else dp(6), dp(6), if (idx == 0) dp(6) else 0, dp(6))
                })
            }
            if (pair.size == 1) row.addView(View(ctx), LinearLayout.LayoutParams(0, 1, 1f))
            col.addView(row)
        }
        // Dialog dibatasi tinggi layar; daftar gambar yang boleh bergulir, footer selalu tetap terlihat.
        val dialogContent = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        dialogContent.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val footer = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(10))
        }
        fun footerButton(label: String, onClick: () -> Unit, weight: Float = 1f, color: Int = R.color.text_primary): TextView = TextView(ctx).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 13f
            minHeight = dp(52)
            maxLines = 1
            includeFontPadding = true
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(ctx, color))
            setPadding(dp(6), dp(10), dp(6), dp(10))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(ContextCompat.getColor(ctx, R.color.card))
                setStroke(dp(1), ContextCompat.getColor(ctx, R.color.divider))
            }
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(0, -2, weight).apply {
                if (weight > 1f) marginStart = dp(5) else marginEnd = dp(5)
            }
        }
        // Urutan tombol dibuat konsisten: Tutup di kiri, Hapus di tengah, Upload di kanan.
        footer.addView(footerButton("✕ Tutup", { backgroundDialog?.dismiss() }))
        if (store.hasCustom()) footer.addView(footerButton("Hapus", {
            store.deleteCustom(); applyAppBackground(); backgroundDialog?.dismiss(); toast("Gambar unggahan dihapus")
        }))
        footer.addView(footerButton("⬆ Upload", {
            backgroundDialog?.dismiss()
            backgroundGalleryLauncher.launch("image/*")
        }, weight = 1.25f, color = R.color.brand).apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
        })
        dialogContent.addView(footer, LinearLayout.LayoutParams(-1, -2))
        backgroundDialog = MaterialAlertDialogBuilder(ctx)
            .setTitle("Latar belakang")
            .setMessage("Format didukung: JPG / JPEG, PNG, dan GIF animasi")
            .setView(dialogContent)
            .create()
        backgroundDialog?.show()
        backgroundDialog?.window?.let { window ->
            val screenHeight = resources.displayMetrics.heightPixels
            window.setLayout((resources.displayMetrics.widthPixels * 0.92f).toInt(), (screenHeight * 0.78f).toInt())
        }
    }

    // ---------- Navigasi halaman ----------

    private enum class Page { HOME, RECEIPT, PRODUCTS, CUSTOMERS, DEBTS, TELEGRAM, MORE, HISTORY, REPORT, TEXT, IMAGE, CODE, CHROME, PRINTER, DOCUMENT, STOCKCHECK, LOSTITEMS, LOWSTOCK, RETURNS, PENDING, LOYALTY, CASH }

    private fun pageTitle(page: Page): String = when (page) {
        Page.HOME -> "Beranda"
        Page.RECEIPT -> "Transaksi"
        Page.PRODUCTS -> "Produk"
        Page.CUSTOMERS -> "Pelanggan"
        Page.DEBTS -> "Hutang & Piutang"
        Page.MORE -> "Lainnya"
        Page.STOCKCHECK -> "Cek Stok Toko"
        Page.LOSTITEMS -> "Barang Hilang"
        Page.LOWSTOCK -> "Peringatan Stok"
        Page.RETURNS -> "Retur Barang"
        Page.PENDING -> "Pesanan Nanti"
        Page.LOYALTY -> "Poin & Diskon"
        Page.CASH -> "Modal Kas"
        Page.HISTORY -> "Riwayat Penjualan"
        Page.REPORT -> "Laporan & Rekap"
        Page.TELEGRAM -> "Telegram"
        Page.TEXT -> "Cetak Teks"
        Page.IMAGE -> "Cetak Gambar"
        Page.CODE -> "QR Code & Barcode"
        Page.CHROME -> "Cetak dari Chrome"
        Page.PRINTER -> "Printer Bluetooth"
        Page.DOCUMENT -> "Upload Dokumen"
    }

    private fun pageSubtitle(page: Page): String? = when (page) {
        Page.RECEIPT -> prefs.storeName.ifBlank { null }
        Page.PRODUCTS -> "Daftar barang & stok toko"
        Page.CUSTOMERS -> "Ketuk nama untuk mulai belanja"
        Page.DEBTS -> "Catatan tagihan dan pembayaran pelanggan"
        Page.MORE -> "Semua menu & pengaturan"
        Page.STOCKCHECK -> "Samakan stok aplikasi dengan stok toko"
        Page.LOSTITEMS -> "Catatan barang hilang dari cek stok"
        Page.LOWSTOCK -> "Stok hampir habis, kedaluwarsa, dan harga jual perlu dicek"
        Page.RETURNS -> "Barang reject yang diambil sales untuk diganti"
        Page.PENDING -> "Bon titipan pelanggan: scan & cocokkan barangnya"
        Page.LOYALTY -> "Aturan poin dan diskon, hanya untuk pemilik toko"
        Page.CASH -> "Modal recehan untuk kembalian & cek uang di laci"
        Page.HISTORY -> "Semua transaksi tersimpan"
        Page.REPORT -> "Ringkasan omzet dan penjualan"
        Page.TELEGRAM -> "Pengaturan dan laporan melalui Telegram"
        Page.TEXT -> "Tulisan bebas"
        Page.IMAGE -> "Foto & logo struk"
        Page.CODE -> "Link, WhatsApp, kode barang"
        Page.CHROME -> "Halaman web, PDF & aplikasi lain"
        Page.PRINTER -> "Koneksi & ukuran kertas"
        Page.DOCUMENT -> "Pilih dokumen PDF atau TXT"
        Page.HOME -> null
    }

    private fun navIdFor(root: Page): Int = when (root) {
        Page.PRODUCTS -> R.id.navProducts
        Page.RECEIPT -> R.id.navTransaction
        Page.RETURNS -> R.id.navMore
        Page.PENDING -> R.id.navMore
        Page.LOYALTY -> R.id.navMore
        Page.CASH -> R.id.navMore
        Page.TELEGRAM -> R.id.navTelegram
        Page.MORE -> R.id.navMore
        else -> R.id.navHome
    }

    private fun rootForNav(itemId: Int): Page = when (itemId) {
        R.id.navProducts -> Page.PRODUCTS
        R.id.navTransaction -> Page.RECEIPT
        R.id.navTelegram -> Page.TELEGRAM
        R.id.navMore -> Page.MORE
        else -> Page.HOME
    }

    private fun setupNavigation() {
        // Ikon navigasi memakai warna masing-masing agar lebih mudah dikenali.
        binding.bottomNav.itemIconTintList = null
        binding.bottomNav.isItemActiveIndicatorEnabled = false // tab aktif digambar oleh bg_nav_item
        binding.bottomNav.setOnItemSelectedListener { item ->
            if (!syncingNav) {
                val root = rootForNav(item.itemId)
                requestPageAccess(root) {
                    navForward = rootIndex(root) >= rootIndex(pageStack.firstOrNull() ?: Page.HOME)
                    pageStack.clear()
                    pageStack.add(root)
                    showPage(root)
                }
            }
            true
        }
        // Menekan menu yang sedang aktif: kembali ke halaman utamanya / ke atas.
        binding.bottomNav.setOnItemReselectedListener { item ->
            val root = rootForNav(item.itemId)
            if (pageStack.size > 1) {
                requestPageAccess(root) {
                    navForward = false
                    pageStack.clear()
                    pageStack.add(root)
                    showPage(root)
                }
            } else if (root == Page.HOME) {
                binding.scrollHome.smoothScrollTo(0, 0)
            } else {
                binding.scrollView.smoothScrollTo(0, 0)
            }
        }
        binding.btnBack.setOnClickListener { goBack() }
        binding.chipTopPrinter.setOnClickListener { openPage(Page.PRINTER) }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!goBack()) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })

        // Beranda
        val h = binding.sectionHome
        // Kartu mode & printer dijaga tetap transparan/biru, tidak dicat ulang oleh Mode Kaca.
        h.toggleDayNight.setTag(R.id.tag_glass_applied, true)
        h.cardHomePrinter.setTag(R.id.tag_glass_applied, true)
        // Kartu printer di Beranda membuka menu Printer Bluetooth di aplikasi.
        h.cardHomePrinter.setOnClickListener { openPage(Page.PRINTER) }
        h.cardHomeSales.setOnClickListener { showTrafficDialog() }
        h.tileReceipt.setOnClickListener { openPage(Page.RECEIPT) }
        h.tileProducts.setOnClickListener { openPage(Page.PRODUCTS) }
        h.tileCustomers.setOnClickListener { openPage(Page.CUSTOMERS) }
        h.tileHistory.setOnClickListener { openPage(Page.HISTORY) }
        h.tileText.setOnClickListener { openPage(Page.TEXT) }
        h.tileStoreType.setOnClickListener { requireOwnerPin("Verifikasi pemilik untuk mengubah jenis toko.", "store_profile") { showStoreTypeDialog() } }
        updateStoreTypeTile()
        h.tileCode.setOnClickListener { openPage(Page.CODE) }
        h.tileStockCheck.setOnClickListener { openPage(Page.STOCKCHECK) }
        h.tileLostItems.setOnClickListener { openPage(Page.LOSTITEMS) }
        h.tileReturns.setOnClickListener { openPage(Page.RETURNS) }
        h.tileTelegram.setOnClickListener { openPage(Page.TELEGRAM) }
        binding.sectionMore.rowMoreHomeMenus.setOnClickListener { showHomeMenuPicker() }
        renderHomeMenus()
        h.btnHomeSeeAll.setOnClickListener { openPage(Page.HISTORY) }
        setupDayNightToggle()
        applyNeonHomeTiles()
        removeNightModeShadows()
        if (prefs.themeMode == GlassTheme.MODE) GlassTheme.install(this, binding.root as ViewGroup)
        applyAppBackground()
        // Lainnya
        val m = binding.sectionMore
        m.rowMoreBackground.setOnClickListener { showBackgroundDialog() }
        m.rowMoreStoreName.setOnClickListener { requireOwnerPin("Verifikasi pemilik untuk mengubah nama toko.", "store_profile") { showStoreNameDialog() } }
        m.rowMoreStoreLogo.setOnClickListener { requireOwnerPin("Verifikasi pemilik untuk mengubah logo toko.", "store_profile") { showStoreLogoOptions() } }
        m.rowMoreDocument.setOnClickListener { openPage(Page.DOCUMENT) }
        m.rowMoreImage.setOnClickListener { openPage(Page.IMAGE) }
        m.rowMoreChrome.setOnClickListener { openPage(Page.CHROME) }
        m.rowMorePrinter.setOnClickListener { openPage(Page.PRINTER) }
        m.rowMorePin.setOnClickListener { manageOwnerPin() }
        m.rowMoreSecurity.setOnClickListener { showSecuritySettings() }
        m.rowMoreGuide.setOnClickListener { startActivity(Intent(this, GuideActivity::class.java)) }
        updateSecurityStatus()
        addMainMenuDirectory()
        addManagementMenuRows()
        setupMoreGroupCollapse()
        refreshActivationRow()
        m.rowActivation.setOnClickListener { showActivationDialog() }

        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            null
        }
        m.txtAppVersion.text = if (version.isNullOrBlank()) "KasIm Kasir Pintar V2.1" else "KasIm Kasir Pintar V$version"

        // Menu bawah disembunyikan saat keyboard terbuka, agar ruang isian lebih lega.
        binding.rootLayout.viewTreeObserver.addOnGlobalLayoutListener {
            val visible = Rect()
            binding.rootLayout.getWindowVisibleDisplayFrame(visible)
            val screen = binding.rootLayout.rootView.height
            val keyboardOpen = screen > 0 && screen - visible.bottom > screen * 0.15
            if (binding.bottomNav.isVisible == keyboardOpen) binding.bottomNav.isVisible = !keyboardOpen
        }
    }

    /**
     * Mode malam: setiap kotak menu di Beranda bersinar neon dengan warnanya sendiri
     * (cyan, merah muda, ungu, hijau, kuning, biru). Garis tepi neon dan bayangan berwarna
     * untuk kartu lain datang dari tema malam (values-night/themes.xml).
     * Bayangan berwarna butuh Android 9+; di versi lama hanya garis tepi neon yang tampil.
     */
    /** Mode malam tetap mempertahankan garis neon, tetapi seluruh glow/bayangan dimatikan. */
    private fun removeNightModeShadows() {
        if (!isNightModeActive()) return

        fun clearShadows(view: View) {
            view.elevation = 0f
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                view.outlineSpotShadowColor = 0x00000000
                view.outlineAmbientShadowColor = 0x00000000
            }
            if (view is TextView) view.setShadowLayer(0f, 0f, 0f, 0x00000000)
            if (view is MaterialCardView) view.cardElevation = 0f
            if (view is ViewGroup) {
                for (index in 0 until view.childCount) clearShadows(view.getChildAt(index))
            }
        }

        clearShadows(binding.root)
    }

    private data class HomeMenuOption(
        val id: String,
        val title: String,
        val icon: Int,
        val action: () -> Unit
    )

    /** Katalog seluruh fitur aplikasi yang dapat dipasang sebagai pintasan Beranda. */
    private fun homeMenuOptions(): List<HomeMenuOption> = listOf(
        HomeMenuOption("cash", "Modal Kas Harian", R.drawable.more3d_cash) { openPage(Page.CASH) },
        HomeMenuOption("schedule", "Jadwal Toko & Pengingat", R.drawable.more3d_store) { showScheduleSettings() },
        HomeMenuOption("customers", "Pelanggan", R.drawable.home3d_customer) { openPage(Page.CUSTOMERS) },
        HomeMenuOption("debts", "Hutang", R.drawable.home3d_debt) { openPage(Page.DEBTS) },
        HomeMenuOption("purchase_scan", "Scan Struk Pembelian", R.drawable.home3d_scan) { choosePurchaseReceiptSource() },
        HomeMenuOption("archive", "Arsip", R.drawable.home3d_archive_new) {
            requireOwnerPin("Masukkan PIN pemilik untuk mengelola arsip dan penghapusan riwayat.", "archive") { showArchiveHistory() }
        },
        HomeMenuOption("backup", "Backup & Restore", R.drawable.home3d_backup) {
            requireOwnerPin("Verifikasi pemilik untuk membuat atau memulihkan backup.", "backup") { showBackupOptions() }
        },
        HomeMenuOption("pending", "Pesanan Nanti", R.drawable.more3d_pending) { pendingOpenOrderId = null; openPage(Page.PENDING) },
        HomeMenuOption("loyalty", "Poin & Diskon", R.drawable.more3d_loyalty) {
            requireOwnerPin("Poin dan diskon hanya boleh diatur oleh pemilik toko.", "loyalty") { openPage(Page.LOYALTY) }
        },
        HomeMenuOption("text", "Cetak Teks", R.drawable.home3d_print) { openPage(Page.TEXT) },
        HomeMenuOption("store_type", "Jenis Toko", R.drawable.more3d_store_mode) {
            requireOwnerPin("Verifikasi pemilik untuk mengubah jenis toko.", "store_profile") { showStoreTypeDialog() }
        },
        HomeMenuOption("code", "QR / Barcode", R.drawable.tile_qr) { openPage(Page.CODE) },
        HomeMenuOption("receipt", "Transaksi", R.drawable.home3d_transaction) { openPage(Page.RECEIPT) },
        HomeMenuOption("products", "Produk", R.drawable.home3d_product) { openPage(Page.PRODUCTS) },
        HomeMenuOption("report", "Laporan", R.drawable.home3d_report) { openPage(Page.REPORT) },
        HomeMenuOption("history", "Riwayat", R.drawable.home3d_history) { openPage(Page.HISTORY) },
        HomeMenuOption("stock_check", "Cek Stok", R.drawable.home3d_product) { openPage(Page.STOCKCHECK) },
        HomeMenuOption("low_stock", "Peringatan Stok", R.drawable.more3d_stock_alert) { openPage(Page.LOWSTOCK) },
        HomeMenuOption("lost_items", "Barang Hilang", R.drawable.home3d_archive_new) { openPage(Page.LOSTITEMS) },
        HomeMenuOption("returns", "Retur Barang", R.drawable.home3d_history) { openPage(Page.RETURNS) },
        HomeMenuOption("telegram", "Telegram", R.drawable.ic_nav_telegram) { openPage(Page.TELEGRAM) },

        // Dokumen & Cetak
        HomeMenuOption("document", "Upload Dokumen", R.drawable.more3d_document) { openPage(Page.DOCUMENT) },
        HomeMenuOption("image", "Cetak Gambar", R.drawable.home3d_print) { openPage(Page.IMAGE) },
        HomeMenuOption("chrome", "Cetak dari Chrome", R.drawable.more3d_web) { openPage(Page.CHROME) },
        HomeMenuOption("printer", "Printer Bluetooth", R.drawable.more3d_printer) { openPage(Page.PRINTER) },

        // Manajemen Toko
        HomeMenuOption("checklist", "Cek Buka & Tutup Toko", R.drawable.btn3d_check) { showChecklistDialog(StoreSchedule.phaseNow(this)) },
        HomeMenuOption("expenses", "Pengeluaran Toko", R.drawable.more3d_expense) { showExpenses() },
        HomeMenuOption("supplier_debts", "Hutang Supplier", R.drawable.more3d_supplier_debt) { showSupplierDebts() },
        HomeMenuOption("cashier_voice", "Asisten Suara Kasir", R.drawable.ic_nav_telegram) { showCashierVoiceSettings() },
        HomeMenuOption("activity_log", "Catatan Aktivitas", R.drawable.more3d_activity_log) {
            requireOwnerPin("Catatan aktivitas hanya boleh dilihat pemilik toko.", "activity_log") { showActivityLog() }
        },
        HomeMenuOption("stock_history", "Riwayat Stok", R.drawable.more3d_stock_history) { showStockHistory() },
        HomeMenuOption("cashier_management", "Manajemen Kasir", R.drawable.more3d_pin) { showCashierManagement() },
        HomeMenuOption("restock_scan", "Scan Barcode Stok Masuk", R.drawable.home3d_scan) { scanForRestock() },

        HomeMenuOption("thr", "THR", R.drawable.more3d_thr) { showThr() },

        // Pengaturan toko
        HomeMenuOption("store_name", "Nama Toko", R.drawable.more3d_store) {
            requireOwnerPin("Verifikasi pemilik untuk mengubah nama toko.", "store_profile") { showStoreNameDialog() }
        },
        HomeMenuOption("store_logo", "Logo Toko", R.drawable.tile_logo) {
            requireOwnerPin("Verifikasi pemilik untuk mengubah logo toko.", "store_profile") { showStoreLogoOptions() }
        },
        HomeMenuOption("background", "Latar Belakang", R.drawable.tile_background) { showBackgroundDialog() },
        HomeMenuOption("owner_pin", "PIN Pemilik", R.drawable.more3d_pin) { manageOwnerPin() },
        HomeMenuOption("security", "Keamanan & Kunci Menu", R.drawable.more3d_security) { showSecuritySettings() },
        HomeMenuOption("guide", "Panduan Penggunaan", R.drawable.more3d_document) {
            startActivity(Intent(this, GuideActivity::class.java))
        },
        HomeMenuOption("activation", "Kode Aktivasi", R.drawable.tile_lock) { showActivationDialog() }
    )

    private fun homeMenuTileSlots(): List<View> {
        val h = binding.sectionHome
        return listOf(
            h.tileReceipt, h.tileProducts, h.tileCustomers, h.tileDebts,
            h.tilePurchaseScan, h.tileArchive, h.tileBackup, h.tileReport,
            h.tileHistory, h.tileText, h.tileStoreType, h.tileCode,
            h.tileStockCheck, h.tileLostItems, h.tileReturns, h.tileTelegram
        )
    }

    private fun findTileChild(view: View, type: Class<out View>): View? {
        if (type.isInstance(view)) return view
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) findTileChild(view.getChildAt(i), type)?.let { return it }
        }
        return null
    }

    private fun renderHomeMenus() {
        val options = homeMenuOptions()
        val selectedIds = prefs.homeMenuIds
        val selected = options.filter { it.id in selectedIds }.take(16)
        val slots = homeMenuTileSlots()
        slots.forEachIndexed { index, tile ->
            val option = selected.getOrNull(index)
            if (option == null) {
                tile.visibility = View.GONE
                tile.setOnClickListener(null)
            } else {
                tile.visibility = View.VISIBLE
                (findTileChild(tile, ImageView::class.java) as? ImageView)?.setImageResource(option.icon)
                (findTileChild(tile, TextView::class.java) as? TextView)?.text =
                    if (option.id == "store_type") "Toko ${StoreType.displayName}" else option.title
                tile.setOnClickListener { option.action() }
            }
        }
        slots.mapNotNull { it.parent as? View }.distinct().forEach { row ->
            val group = row as? ViewGroup
            row.visibility = if (group != null && (0 until group.childCount).any { group.getChildAt(it).visibility == View.VISIBLE }) View.VISIBLE else View.GONE
        }
        binding.sectionHome.homeExtraMenuRow.visibility = if (selected.size > 12) View.VISIBLE else View.GONE
        binding.sectionMore.txtMoreHomeMenus.text = "${selected.size} dari ${options.size} menu tersedia (maksimal 16)"
    }

    private fun showHomeMenuPicker() {
        val options = homeMenuOptions()
        val selected = prefs.homeMenuIds.toMutableSet().apply { retainAll(options.map { it.id }.toSet()) }
        val labels = options.map { it.title }.toTypedArray()
        val checked = BooleanArray(options.size) { options[it].id in selected }
        lateinit var dialog: androidx.appcompat.app.AlertDialog
        dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Atur Menu Beranda — Pilih 4 sampai 16 menu")
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                if (isChecked) {
                    if (selected.size < 16) selected.add(options[which].id)
                    else {
                        dialog.listView.setItemChecked(which, false)
                        toast("Maksimal 16 menu. Hapus pilihan lain terlebih dahulu.")
                    }
                } else selected.remove(options[which].id)
            }
            .setNegativeButton("Batal", null)
            .setNeutralButton("Pilih 16 Pertama", null)
            .setPositiveButton("Simpan", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                selected.clear()
                selected.addAll(options.take(16).map { it.id })
                options.indices.forEach { index -> dialog.listView.setItemChecked(index, index < 16) }
                toast("16 menu dipilih. Anda masih bisa mengganti pilihan secara manual.")
            }
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (selected.size !in 4..16) {
                    toast("Pilih minimal 4 dan maksimal 16 menu.")
                    return@setOnClickListener
                }
                prefs.homeMenuIds = selected
                renderHomeMenus()
                dialog.dismiss()
                toast("Menu Beranda berhasil disimpan.")
            }
        }
        dialog.show()
    }

    private fun applyNeonHomeTiles() {
        if (!isNightModeActive()) return
        val h = binding.sectionHome
        val palette = listOf(
            R.color.neon_cyan, R.color.neon_pink, R.color.neon_violet,
            R.color.neon_green, R.color.neon_amber, R.color.neon_blue
        ).map { ContextCompat.getColor(this, it) }
        val tiles = listOf(
            h.tileReceipt, h.tileProducts, h.tileCustomers, h.tileDebts,
            h.tilePurchaseScan, h.tileArchive, h.tileBackup, h.tileReport,
            h.tileHistory, h.tileText, h.tileStoreType, h.tileCode,
            h.tileStockCheck, h.tileLostItems, h.tileReturns, h.tileTelegram
        )
        tiles.forEachIndexed { index, tile ->
            val color = palette[index % palette.size]
            tile.setStrokeColor((color and 0x00FFFFFF) or 0xB3000000.toInt())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                tile.outlineSpotShadowColor = color
                tile.outlineAmbientShadowColor = color
            }
        }
    }

    /** Membuka pengaturan Bluetooth sistem (menyalakan Bluetooth / memasangkan printer). */
    private fun openBluetoothSettings() {
        try {
            startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        } catch (e: ActivityNotFoundException) {
            toast("Buka Pengaturan > Bluetooth secara manual.")
        }
    }


    /** Menyimpan tangkapan layar (termasuk bulatan toggle yang sudah bergeser) untuk transisi tema. */
    private fun captureThemeSnapshot() {
        try {
            val decor = window.decorView
            if (decor.width <= 0 || decor.height <= 0) return
            val bmp = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
            decor.draw(Canvas(bmp))
            themeSwitchSnapshot?.recycle()
            themeSwitchSnapshot = bmp
        } catch (_: Throwable) {
            themeSwitchSnapshot = null
        }
    }

    /**
     * Dipanggil di Activity baru setelah pergantian tema: menampilkan tangkapan layar lama
     * di atas tampilan baru, lalu memudarkannya setelah tampilan baru selesai digambar.
     */
    private fun playThemeSwitchFade() {
        val snapshot = themeSwitchSnapshot ?: return
        themeSwitchSnapshot = null
        val decor = window.decorView as? ViewGroup ?: run { snapshot.recycle(); return }
        val overlay = ImageView(this).apply {
            setImageBitmap(snapshot)
            scaleType = ImageView.ScaleType.FIT_XY
            isClickable = true // cegah ketukan tembus selama transisi
            elevation = 1000f
        }
        decor.addView(overlay, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        // Tunggu tampilan baru benar-benar digambar sebelum mulai memudar.
        binding.root.viewTreeObserver.addOnPreDrawListener(object : android.view.ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                binding.root.viewTreeObserver.removeOnPreDrawListener(this)
                overlay.animate().alpha(0f).setDuration(180L)
                    .setInterpolator(android.view.animation.PathInterpolator(0.4f, 0f, 0.2f, 1f)).withEndAction {
                    decor.removeView(overlay)
                    snapshot.recycle()
                }.start()
                return true
            }
        })
    }

    /** True bila tampilan sedang mode malam (mengikuti sistem HP bila belum pernah dipilih). */
    private fun isNightModeActive(): Boolean = when (prefs.themeMode) {
        "dark", GlassTheme.MODE -> true
        "light" -> false
        else -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
    }

    /**
     * Tombol matahari/bulan di kanan atas Beranda. Ketuk untuk berganti siang <-> malam;
     * pilihan disimpan dan langsung diterapkan.
     */
    private fun setupDayNightToggle() {
        val h = binding.sectionHome
        fun render(mode: String, animate: Boolean = false) {
            // Hanya satu ikon sesuai mode aktif: siang = matahari, malam = bulan, kaca = panel kaca.
            val icon = when (mode) {
                GlassTheme.MODE -> R.drawable.btn3d_glass
                "dark" -> R.drawable.btn3d_moon
                else -> R.drawable.btn3d_sun
            }
            h.imgThemeIcon.setImageResource(icon)
            h.toggleDayNight.contentDescription = when (mode) {
                GlassTheme.MODE -> "Mode kaca aktif. Ketuk untuk mode siang"
                "dark" -> "Mode malam aktif. Ketuk untuk mode kaca"
                else -> "Mode siang aktif. Ketuk untuk mode malam"
            }
        }

        fun currentMode(): String = when {
            prefs.themeMode == GlassTheme.MODE -> GlassTheme.MODE
            isNightModeActive() -> "dark"
            else -> "light"
        }

        render(currentMode())
        h.toggleDayNight.setOnClickListener {
            if (themeSwitching) return@setOnClickListener
            themeSwitching = true
            // Urutan ketukan: Siang -> Malam -> Kaca -> Siang.
            val next = when (currentMode()) {
                "light" -> "dark"
                "dark" -> GlassTheme.MODE
                else -> "light"
            }
            val goNight = next != "light"
            prefs.themeMode = next
            // Bulatan hanya dianimasikan untuk Kaca (tanpa buat ulang layar). Untuk siang/malam,
            // Activity dibuat ulang, jadi bulatan langsung di posisi akhir agar foto layar sudah benar.
            render(next, animate = next == GlassTheme.MODE)
            if (next == GlassTheme.MODE) {
                // Malam -> Kaca memakai warna yang sama: terapkan langsung, tanpa menunggu dan tanpa buat ulang layar.
                themeSwitching = false
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                GlassTheme.install(this, binding.root as ViewGroup)
                return@setOnClickListener
            }
            // Langsung ganti tanpa menunggu: foto layar saat ini dipakai sebagai penutup selama
            // Activity dibuat ulang, lalu dipudarkan cepat. Bulatan toggle sudah tampil di posisi baru.
            captureThemeSnapshot()
            val mine = themeSwitchSnapshot
            themeCarry = ThemeCarry(products, customers, debts, loyalty)
            AppCompatDelegate.setDefaultNightMode(
                if (goNight) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
            // Bila Activity ternyata tidak dibuat ulang (tema sudah sama dengan sistem),
            // buang foto layar lama agar tidak dipakai di pembuatan Activity berikutnya.
            h.toggleDayNight.postDelayed({
                themeSwitching = false
                if (themeSwitchSnapshot === mine) { themeSwitchSnapshot = null; themeCarry = null }
            }, 800L)
        }
    }

    /**
     * Direktori permanen untuk semua menu utama kasir.
     * Daftar ini tidak mengikuti centang Menu Beranda: menu yang disembunyikan
     * dari Beranda tetap bisa dibuka dari Lainnya > Semua Menu Utama.
     * Klik diteruskan ke tile asli agar alur, PIN, dan fungsi lama tetap dipakai.
     */
    private fun addMainMenuDirectory() {
        val root = binding.sectionMore.root as LinearLayout
        if (root.findViewWithTag<View>("kasim_all_main_menus") != null) return

        val heading = TextView(this).apply {
            tag = "kasim_all_main_menus_heading"
            text = "🧭  Semua Menu Utama"
            // Samakan dengan style SectionTitle
            textSize = 16f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(4), dp(16), 0, dp(8)) }
        }

        val card = MaterialCardView(this).apply {
            tag = "kasim_all_main_menus"
            radius = dp(18).toFloat()
            cardElevation = 0f
            setCardBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.card))
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(8))
        }
        card.addView(column)

        val options = homeMenuOptions()
        options.forEach { option ->
            val description = when (option.id) {
                "products" -> "Kelola daftar produk, harga, dan stok"
                "receipt" -> "Buat transaksi penjualan"
                "customers" -> "Kelola data pelanggan"
                "debts" -> "Catatan hutang dan piutang"
                "purchase_scan" -> "Pindai struk pembelian"
                "archive" -> "Arsip dan pengelolaan riwayat"
                "backup" -> "Buat atau pulihkan cadangan data"
                "report" -> "Lihat laporan dan rekap"
                "history" -> "Lihat riwayat penjualan"
                "text" -> "Cetak teks melalui printer"
                "store_type" -> "Atur jenis toko"
                "thr" -> "Catat THR yang diberikan"
                "code" -> "Buat atau pindai QR Code dan Barcode"
                "stock_check" -> "Periksa dan cocokkan stok"
                "lost_items" -> "Catat barang hilang"
                "returns" -> "Kelola retur barang"
                "telegram" -> "Buka fitur Telegram"
                else -> "Buka ${option.title}"
            }
            managementRow(column, option.title, description, "📌", option.icon) {
                // Gunakan aksi asli yang sama dengan pintasan di Beranda.
                option.action()
            }
        }

        val subtitle = TextView(this).apply {
            text = "Semua menu tetap tersedia di sini, termasuk menu yang tidak ditampilkan di Beranda."
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(dp(4), dp(4), dp(4), dp(8))
        }

        // Sisipkan setelah kartu Panduan dan Menu Beranda, sebelum Dokumen & Cetak.
        val insertAt = minOf(2, root.childCount)
        root.addView(heading, insertAt)
        root.addView(subtitle, insertAt + 1)
        root.addView(card, insertAt + 2)
        card.visibility = View.GONE
        heading.isClickable = true
        heading.isFocusable = true
        heading.setOnClickListener { Motion.toggleMenu(card) }
    }

    /** Ikon direktori Lainnya memakai aset 3D yang sama persis dengan ikon Beranda. */
    private fun menuIconForId(id: String): Int = when (id) {
        "receipt" -> R.drawable.home3d_transaction
        "products", "stock_check" -> R.drawable.home3d_product
        "customers" -> R.drawable.home3d_customer
        "debts" -> R.drawable.home3d_debt
        "purchase_scan" -> R.drawable.home3d_scan
        "archive", "lost_items" -> R.drawable.home3d_archive_new
        "backup" -> R.drawable.home3d_backup
        "report" -> R.drawable.home3d_report
        "history", "returns" -> R.drawable.home3d_history
        "text" -> R.drawable.home3d_print
        "store_type" -> R.drawable.more3d_store_mode
        "code" -> R.drawable.tile_qr
        "telegram" -> R.drawable.ic_nav_telegram
        else -> R.drawable.more3d_document
    }

    private fun addManagementMenuRows() {
        val root = binding.sectionMore.root as LinearLayout
        val heading = TextView(this).apply {
            id = View.generateViewId()
            text = "🏪  Manajemen Toko"
            // Samakan dengan style SectionTitle (Dokumen & Cetak, Pengaturan, dst.)
            textSize = 16f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(4), dp(16), 0, dp(8)) }
            isClickable = true; isFocusable = true
        }
        val card = com.google.android.material.card.MaterialCardView(this).apply {
            id = View.generateViewId()
            radius = dp(18).toFloat(); cardElevation = 0f
            setCardBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.card))
            val column = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(8), dp(14), dp(8)) }
            addView(column)
            managementRow(column, "Cek buka & tutup toko", "Daftar yang harus dicek: stok, modal kas, hutang, dan lainnya", "📋") { showChecklistDialog(StoreSchedule.phaseNow(this@MainActivity)) }
            managementRow(column, "Cek stok", "Cocokkan stok aplikasi dengan stok asli di toko (PIN pemilik)", "✅") { openPage(Page.STOCKCHECK) }
            managementRow(column, "Peringatan stok", "Produk habis, menipis, kedaluwarsa, dan harga beli naik", "⚠️", R.drawable.more3d_stock_alert) { openPage(Page.LOWSTOCK) }
            managementRow(column, "Pengeluaran toko", "Catat biaya dan lihat total pengeluaran", "💸") { showExpenses() }
            managementRow(column, "Hutang supplier", "Catat hutang sales/distributor, jatuh tempo, dan cicilan", "📦") { showSupplierDebts() }
            managementRow(column, "Asisten suara kasir", "Bacakan nama produk, harga, dan total saat barang ditambahkan", "🔊") { showCashierVoiceSettings() }
            managementRow(column, "Catatan aktivitas", "Siapa & kapan hapus transaksi, ubah modal/poin, pakai PIN pemilik", "🕵️") {
                requireOwnerPin("Catatan aktivitas hanya boleh dilihat pemilik toko.", "activity_log") { showActivityLog() }
            }
            managementRow(column, "Retur barang", "Catat barang reject yang diambil sales & status tukar", "↩️") { openPage(Page.RETURNS) }
            managementRow(column, "Riwayat stok", "Lihat stok masuk, penjualan, dan koreksi", "📋") { showStockHistory() }
            managementRow(column, "Manajemen kasir", "Satu akun pemilik dengan PIN", "🔐") { showCashierManagement() }
            managementRow(column, "Scan barcode stok masuk", "Scan produk lalu tambah jumlah stok", "📷") { scanForRestock() }
        }
        val contactHeading = root.findViewById<View>(R.id.headingContactFatih)
        val insertAt = if (contactHeading != null) root.indexOfChild(contactHeading) else (root.childCount - 1).coerceAtLeast(0)
        root.addView(heading, insertAt)
        root.addView(card, insertAt + 1)
        card.visibility = View.GONE
        heading.setOnClickListener {
            Motion.toggleMenu(card)
        }
    }

    private fun showCashierVoiceSettings() {
        val enabled = CheckBox(this).apply {
            text = "Aktifkan suara otomatis saat produk masuk ke transaksi"
            isChecked = prefs.voiceAssistantEnabled
            setPadding(dp(8), dp(10), dp(8), dp(10))
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Asisten suara kasir")
            .setMessage("Saat produk dipindai atau ditambahkan, aplikasi membacakan nama produk, harga/jumlah, dan total belanja terbaru. Suara menggunakan mesin Text-to-Speech di HP.")
            .setView(enabled)
            .setNeutralButton("Tes suara") { _, _ ->
                if (::cashierVoice.isInitialized) cashierVoice.speakTest()
            }
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->
                prefs.voiceAssistantEnabled = enabled.isChecked
                toast(if (enabled.isChecked) "Asisten suara diaktifkan" else "Asisten suara dinonaktifkan")
            }
            .showWithTopClose()
    }

    private fun setupMoreGroupCollapse() {
        val root = binding.sectionMore.root
        // Hanya gunakan grup yang memang tersedia di section_more.xml.
        // headingMoreMain/cardMoreMain tidak didefinisikan pada layout.
        val groups: List<Pair<Int, Int>> = listOf(
            R.id.headingMoreFeatures to R.id.cardMoreFeatures,
            R.id.headingMoreSettings to R.id.cardMoreSettings
        )
        groups.forEach { (headingId, cardId) ->
            val heading = root.findViewById<TextView>(headingId) ?: return@forEach
            val card = root.findViewById<View>(cardId) ?: return@forEach
            card.visibility = View.GONE
            heading.isClickable = true
            heading.isFocusable = true
            heading.setOnClickListener {
                Motion.toggleMenu(card)
            }
        }
    }

    private fun managementRow(parent: LinearLayout, title: String, subtitle: String, emoji: String, iconOverride: Int? = null, action: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(13), dp(4), dp(13)); isClickable = true; isFocusable = true
            setOnClickListener { action() }
        }
        val iconRes = iconOverride ?: when {
            title.contains("cek buka", ignoreCase = true) -> R.drawable.btn3d_check
            title.contains("jadwal", ignoreCase = true) -> R.drawable.more3d_store
            title.contains("cek stok", ignoreCase = true) -> R.drawable.btn3d_check
            title.contains("stok menipis", ignoreCase = true) -> R.drawable.more3d_stock_alert
            title.contains("pengeluaran", ignoreCase = true) -> R.drawable.more3d_expense
            title.contains("hutang supplier", ignoreCase = true) -> R.drawable.more3d_supplier_debt
            title.contains("catatan aktivitas", ignoreCase = true) -> R.drawable.more3d_activity_log
            title.contains("riwayat stok", ignoreCase = true) -> R.drawable.more3d_stock_history
            title.contains("kasir", ignoreCase = true) -> R.drawable.more3d_pin
            title.contains("barcode", ignoreCase = true) -> R.drawable.home3d_scan
            title.contains("pesanan nanti", ignoreCase = true) -> R.drawable.more3d_pending
            title.contains("poin", ignoreCase = true) || title.contains("diskon", ignoreCase = true) -> R.drawable.more3d_loyalty
            title.contains("modal", ignoreCase = true) -> R.drawable.more3d_cash
            title.contains("retur", ignoreCase = true) -> R.drawable.more3d_return
            else -> R.drawable.more3d_document
        }
        val icon = ImageView(this).apply {
            setImageResource(iconRes)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = title
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        }
        val textCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(12) } }
        textCol.addView(TextView(this).apply { text = title; textSize = 15f; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary)); setTypeface(typeface, Typeface.BOLD) })
        textCol.addView(TextView(this).apply { text = subtitle; textSize = 12f; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary) ) })
        row.addView(icon); row.addView(textCol); row.addView(TextView(this).apply { text = "›"; textSize = 25f; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_hint)) })
        parent.addView(row)
        parent.addView(View(this).apply { setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.divider)); layoutParams = LinearLayout.LayoutParams(-1, dp(1)) })
    }

    // ---------- Hutang supplier ----------
    private fun showSupplierDebts() {
        val debts = supplierDebtStore.all()
        val open = debts.filterNot { it.isPaid }
        val lines = open.map { d ->
            "${d.supplier} • Sisa Rp ${ReceiptFormatter.rupiah(d.remaining)}" +
                (if (d.dueDate.isNotBlank()) " • Jatuh tempo ${d.dueDate}" else "") +
                (if (d.isOverdue) " • TERLAMBAT" else "")
        }.toMutableList()
        lines.add("+ Tambah hutang supplier")
        MaterialAlertDialogBuilder(this).setTitle("Hutang supplier (${open.size} belum lunas)")
            .setItems(lines.toTypedArray()) { _, which ->
                if (which == lines.lastIndex) showAddSupplierDebt() else showSupplierDebtDetail(open[which])
            }.setNegativeButton("Tutup", null).showWithTopClose()
    }

    private fun showAddSupplierDebt() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun field(hint: String, numeric: Boolean = false) = EditText(this).apply {
            this.hint = hint
            if (numeric) inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true); box.addView(this, LinearLayout.LayoutParams(-1, -2))
        }
        val supplier = field("Nama sales / distributor")
        val ref = field("Nomor faktur / nota (opsional)")
        val amount = field("Total hutang (Rp)", true)
        formatRupiahInput(amount)
        val due = field("Jatuh tempo (YYYY-MM-DD)")
        val note = field("Catatan (opsional)")
        MaterialAlertDialogBuilder(this).setTitle("Tambah hutang supplier").setView(box)
            .setPositiveButton("Simpan", null).setNegativeButton("Batal", null).create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                        val value = parseNumber(amount.text?.toString()) ?: 0L
                        try {
                            supplierDebtStore.add(supplier.text.toString(), ref.text.toString(), value, due.text.toString().trim(), note.text.toString())
                            LocalBackup.autoBackupAsync(this); dialog.dismiss(); toast("Hutang supplier disimpan"); showSupplierDebts()
                        } catch (e: Exception) { amount.error = e.message ?: "Periksa isian" }
                    }
                }
                dialog.showWithTopClose()
            }
    }

    private fun showSupplierDebtDetail(debt: SupplierDebt) {
        val date = if (debt.dueDate.isBlank()) "Belum ditentukan" else debt.dueDate
        val message = "Supplier: ${debt.supplier}\nFaktur: ${debt.reference.ifBlank { "-" }}\n" +
            "Total: Rp ${ReceiptFormatter.rupiah(debt.principal)}\nTerbayar: Rp ${ReceiptFormatter.rupiah(debt.paid)}\n" +
            "Sisa: Rp ${ReceiptFormatter.rupiah(debt.remaining)}\nJatuh tempo: $date" +
            (if (debt.isOverdue) "\n⚠ SUDAH JATUH TEMPO" else "") +
            "\n\nRiwayat cicilan: " + (debt.payments.joinToString("\n") { "Rp ${ReceiptFormatter.rupiah(it.amount)} • ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID")).format(Date(it.time))}" }.ifBlank { "Belum ada" })
        val builder = MaterialAlertDialogBuilder(this).setTitle("Detail hutang supplier").setMessage(message)
            .setPositiveButton("Bayar / cicil", null).setNegativeButton("Tutup", null)
        if (debt.isPaid) builder.setNeutralButton("Hapus arsip lunas", null)
        builder.create().also { dialog ->
            dialog.setOnShowListener {
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                    val input = EditText(this).apply { hint = "Nominal pembayaran"; inputType = InputType.TYPE_CLASS_NUMBER }
                    formatRupiahInput(input)
                    MaterialAlertDialogBuilder(this).setTitle("Bayar hutang supplier").setView(input)
                        .setPositiveButton("Simpan") { _, _ ->
                            val amount = parseNumber(input.text?.toString()) ?: 0L
                            val saved = supplierDebtStore.addPayment(debt.id, amount)
                            if (saved == null) toast("Nominal tidak valid atau melebihi sisa hutang") else {
                                runCatching { expenseStore.add("Pembayaran hutang supplier", debt.supplier, amount) }
                                LocalBackup.autoBackupAsync(this); toast("Pembayaran dicatat dan mengurangi kas laci")
                            }
                            showSupplierDebtDetail(saved ?: debt)
                        }.setNegativeButton("Batal", null).showWithTopClose()
                    dialog.dismiss()
                }
                if (debt.isPaid) dialog.getButton(DialogInterface.BUTTON_NEUTRAL)?.setOnClickListener {
                    supplierDebtStore.deletePaid(debt.id); LocalBackup.autoBackupAsync(this); dialog.dismiss(); showSupplierDebts()
                }
            }
            dialog.showWithTopClose()
        }
    }

    // ---------- Scan struk pembelian sales ----------

    private data class PurchaseDraftLine(
        val name: EditText,
        val quantity: EditText,
        val unit: Spinner,
        val total: EditText,
        val sellingPrice: EditText
    )

    /**
     * Menambahkan ikon ⓘ kecil di sisi kanan [target]; ketuk untuk menampilkan petunjuk.
     * Ikon ikut tersembunyi bila [target] disembunyikan.
     */
    private fun attachInfoIcon(target: View, title: String, message: String) {
        val parent = target.parent as? ViewGroup ?: return
        val index = parent.indexOfChild(target)
        val oldLp = target.layoutParams as? ViewGroup.MarginLayoutParams
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
        parent.removeView(target)
        row.addView(target, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val size = (40 * resources.displayMetrics.density).toInt()
        val inset = (8 * resources.displayMetrics.density).toInt()
        val circle = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(ContextCompat.getColor(this@MainActivity, R.color.neon_blue))
        }
        val icon = TextView(this).apply {
            text = "i"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 13f
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
            gravity = android.view.Gravity.CENTER
            background = android.graphics.drawable.InsetDrawable(circle, inset)
            contentDescription = "Petunjuk: $title"
            isClickable = true
            setOnClickListener {
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton("Mengerti", null)
                    .show()
            }
        }
        row.addView(icon, LinearLayout.LayoutParams(size, size))
        val rowLp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        if (oldLp != null) rowLp.setMargins(oldLp.leftMargin, oldLp.topMargin, oldLp.rightMargin, oldLp.bottomMargin)
        parent.addView(row, index, rowLp)
        // Samakan tampil/sembunyi ikon dengan targetnya.
        fun sync() { icon.visibility = if (target.visibility == View.VISIBLE) View.VISIBLE else View.GONE }
        sync()
        target.viewTreeObserver.addOnGlobalLayoutListener { sync() }
    }

    /** Pilihan satuan beli: Pcs, Pack, Dus. */
    private fun purchaseUnitOptions(): Array<String> =
        arrayOf("Pcs", "Pack", "Dus")

    /** Adapter saran nama produk: cocok bila nama memuat ketikan (seperti pencarian), bukan hanya awalan. */
    private inner class ProductNameSuggestAdapter(names: List<String>) :
        ArrayAdapter<String>(this@MainActivity, android.R.layout.simple_dropdown_item_1line, ArrayList(names)) {
        private val all = ArrayList(names)
        private val shown = ArrayList<String>()
        override fun getCount() = shown.size
        override fun getItem(position: Int): String = shown[position]
        override fun getFilter(): android.widget.Filter = object : android.widget.Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val q = normalizePurchaseName(constraint?.toString().orEmpty())
                val list = if (q.isEmpty()) emptyList()
                else all.filter { normalizePurchaseName(it).contains(q) }
                    .sortedBy { if (normalizePurchaseName(it).startsWith(q)) 0 else 1 }
                    .take(8)
                return FilterResults().apply { values = list; count = list.size }
            }
            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults) {
                shown.clear()
                shown.addAll(results.values as List<String>)
                notifyDataSetChanged()
            }
        }
    }

    /** Jumlah satuan dasar dalam 1 [unit] untuk produk ini; null bila isi pack/dus belum diketahui. */
    private fun purchaseUnitMultiplier(product: Product?, unit: String): Int? = when (unit) {
        "Pack" -> when {
            product == null -> null
            !product.sellsBase && product.hasPack -> 1
            product.packQty >= 2 -> product.packQty
            else -> null
        }
        "Dus" -> when {
            product == null -> null
            !product.sellsBase && product.hasPack && product.dusPackQty >= 1 -> product.dusPackQty
            !product.sellsBase && product.dusQty >= 1 -> 1
            product.dusQty >= 2 -> product.dusQty
            else -> null
        }
        else -> 1   // Pcs / Renceng = satuan dasar
    }

    private fun choosePurchaseReceiptSource() {
        pendingBonMode = false
        MaterialAlertDialogBuilder(this)
            .setTitle("Scan struk pembelian")
            .setItems(arrayOf("📷  Foto dengan kamera", "🖼️  Pilih foto dari galeri", "✍️  Input manual tanpa foto")) { _, which ->
                when (which) {
                    0 -> takePurchaseReceiptPhoto()
                    1 -> receiptGalleryLauncher.launch("image/*")
                    2 -> showPurchaseReview("")
                }
            }.show()
    }

    private fun takePurchaseReceiptPhoto() {
        runCatching {
            val photo = File(cacheDir, "purchase_receipt_${System.currentTimeMillis()}.jpg")
            pendingReceiptPhoto = photo
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", photo)
            receiptCameraLauncher.launch(uri)
        }.onFailure { showError("Tidak bisa membuka kamera: ${it.message}") }
    }

    private fun processPurchaseReceipt(uri: Uri) {
        toast("Membaca tulisan pada struk…")
        runCatching { InputImage.fromFilePath(this, uri) }
            .onSuccess { image ->
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        recognizer.close()
                        showPurchaseReview(result.text)
                    }
                    .addOnFailureListener { error ->
                        recognizer.close()
                        showError("Struk belum bisa dibaca. Kamu tetap bisa input manual.\n\n${error.localizedMessage ?: "Coba foto ulang dengan pencahayaan lebih baik."}")
                    }
            }
            .onFailure { showError("Foto tidak bisa dibuka: ${it.message}") }
    }

    private fun parsePurchaseLines(ocrText: String): List<Triple<String, Int, Long>> {
        val result = mutableListOf<Triple<String, Int, Long>>()
        val ignored = Regex("(?i)total|subtotal|tunai|kembali|diskon|ppn|tanggal|invoice|nota|faktur|supplier|sales|alamat|telp|terima kasih")
        fun amountOf(value: String): Long? = value.filter(Char::isDigit).toLongOrNull()?.takeIf { it > 0L }
        fun add(nameRaw: String, qtyRaw: String, amountRaw: String) {
            val name = nameRaw.trim().replace(Regex("\\s+"), " ").trim('-', ':', '.', '|')
            val qty = qtyRaw.filter(Char::isDigit).toIntOrNull() ?: return
            val amount = amountOf(amountRaw) ?: return
            if (name.length >= 2 && name.any(Char::isLetter) && qty in 1..100000) {
                result += Triple(name, qty, amount)
            }
        }
        val lines = ocrText.lines().map { it.trim().replace(Regex("\\s+"), " ") }.filter { it.isNotBlank() }
        val patterns = listOf(
            Regex("(?i)^\\s*(\\d{1,5})\\s*[xX×]?\\s+(.+?)\\s+(?:rp\\.?\\s*)?([0-9][0-9.,]*)\\s*$"),
            Regex("(?i)^\\s*(.+?)\\s+[xX×]?\\s*(\\d{1,5})\\s+(?:rp\\.?\\s*)?([0-9][0-9.,]*)\\s*$"),
            Regex("(?i)^\\s*(.+?)\\s+(\\d{1,5})\\s*[xX×]\\s*(?:rp\\.?\\s*)?([0-9][0-9.,]*)\\s*$")
        )
        lines.forEachIndexed { index, line ->
            if (ignored.containsMatchIn(line)) return@forEachIndexed
            val match = patterns.firstNotNullOfOrNull { it.find(line) }
            if (match != null) {
                val a = match.groupValues[1].trim()
                val b = match.groupValues[2].trim()
                if (a.all(Char::isDigit)) add(b, a, match.groupValues[3])
                else add(a, b, match.groupValues[3])
                return@forEachIndexed
            }
            // Struk supplier dapat menulis nama produk pada satu baris, lalu "6 x 2.000" pada baris berikutnya.
            // Angka setelah x adalah harga renceng; kolom review menyimpan total beli (qty x harga renceng).
            val nextLine = lines.getOrNull(index + 1)
            val qtyUnitPrice = nextLine?.let {
                Regex("(?i)^\\s*(\\d{1,5})\\s*[xX×]\\s*(?:rp\\.?\\s*)?([0-9][0-9.,]*)\\s*$").find(it)
            }
            if (qtyUnitPrice != null && !ignored.containsMatchIn(line) && line.any(Char::isLetter)) {
                val qty = qtyUnitPrice.groupValues[1].toIntOrNull()
                val unitPrice = amountOf(qtyUnitPrice.groupValues[2])
                if (qty != null && unitPrice != null && qty in 1..100000 && unitPrice <= Long.MAX_VALUE / qty) {
                    add(line, qty.toString(), (qty * unitPrice).toString())
                }
            }
        }
        return result.distinctBy { "${it.first.lowercase()}|${it.second}|${it.third}" }
    }

    private fun showPurchaseReview(ocrText: String) {
        val parsed = parsePurchaseLines(ocrText)
        val density = resources.displayMetrics.density
        fun d(v: Int) = (v * density).toInt()
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(d(4), d(4), d(4), d(4)) }
        val supplier = EditText(this).apply {
            hint = "Nama supplier / sales"
            setSingleLine(true)
        }
        val date = EditText(this).apply {
            hint = "Pilih tanggal pembelian"
            setSingleLine(true)
            // Tanggal otomatis hari ini (real-time); ketuk untuk memilih tanggal lain lewat kalender.
            setText(SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).format(Date()))
            isFocusable = false
            isFocusableInTouchMode = false
            isCursorVisible = false
            isLongClickable = false
            setCompoundDrawablesWithIntrinsicBounds(0, 0, android.R.drawable.ic_menu_my_calendar, 0)
            val openPicker = View.OnClickListener {
                val fmt = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply { isLenient = false }
                val cal = Calendar.getInstance()
                runCatching { fmt.parse(text.toString().trim()) }.getOrNull()?.let { cal.time = it }
                DatePickerDialog(this@MainActivity, { _, y, m, day ->
                    val picked = Calendar.getInstance().apply { set(y, m, day) }
                    setText(fmt.format(picked.time))
                    error = null
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }
            setOnClickListener(openPicker)
        }
        outer.addView(TextView(this).apply { text = "Supplier / sales"; textSize = 12f; setPadding(0, d(4), 0, 0) })
        outer.addView(supplier, LinearLayout.LayoutParams(-1, d(48)))
        outer.addView(TextView(this).apply { text = "Tanggal pembelian"; textSize = 12f; setPadding(0, d(8), 0, 0) })
        outer.addView(date, LinearLayout.LayoutParams(-1, d(48)))
        outer.addView(TextView(this).apply {
            text = when {
                ocrText.isBlank() -> "OCR tidak menghasilkan teks. Kamu bisa mencoba foto ulang atau memilih input manual."
                parsed.isEmpty() -> "Tulisan berhasil dibaca, tetapi format item belum dikenali otomatis. Teks hasil OCR ditampilkan di bawah agar bisa diperiksa."
                else -> "${parsed.size} item terdeteksi otomatis. Periksa nama, jumlah, dan total harga sebelum menyimpan."
            }
            textSize = 12f; setPadding(0, d(8), 0, d(8))
        })
        if (ocrText.isNotBlank() && parsed.isEmpty()) {
            outer.addView(TextView(this).apply {
                text = "Teks terbaca:\n$ocrText"
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(d(10), d(8), d(10), d(8))
                setBackgroundResource(R.drawable.bg_field)
            })
        }
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        outer.addView(rows)
        val drafts = mutableListOf<PurchaseDraftLine>()
        // Draf isian disimpan otomatis supaya tidak hilang bila dialog tertutup sebelum "Simpan Stok".
        val draftPrefs = getSharedPreferences("purchase_draft", MODE_PRIVATE)
        var restoring = true
        var stockSaved = false
        fun persistDraft() {
            if (restoring || stockSaved) return
            val arr = org.json.JSONArray()
            drafts.forEach { r ->
                arr.put(org.json.JSONObject()
                    .put("name", r.name.text?.toString().orEmpty())
                    .put("qty", r.quantity.text?.toString().orEmpty())
                    .put("unit", r.unit.selectedItem?.toString().orEmpty())
                    .put("total", r.total.text?.toString().orEmpty())
                    .put("sell", r.sellingPrice.text?.toString().orEmpty()))
            }
            val hasContent = supplier.text?.isNotBlank() == true || (0 until arr.length()).any {
                val o = arr.getJSONObject(it)
                o.getString("name").isNotBlank() || o.getString("total").isNotBlank() || o.getString("sell").isNotBlank() ||
                    (o.getString("qty").isNotBlank() && o.getString("qty") != "1")
            }
            if (!hasContent) { draftPrefs.edit().clear().apply(); return }
            draftPrefs.edit().putString("data", org.json.JSONObject()
                .put("supplier", supplier.text?.toString().orEmpty())
                .put("date", date.text?.toString().orEmpty())
                .put("lines", arr).toString()).apply()
        }
        val draftWatcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { persistDraft() }
        }
        supplier.addTextChangedListener(draftWatcher)
        date.addTextChangedListener(draftWatcher)

        // Daftar produk dibaca sekali: dipakai untuk petunjuk kolom harga jual di tiap baris.
        val hintProducts by lazy { productStore.all() }

        fun addLine(nameValue: String = "", qtyValue: String = "1", totalValue: String = "", sellValue: String = "", unitValue: String = "") {
            val card = com.google.android.material.card.MaterialCardView(this).apply {
                radius = d(12).toFloat(); cardElevation = 0f
                setCardBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.card))
                setStrokeWidth(d(1)); setStrokeColor(ContextCompat.getColor(this@MainActivity, R.color.divider))
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = d(8) }
            }
            val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(d(10), d(8), d(10), d(8)) }
            val textColor = ContextCompat.getColor(this, R.color.text_primary)
            val name = android.widget.AutoCompleteTextView(this).apply {
                hint = "Ketik nama produk (muncul saran)"; setSingleLine(true); setText(nameValue); textSize = 14f
                threshold = 1
                setAdapter(ProductNameSuggestAdapter(productStore.all().map { it.name }))
                dropDownVerticalOffset = d(2)
            }
            val qty = EditText(this).apply { hint = "Jumlah"; setSingleLine(true); inputType = InputType.TYPE_CLASS_NUMBER; setText(qtyValue); textSize = 14f }
            val options = purchaseUnitOptions()
            // Satuan terpilih selalu terlihat jelas di kotak, dengan panah di sisi kanan.
            val unitAdapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, options) {
                private fun styled(v: View, pad: Int): View {
                    (v as TextView).apply {
                        setTextColor(textColor); textSize = 15f
                        setPadding(d(pad), d(10), d(pad), d(10))
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }
                    return v
                }
                override fun getView(position: Int, convertView: View?, parent: ViewGroup) = styled(super.getView(position, convertView, parent), 10)
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup) = styled(super.getDropDownView(position, convertView, parent), 14)
            }
            unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            val unit = Spinner(this).apply {
                adapter = unitAdapter
                setSelection(0)
                setBackgroundResource(R.drawable.bg_field)
            }
            val total = EditText(this).apply { hint = "Total beli (Rp)"; setSingleLine(true); inputType = InputType.TYPE_CLASS_NUMBER; setText(totalValue); textSize = 14f }
            val sell = EditText(this).apply { hint = "Harga jual (baru)"; setSingleLine(true); inputType = InputType.TYPE_CLASS_NUMBER; setText(sellValue); textSize = 14f }
            formatRupiahInput(total); formatRupiahInput(sell)
            col.addView(name, LinearLayout.LayoutParams(-1, d(48)))
            // Baris 2: jumlah + satuan. Baris 3: total beli + harga jual. Dua kolom saja supaya teks tidak terpotong.
            val qtyRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
            qtyRow.addView(qty, LinearLayout.LayoutParams(0, d(48), 1f).apply { marginEnd = d(8) })
            qtyRow.addView(unit, LinearLayout.LayoutParams(0, d(44), 1.2f))
            col.addView(qtyRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(4) })
            val priceRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            priceRow.addView(total, LinearLayout.LayoutParams(0, d(48), 1f).apply { marginEnd = d(8) })
            priceRow.addView(sell, LinearLayout.LayoutParams(0, d(48), 1f))
            col.addView(priceRow, LinearLayout.LayoutParams(-1, -2).apply { topMargin = d(2) })
            card.addView(col)
            rows.addView(card)
            val unitIndex = options.indexOf(unitValue)
            if (unitIndex >= 0) unit.setSelection(unitIndex)
            drafts += PurchaseDraftLine(name, qty, unit, total, sell)
            // Harga jual hanya berlaku untuk produk baru (atau satuan baru produk lama). Untuk produk
            // yang sudah terdaftar kolom ini dinonaktifkan supaya angka yang diketik tidak hilang diam-diam.
            fun refreshSellHint() {
                val n = name.text?.toString()?.trim().orEmpty()
                val known = if (n.isBlank()) null else hintProducts.firstOrNull { normalizePurchaseName(it.name) == normalizePurchaseName(n) }
                val u = unit.selectedItem?.toString() ?: purchaseUnitOptions().first()
                // Kolom harga jual hanya muncul bila memang dipakai; kolom total beli melebar bila disembunyikan.
                fun showSell(show: Boolean) {
                    sell.isVisible = show
                    (total.layoutParams as LinearLayout.LayoutParams).marginEnd = if (show) d(8) else 0
                    total.requestLayout()
                }
                when {
                    known == null -> { showSell(true); sell.hint = "Harga jual (baru)" }
                    purchaseNeedsConversion(known, u) -> { showSell(true); sell.hint = "Harga jual per $u" }
                    else -> {
                        showSell(false)
                        if (!sell.text.isNullOrEmpty()) sell.setText("")
                    }
                }
            }
            listOf<EditText>(name, qty, total, sell).forEach { it.addTextChangedListener(draftWatcher) }
            name.doAfterTextChanged { refreshSellHint() }
            unit.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) { refreshSellHint(); persistDraft() }
                override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
            }
            refreshSellHint()
        }
        // Scan baru memakai hasil scan; input manual memulihkan isian yang belum sempat disimpan.
        val savedDraft = if (ocrText.isBlank()) runCatching {
            draftPrefs.getString("data", null)?.let { org.json.JSONObject(it) }
        }.getOrNull() else null
        var recovered = false
        if (savedDraft != null) {
            supplier.setText(savedDraft.optString("supplier"))
            savedDraft.optString("date").takeIf { it.isNotBlank() }?.let { date.setText(it) }
            val saved = savedDraft.optJSONArray("lines")
            if (saved != null) for (i in 0 until saved.length()) {
                val o = saved.getJSONObject(i)
                addLine(o.optString("name"), o.optString("qty", "1"), o.optString("total"), o.optString("sell"), o.optString("unit"))
                recovered = true
            }
        } else {
            parsed.forEach { addLine(it.first, it.second.toString(), it.third.toString()) }
        }
        if (drafts.isEmpty()) addLine()
        restoring = false
        if (savedDraft == null) draftPrefs.edit().clear().apply()
        if (recovered) toast("Isian yang belum disimpan dipulihkan")
        val addButton = Button(this).apply { text = "+ Tambah item"; isAllCaps = false }
        ButtonIcons.setIcon(addButton, R.drawable.btn3d_plus, 22)
        outer.addView(addButton)
        addButton.setOnClickListener { addLine(); persistDraft() }
        val clearButton = Button(this).apply { text = "Kosongkan semua isian"; isAllCaps = false }
        outer.addView(clearButton)
        clearButton.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Kosongkan isian?")
                .setMessage("Semua isian pembelian yang belum disimpan akan dihapus.")
                .setPositiveButton("Kosongkan") { _, _ ->
                    restoring = true
                    supplier.setText("")
                    rows.removeAllViews(); drafts.clear()
                    addLine()
                    restoring = false
                    draftPrefs.edit().clear().apply()
                }
                .setNegativeButton("Batal", null).show()
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(outer) }
        // Tombol aksi ditempatkan di footer tetap di luar area scroll agar selalu terlihat.
        val dialogContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(6), d(4), d(6), d(8))
        }
        dialogContent.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val actionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, d(8), 0, 0)
        }
        val cancelButton = Button(this).apply {
            text = "Batal"
            isAllCaps = false
        }
        val saveButton = Button(this).apply {
            text = "Simpan Stok"
            isAllCaps = false
        }
        ButtonIcons.setIcon(cancelButton, R.drawable.btn3d_close, 20, 6)
        ButtonIcons.setIcon(saveButton, R.drawable.btn3d_save, 20, 6)
        actionBar.addView(cancelButton, LinearLayout.LayoutParams(0, d(48), 1f).apply { marginEnd = d(8) })
        actionBar.addView(saveButton, LinearLayout.LayoutParams(0, d(48), 1.7f))
        dialogContent.addView(actionBar, LinearLayout.LayoutParams(-1, -2))
        val dialogHeight = (resources.displayMetrics.heightPixels * 0.78f).toInt().coerceAtMost(d(640))
        dialogContent.layoutParams = LinearLayout.LayoutParams(-1, dialogHeight)
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Periksa struk pembelian")
            .setView(dialogContent)
            .setCancelable(false)   // tidak tertutup karena sentuhan di luar atau tombol Kembali
            .create()
        dialog.setCanceledOnTouchOutside(false)
        dialog.setOnDismissListener { persistDraft() }
        cancelButton.setOnClickListener { dialog.dismiss() }
        val purchaseConversions = mutableMapOf<String, Int>()
        saveButton.setOnClickListener {
                val supplierName = supplier.text?.toString()?.trim().orEmpty()
                if (supplierName.isBlank()) { supplier.error = "Masukkan nama supplier"; return@setOnClickListener }
                val dateText = date.text?.toString()?.trim().orEmpty()
                // Tanggal mengikuti tanggal pembelian yang dipilih, sedangkan jam mengikuti
                // jam lokal saat tombol Simpan Stok ditekan (bukan otomatis 00:00).
                val purchaseTime = runCatching {
                    val parsedDate = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).apply {
                        isLenient = false
                    }.parse(dateText) ?: return@runCatching null
                    val purchaseCalendar = Calendar.getInstance().apply { time = parsedDate }
                    val currentCalendar = Calendar.getInstance()
                    purchaseCalendar.set(Calendar.HOUR_OF_DAY, currentCalendar.get(Calendar.HOUR_OF_DAY))
                    purchaseCalendar.set(Calendar.MINUTE, currentCalendar.get(Calendar.MINUTE))
                    purchaseCalendar.set(Calendar.SECOND, currentCalendar.get(Calendar.SECOND))
                    purchaseCalendar.set(Calendar.MILLISECOND, 0)
                    purchaseCalendar.timeInMillis
                }.getOrNull()
                if (purchaseTime == null) { date.error = "Gunakan format dd/MM/yyyy"; return@setOnClickListener }
                // Produk sudah ada tetapi belum punya satuan yang dipilih: tanyakan isinya lalu gabungkan ke produk yang sama.
                val pendingRow = drafts.firstOrNull { row ->
                    val rn = row.name.text?.toString()?.trim().orEmpty()
                    val ru = row.unit.selectedItem?.toString() ?: purchaseUnitOptions().first()
                    val rq = row.quantity.text?.toString()?.filter(Char::isDigit)?.toIntOrNull() ?: 0
                    val kp = productStore.all().firstOrNull { normalizePurchaseName(it.name) == normalizePurchaseName(rn) }
                    rn.isNotBlank() && rq > 0 && kp != null && purchaseNeedsConversion(kp, ru) &&
                        (normalizePurchaseName(rn) + "|" + ru) !in purchaseConversions
                }
                if (pendingRow != null) {
                    val rn = pendingRow.name.text?.toString()?.trim().orEmpty()
                    val ru = pendingRow.unit.selectedItem?.toString() ?: purchaseUnitOptions().first()
                    val kp = productStore.all().first { normalizePurchaseName(it.name) == normalizePurchaseName(rn) }
                    val sellRow = pendingRow.sellingPrice.text?.toString()?.filter(Char::isDigit)?.toLongOrNull() ?: 0L
                    if (sellRow <= 0L) {
                        showError("Isi harga jual per $ru untuk \"$rn\" pada kolom terakhir, supaya $ru bisa digabung ke produk yang sama.")
                        return@setOnClickListener
                    }
                    val (big, small) = purchaseConversionUnits(kp, ru)
                    val input = EditText(this).apply {
                        hint = "Isi 1 $big = berapa $small"; inputType = InputType.TYPE_CLASS_NUMBER; setSingleLine(true)
                    }
                    val box = LinearLayout(this).apply { setPadding(d(20), d(8), d(20), 0); addView(input, LinearLayout.LayoutParams(-1, -2)) }
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Isi $big belum diatur")
                        .setMessage("\"$rn\" sudah ada dengan satuan lain. 1 $big berisi berapa $small? Stok lama akan dikonversi dan digabung ke produk yang sama.")
                        .setView(box)
                        .setPositiveButton("Lanjut") { _, _ ->
                            val v = input.text?.toString()?.filter(Char::isDigit)?.toIntOrNull() ?: 0
                            if (v < 2) { showError("Isi minimal 2."); return@setPositiveButton }
                            purchaseConversions[normalizePurchaseName(rn) + "|" + ru] = v
                            saveButton.performClick()
                        }
                        .setNegativeButton("Batal", null).show()
                    return@setOnClickListener
                }
                data class ValidLine(val name: String, val qty: Int, val total: Long, val selling: Long, val unit: String, val inputQty: Int, val baseWord: String)
                val lines = drafts.mapNotNull { row ->
                    val n = row.name.text?.toString()?.trim().orEmpty()
                    val q0 = row.quantity.text?.toString()?.filter(Char::isDigit)?.toIntOrNull() ?: 0
                    val unitName = row.unit.selectedItem?.toString() ?: purchaseUnitOptions().first()
                    val knownRaw = productStore.all().firstOrNull { normalizePurchaseName(it.name) == normalizePurchaseName(n) }
                    val convN = purchaseConversions[normalizePurchaseName(n) + "|" + unitName]
                    val spRow = row.sellingPrice.text?.toString()?.filter(Char::isDigit)?.toLongOrNull() ?: 0L
                    val known = if (knownRaw != null && convN != null && purchaseNeedsConversion(knownRaw, unitName))
                        convertProductForPurchase(knownRaw, unitName, convN, spRow) else knownRaw
                    val effName = n
                    // Produk baru (belum terdaftar) dengan satuan Pack/Dus tetap diterima: stoknya dihitung
                    // dalam satuan itu (1 Dus = 1 stok), isi per Dus bisa diatur nanti di data produk.
                    val newPackDus = known == null && (unitName == "Pack" || unitName == "Dus")
                    val mult = if (newPackDus) 1 else purchaseUnitMultiplier(known, unitName)
                    // Pack/Dus produk lama yang isinya belum diketahui ditandai qty = -1 agar bisa diberi pesan jelas.
                    val q = if (mult == null) -1 else q0 * mult
                    val t = row.total.text?.toString()?.filter(Char::isDigit)?.toLongOrNull() ?: 0L
                    val sp = row.sellingPrice.text?.toString()?.filter(Char::isDigit)?.toLongOrNull() ?: 0L
                    if (n.isBlank() && q0 == 0 && t == 0L) null else ValidLine(effName, if (q0 == 0) 0 else q, t, sp, unitName, q0,
                        when {
                            known == null -> if (newPackDus) unitName.lowercase() else StoreType.baseWord
                            !known.sellsBase && known.hasPack -> "pack"
                            !known.sellsBase && known.hasDus -> "dus"
                            else -> known.baseUnitWord
                        })
                }
                lines.firstOrNull { it.qty < 0 }?.let {
                    showError("Isi ${it.unit} untuk \"${it.name}\" belum diatur. Atur isi Pack/Dus di data produk dulu, atau pilih satuan ${purchaseUnitOptions().first()}.")
                    return@setOnClickListener
                }
                if (lines.isEmpty() || lines.any { it.name.isBlank() || it.qty <= 0 || it.total <= 0L }) {
                    showError("Lengkapi nama produk, jumlah, dan total harga setiap item."); return@setOnClickListener
                }
                val currentProducts = productStore.all()
                val newNames = lines.filter { line -> currentProducts.none { normalizePurchaseName(it.name) == normalizePurchaseName(line.name) } }
                if (newNames.any { it.selling <= 0L }) {
                    showError("Untuk produk baru, isi juga harga jual per satuan yang dipilih (Pcs/Pack/Dus) pada kolom terakhir. Produk yang sudah terdaftar tidak perlu diisi.")
                    return@setOnClickListener
                }
                val totalPurchase = lines.sumOf { it.total }
                val fingerprintText = buildString {
                    append(supplierName.lowercase()).append('|').append(dateText)
                    lines.sortedBy { normalizePurchaseName(it.name) }.forEach { append('|').append(normalizePurchaseName(it.name)).append(':').append(it.qty).append(':').append(it.total) }
                }
                val fingerprint = MessageDigest.getInstance("SHA-256").digest(fingerprintText.toByteArray()).joinToString("") { "%02x".format(it) }
                if (purchaseImportStore.contains(fingerprint)) {
                    showError("Struk dengan supplier, tanggal, dan rincian yang sama sudah pernah disimpan. Data tidak ditambahkan lagi.")
                    return@setOnClickListener
                }
                val costRaisedNames = mutableListOf<String>()
                val costRaisedProducts = mutableListOf<Product>()
                runCatching {
                    lines.forEach { line ->
                        val existingRaw = productStore.all().firstOrNull { normalizePurchaseName(it.name) == normalizePurchaseName(line.name) }
                        val convN = purchaseConversions[normalizePurchaseName(line.name) + "|" + line.unit]
                        val existing = if (existingRaw != null && convN != null && purchaseNeedsConversion(existingRaw, line.unit))
                            convertProductForPurchase(existingRaw, line.unit, convN, line.selling) else existingRaw
                        val unitCost = (line.total / line.qty).coerceAtLeast(0L)
                        if (existing != null) {
                            val before = existing.stock.coerceAtLeast(0)
                            val newStock = if (existing.trackStock) existing.stock + line.qty else line.qty
                            // Modal Pack dan Dus ikut diperbarui dari harga beli terbaru (dihitung dari total agar tidak terbulat).
                            val packStockQty = if (!existing.sellsBase) 1L else existing.packQty.toLong()
                            val dusStockQty = when {
                                !existing.sellsBase && existing.hasPack -> existing.dusPackQty.coerceAtLeast(1).toLong()
                                !existing.sellsBase -> 1L
                                else -> existing.dusQty.toLong()
                            }
                            val newPackCost = if (existing.hasPack) line.total * packStockQty / line.qty else existing.packCost
                            val newDusCost = if (existing.hasDus) line.total * dusStockQty / line.qty else existing.dusCost
                            // Harga beli selalu mengikuti pembelian terbaru. Bila naik, produk diberi penanda supaya
                            // harga jualnya dicek (harga jual tidak pernah diubah otomatis).
                            val raised = (existing.cost > 0L && unitCost > existing.cost) ||
                                (existing.hasPack && existing.packCost > 0L && newPackCost > existing.packCost) ||
                                (existing.hasDus && existing.dusCost > 0L && newDusCost > existing.dusCost)
                            val keepBaseline = existing.costAlert   // penanda lama belum dicek: modal pembanding tetap yang paling awal
                            if (raised) costRaisedNames += existing.name
                            val saved = productStore.save(existing.copy(
                                cost = unitCost, packCost = newPackCost, dusCost = newDusCost, trackStock = true, stock = newStock,
                                costAlert = existing.costAlert || raised,
                                prevCost = if (keepBaseline) existing.prevCost else if (raised) existing.cost else 0L,
                                prevPackCost = if (keepBaseline) existing.prevPackCost else if (raised) existing.packCost else 0L,
                                prevDusCost = if (keepBaseline) existing.prevDusCost else if (raised) existing.dusCost else 0L
                            ))
                            if (raised) costRaisedProducts += saved
                            stockMovementStore.add(saved.id, saved.name, "Pembelian stok", line.qty, before, newStock,
                                "Supplier: $supplierName • Tanggal: $dateText")
                        } else {
                            val base = Product(0L, line.name, line.selling, "", unitCost, true, line.qty)
                            // Dibeli per Dus/Pack: produk baru dijual per satuan itu (isi bisa diubah nanti di data produk).
                            val newProduct = when {
                                StoreType.isGrosir && line.unit == "Dus" ->
                                    base.copy(sellBase = false, dusQty = 1, dusPrice = line.selling, dusCost = unitCost)
                                StoreType.isGrosir && line.unit == "Pack" ->
                                    base.copy(sellBase = false, packQty = 1, packPrice = line.selling, packCost = unitCost)
                                else -> base
                            }
                            val saved = productStore.save(newProduct)
                            val unitNote = if (line.unit == "Dus" || line.unit == "Pack") " • Satuan ${line.unit}" else ""
                            stockMovementStore.add(saved.id, saved.name, "Pembelian stok", line.qty, 0, line.qty,
                                "Produk baru$unitNote • Supplier: $supplierName • Tanggal: $dateText")
                        }
                    }
                    val expenseItems = lines.joinToString(" ; ") { line ->
                        "${line.name} (${if ((line.unit == "Pack" || line.unit == "Dus") && line.qty != line.inputQty) "${line.inputQty} ${line.unit.lowercase()} = ${line.qty} ${line.baseWord}" else "${line.qty} ${line.baseWord}"}, Rp ${ReceiptFormatter.rupiah(line.total)})"
                    }
                    expenseStore.add(
                        "Pembelian stok",
                        "Supplier: $supplierName • Tanggal: $dateText • ${lines.size} item • RINCIAN: $expenseItems",
                        totalPurchase,
                        purchaseTime
                    )
                    purchaseImportStore.mark(fingerprint)
                    stockSaved = true
                    draftPrefs.edit().clear().apply()
                    products = productStore.all()
                    renderProducts()
                    refreshHome()
                    LocalBackup.autoBackup(this)
                }.onSuccess {
                    // Laporkan pembelian stok ke Telegram setelah stok dan pengeluaran benar-benar tersimpan.
                    val purchaseNotice = TelegramFormat.purchaseStock(
                        prefs.storeName,
                        supplierName,
                        dateText,
                        lines.map { TelegramFormat.PurchaseItem(it.name, it.inputQty, it.unit, it.qty, it.baseWord, it.total) },
                        totalPurchase,
                        nowText(),
                        costRaisedProducts.map { p ->
                            TelegramFormat.CostRaise(p.name, p.raisedCostUnits().map { u ->
                                TelegramFormat.UnitRaise(u.label, p.prevCostOf(u), u.cost, p.priceForUnit(u.unitQty, u.price))
                            })
                        }.filter { it.units.isNotEmpty() }
                    )
                    TelegramReporter.report(purchaseNotice)
                    dialog.dismiss()
                    val raisedNote = if (costRaisedNames.isEmpty()) "" else {
                        val shown = costRaisedNames.take(3).joinToString(", ")
                        val more = if (costRaisedNames.size > 3) " dan ${costRaisedNames.size - 3} lainnya" else ""
                        "\n\n⚠ ${costRaisedNames.size} produk harga belinya naik: $shown$more.\nHarga jual tidak berubah otomatis, silakan cek."
                    }
                    MaterialAlertDialogBuilder(this)
                        .setTitle("Pembelian tersimpan")
                        .setMessage("Stok ${lines.size} produk berhasil diperbarui. Pengeluaran Rp ${ReceiptFormatter.rupiah(totalPurchase)} sudah dicatat.$raisedNote")
                        .setPositiveButton("OK", null)
                        .apply { if (costRaisedNames.isNotEmpty()) setNeutralButton("Cek harga jual") { _, _ -> openPage(Page.LOWSTOCK) } }
                        .show()
                }.onFailure { showError("Gagal menyimpan pembelian: ${it.message}") }
        }
        dialog.show()
        // Perlebar dialog agar isian tidak sempit.
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * 0.97f).toInt(), android.view.WindowManager.LayoutParams.WRAP_CONTENT)
    }

    /** True bila produk belum bisa menampung satuan pembelian ini (isi antar satuan belum diketahui). */
    private fun purchaseNeedsConversion(p: Product, unit: String): Boolean =
        if (unit == "Pack" || unit == "Dus") purchaseUnitMultiplier(p, unit) == null else !p.sellsBase

    /** Pasangan (satuan besar, satuan kecil) untuk pertanyaan "1 X berisi berapa Y?". */
    private fun purchaseConversionUnits(p: Product, unit: String): Pair<String, String> = when {
        !p.sellsBase && p.hasDus && !p.hasPack -> "Dus" to (if (unit == "Pack") "Pack" else p.baseUnitLabel)
        !p.sellsBase && p.hasPack && !p.hasDus -> "Pack" to (if (unit == "Dus") "Pack" else p.baseUnitLabel)
        !p.sellsBase && p.hasPack -> "Pack" to p.baseUnitLabel
        else -> (if (unit == "Dus") "Dus" else "Pack") to p.baseUnitLabel
    }

    /**
     * Menggabungkan satuan baru ke produk yang sama: [n] = isi satuan besar dalam satuan kecil.
     * Stok yang sudah ada ikut dikonversi ke satuan terkecil yang baru.
     */
    private fun convertProductForPurchase(p: Product, unit: String, n: Int, sell: Long): Product = when {
        !p.sellsBase && p.hasDus && !p.hasPack ->
            if (unit == "Pack") p.copy(packQty = 1, packPrice = sell, packCost = 0L, dusPackQty = n, dusQty = n, stock = p.stock * n)
            else p.copy(sellBase = true, dusQty = n, price = sell, cost = 0L, stock = p.stock * n)
        !p.sellsBase && p.hasPack && !p.hasDus ->
            if (unit == "Dus") p.copy(dusQty = n, dusPackQty = n, dusPrice = sell, dusCost = 0L)
            else p.copy(sellBase = true, packQty = n, price = sell, cost = 0L, stock = p.stock * n)
        !p.sellsBase && p.hasPack ->
            p.copy(sellBase = true, packQty = n, dusQty = n * p.dusPackQty.coerceAtLeast(1), price = sell, cost = 0L, stock = p.stock * n)
        unit == "Pack" -> p.copy(packQty = n, packPrice = sell, packCost = 0L)
        unit == "Dus" -> p.copy(dusQty = n, dusPrice = sell, dusCost = 0L)
        else -> p
    }

    private fun normalizePurchaseName(value: String): String = value.lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]"), "")

    private var stockCheckUnlocked = false

    // Isian cek stok hari ini disimpan sementara agar tidak hilang saat berpindah halaman.
    private fun stockCheckPrefs() =
        getSharedPreferences(if (StoreType.isGrosir) "stock_check" else "eceran_stock_check", MODE_PRIVATE)

    /**
     * Kolom hitung stok per produk, dari satuan terbesar ke terkecil: (nama satuan, isi dalam satuan stok).
     * Hanya toko grosir yang punya rincian Dus/Pack/Pcs; toko eceran hanya satu satuan, jadi daftarnya kosong.
     */
    private fun stockColumns(p: Product): List<Pair<String, Int>> {
        if (!StoreType.isGrosir) return emptyList()
        val out = mutableListOf<Pair<String, Int>>()
        if (p.sellsBase) {
            if (p.hasDus && p.dusQty > 0) out += SellUnit.DUS to p.dusQty
            if (p.hasPack && p.packQty > 0) out += SellUnit.PACK to p.packQty
            out += p.baseUnitLabel to 1
        } else if (p.hasPack) {
            if (p.hasDus && p.dusPackQty > 0) out += SellUnit.DUS to p.dusPackQty
            out += SellUnit.PACK to 1
        } else if (p.hasDus) {
            out += SellUnit.DUS to 1
        }
        return out.sortedByDescending { it.second }
    }

    /** Pecah jumlah stok menjadi jumlah per kolom (Dus, Pack, Pcs) sesuai [cols]. */
    private fun splitStock(qty: Int, cols: List<Pair<String, Int>>): List<Int> {
        var rest = qty.coerceAtLeast(0)
        return cols.map { (_, mult) ->
            val m = mult.coerceAtLeast(1)
            val n = rest / m
            rest %= m
            n
        }
    }

    /** Contoh: "3 Dus 2 Pack 5 Pcs" (satuan yang kosong dilewati). */
    private fun formatStockBreakdown(qty: Int, cols: List<Pair<String, Int>>): String {
        val parts = splitStock(qty, cols)
        val text = cols.indices.filter { parts[it] > 0 }.joinToString(" ") { "${parts[it]} ${cols[it].first}" }
        return text.ifEmpty { "0 ${cols.last().first}" }
    }
    private fun stockCheckToday(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    private fun loadStockCheckDraft(entered: MutableMap<Long, String>) {
        val sp = stockCheckPrefs()
        if (sp.getString("date", "") != stockCheckToday()) return
        sp.getString("data", "").orEmpty().lines().forEach { line ->
            val parts = line.split('\t')
            val id = parts.getOrNull(0)?.toLongOrNull() ?: return@forEach
            val value = parts.getOrElse(1) { "" }
            if (value.isNotEmpty()) entered[id] = value
        }
    }

    private fun saveStockCheckDraft(entered: Map<Long, String>) {
        val data = entered.filterValues { it.isNotBlank() }
            .map { (id, v) -> "$id\t${v.filter { it.isDigit() }}" }
            .joinToString("\n")
        stockCheckPrefs().edit().putString("date", stockCheckToday()).putString("data", data).apply()
    }

    private fun clearStockCheckDraft() {
        stockCheckPrefs().edit().clear().apply()
        // Dipanggil setelah stok disamakan / barang hilang disimpan: stok aplikasi sudah sesuai toko.
        StoreSchedule.record(this, StoreSchedule.phaseNow(this), "stockcheck", "ok")
    }

    /** Halaman Cek stok dibuka: minta PIN pemilik toko dulu, baru isi halaman ditampilkan. */
    private fun openStockCheckPage() {
        if (stockCheckUnlocked) { renderStockCheckPage(); return }   // kembali dari daftar barang hilang
        renderStockCheckLocked()
        requireOwnerPin("Masukkan PIN pemilik toko untuk membuka Cek stok.", "stockcheck") {
            stockCheckUnlocked = true
            renderStockCheckPage()
        }
    }

    private fun renderStockCheckLocked() {
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        box.addView(TextView(this).apply {
            text = "🔒  Cek stok dilindungi PIN pemilik toko."
            textSize = 15f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(0, dp(24), 0, dp(12))
        })
        box.addView(com.google.android.material.button.MaterialButton(this).apply {
            text = "Buka dengan PIN"
            isAllCaps = false
            ButtonIcons.setIcon(this, R.drawable.btn3d_lock, 22, 8)
            setOnClickListener {
                requireOwnerPin("Masukkan PIN pemilik toko untuk membuka Cek stok.", "stockcheck") {
                    stockCheckUnlocked = true
                    renderStockCheckPage()
                }
            }
        })
    }

    /**
     * Cek stok toko: pemilik mengisi jumlah barang yang benar-benar ada di toko.
     * Sama dengan stok aplikasi = centang (✓), beda = tanda silang (✗).
     * Barang yang kurang bisa disimpan sebagai HILANG (merah); saat ketemu ditandai KETEMU
     * dan stok aplikasi bertambah lagi.
     */
    private fun renderStockCheckPage() {
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        val tracked = productStore.all().filter { it.trackStock }
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val badColor = ContextCompat.getColor(this, R.color.status_error)
        val hintColor = ContextCompat.getColor(this, R.color.text_hint)
        val primary = ContextCompat.getColor(this, R.color.text_primary)
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        fun rp(value: Long) = "Rp. ${ReceiptFormatter.rupiah(value)}"

        // ---- Pintasan ke halaman Barang hilang (halaman terpisah)
        val lostAll = lostItemStore.all()
        if (lostAll.isNotEmpty()) {
            val lostOpen = lostAll.filter { !it.isFound }
            val hasOpen = lostOpen.isNotEmpty()
            val banner = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = GradientDrawable().apply {
                    setColor(ContextCompat.getColor(this@MainActivity, if (hasOpen) R.color.status_error_bg else R.color.status_ok_bg))
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(1), if (hasOpen) badColor else okColor)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { openPage(Page.LOSTITEMS) }
            }
            banner.addView(TextView(this).apply {
                text = if (hasOpen) "⚠ BARANG HILANG: ${lostOpen.size} catatan • total ${rp(lostOpen.sumOf { it.value })}"
                    else "✓ Tidak ada barang hilang yang belum ketemu"
                textSize = 15f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(if (hasOpen) badColor else okColor)
            })
            banner.addView(TextView(this).apply {
                text = "Ketuk untuk melihat daftar barang hilang  ›"
                textSize = 12f; setTextColor(dark)
            })
            box.addView(banner, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(8) })
        }

        if (tracked.isEmpty()) {
            box.addView(TextView(this).apply {
                text = "Belum ada produk yang stoknya dihitung. Buka menu Produk, ubah produk, lalu centang \"Hitung stok produk ini\"."
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(0, dp(24), 0, 0)
            })
            return
        }

        // ---- Hitung stok toko
        val entered = mutableMapOf<Long, String>()
        loadStockCheckDraft(entered)

        fun physical(p: Product): Int? = entered[p.id]?.trim()?.toIntOrNull()?.takeIf { it >= 0 }

        val summary = TextView(this).apply {
            textSize = 14f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(primary)
            setPadding(0, dp(8), 0, dp(6))
        }
        fun refreshSummary() {
            var same = 0; var diff = 0
            tracked.forEach { p ->
                val v = physical(p)
                if (v != null) { if (v == p.stock) same++ else diff++ }
            }
            val left = tracked.size - same - diff
            val lost = tracked.filter { (physical(it) ?: it.stock) < it.stock }
            val lostValue = lost.sumOf { p -> (p.stock - (physical(p) ?: p.stock)).toLong() * p.pricePerBase }
            summary.text = "✓ $same cocok     ✗ $diff beda     • $left belum dicek" +
                if (lost.isNotEmpty()) "\nHILANG: ${lost.size} produk, total ${rp(lostValue)}" else ""
            // Catat hasil cek stok hari ini untuk daftar cek buka/tutup toko.
            val checkPhase = StoreSchedule.phaseNow(this)
            if (left == 0 && tracked.isNotEmpty()) {
                StoreSchedule.record(this, checkPhase, "stockcheck", if (diff == 0) "ok" else "diff:$diff")
            } else if (same + diff > 0) {
                StoreSchedule.record(this, checkPhase, "stockcheck", "partial")
            }
        }
        val search = EditText(this).apply {
            hint = "Cari produk…"; setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT
        }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        var breakdownOn = prefs.stockCheckBreakdown
        fun showBreakdown(p: Product) = breakdownOn && stockColumns(p).size >= 2
        fun fmtQty(p: Product, qty: Int): String =
            if (showBreakdown(p)) formatStockBreakdown(qty, stockColumns(p)) else qty.toString()

        fun styleStatus(status: TextView, sub: TextView, p: Product) {
            val v = physical(p)
            if (v == null) {
                status.text = ""; sub.text = "Stok aplikasi: ${fmtQty(p, p.stock)}"; sub.setTextColor(hintColor)
                return
            }
            when {
                v == p.stock -> { status.text = "✓"; status.setTextColor(okColor); sub.text = "Stok aplikasi: ${fmtQty(p, p.stock)} • sesuai"; sub.setTextColor(okColor) }
                v < p.stock -> {
                    val missing = p.stock - v
                    status.text = "✗"; status.setTextColor(badColor)
                    sub.text = "Stok aplikasi: ${fmtQty(p, p.stock)} • HILANG ${fmtQty(p, missing)} = ${rp(missing.toLong() * p.pricePerBase)}"
                    sub.setTextColor(badColor)
                }
                else -> {
                    status.text = "✗"; status.setTextColor(badColor)
                    sub.text = "Stok aplikasi: ${fmtQty(p, p.stock)} • lebih ${fmtQty(p, v - p.stock)} dari stok aplikasi"
                    sub.setTextColor(badColor)
                }
            }
        }

        fun rebuild() {
            list.removeAllViews()
            val shown = ProductSearch.filter(tracked, search.text?.toString().orEmpty())
            if (shown.isEmpty()) {
                list.addView(TextView(this).apply { text = "Produk tidak ditemukan."; setTextColor(hintColor); setPadding(0, dp(12), 0, dp(12)) })
                return
            }
            shown.forEach { p ->
                val cols = stockColumns(p)
                val split = showBreakdown(p)
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(0, dp(8), 0, dp(8))
                }
                val top = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                }
                val col = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }
                col.addView(TextView(this).apply { text = p.name; textSize = 15f; setTypeface(typeface, Typeface.BOLD); setTextColor(primary) })
                val sub = TextView(this).apply { textSize = 12f }
                col.addView(sub)
                val status = TextView(this).apply {
                    textSize = 26f; setTypeface(typeface, Typeface.BOLD); gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(dp(36), ViewGroup.LayoutParams.WRAP_CONTENT)
                }
                top.addView(col)
                if (!split) {
                    // Satu kolom: jumlah total dalam satuan stok (toko eceran, atau rincian disembunyikan).
                    val input = EditText(this).apply {
                        hint = "Di toko"; setSingleLine(true); gravity = Gravity.CENTER
                        inputType = InputType.TYPE_CLASS_NUMBER
                        filters = arrayOf(android.text.InputFilter.LengthFilter(7))
                        setText(entered[p.id].orEmpty())
                        layoutParams = LinearLayout.LayoutParams(dp(84), ViewGroup.LayoutParams.WRAP_CONTENT)
                        doAfterTextChanged {
                            entered[p.id] = it?.toString().orEmpty()
                            styleStatus(status, sub, p)
                            refreshSummary()
                            saveStockCheckDraft(entered)
                        }
                    }
                    top.addView(input)
                }
                top.addView(status)
                row.addView(top)
                if (split) {
                    // Rincian: satu kolom isian per satuan (Dus / Pack / Pcs), total dihitung otomatis.
                    val fieldsLine = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                    val fields = mutableListOf<EditText>()
                    val initial = entered[p.id]?.trim()?.toIntOrNull()?.let { splitStock(it, cols) }
                    cols.forEachIndexed { i, (label, _) ->
                        val f = EditText(this).apply {
                            hint = label; setSingleLine(true); gravity = Gravity.CENTER
                            inputType = InputType.TYPE_CLASS_NUMBER
                            filters = arrayOf(android.text.InputFilter.LengthFilter(5))
                            if (initial != null) {
                                val n = initial[i]
                                // Nol hanya ditulis di satuan terkecil bila seluruh isian bernilai 0.
                                if (n > 0 || (i == cols.lastIndex && initial.all { it == 0 })) setText(n.toString())
                            }
                        }
                        fields += f
                        fieldsLine.addView(f, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                            if (i > 0) marginStart = dp(8)
                        })
                    }
                    fields.forEach { f ->
                        f.doAfterTextChanged {
                            val blank = fields.all { it.text.isNullOrBlank() }
                            val total = fields.indices.sumOf { i ->
                                (fields[i].text?.toString()?.toLongOrNull() ?: 0L) * cols[i].second
                            }.coerceAtMost(9_999_999L)
                            entered[p.id] = if (blank) "" else total.toString()
                            styleStatus(status, sub, p)
                            refreshSummary()
                            saveStockCheckDraft(entered)
                        }
                    }
                    row.addView(fieldsLine, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        topMargin = dp(4); marginEnd = dp(36)
                    })
                }
                styleStatus(status, sub, p)
                list.addView(row)
                list.addView(View(this).apply {
                    setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.divider))
                    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1))
                })
            }
        }
        search.doAfterTextChanged { rebuild() }

        // Tombol tampil/sembunyikan rincian Dus / Pack / Pcs (hanya toko grosir yang punya produk berjenjang).
        val breakdownButton = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            isAllCaps = false
            isVisible = tracked.any { stockColumns(it).size >= 2 }
        }
        fun refreshBreakdownButton() {
            breakdownButton.text = if (breakdownOn) "Sembunyikan rincian Dus/Pack/Pcs" else "Tampilkan rincian Dus/Pack/Pcs"
            ButtonIcons.setIcon(breakdownButton, if (breakdownOn) R.drawable.btn3d_minus else R.drawable.btn3d_box, 20, 6)
        }
        breakdownButton.setOnClickListener {
            breakdownOn = !breakdownOn
            prefs.stockCheckBreakdown = breakdownOn
            refreshBreakdownButton()
            rebuild()
        }
        refreshBreakdownButton()

        val saveLostButton = com.google.android.material.button.MaterialButton(this).apply {
            text = "Simpan hilang"
            isAllCaps = false
            textSize = 13f; maxLines = 2
            ButtonIcons.setIcon(this, R.drawable.btn3d_box, 20, 6)
            backgroundTintList = android.content.res.ColorStateList.valueOf(badColor)
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener {
                val lost = tracked.mapNotNull { p -> physical(p)?.takeIf { it < p.stock }?.let { p to (p.stock - it) } }
                if (lost.isEmpty()) {
                    toast("Tidak ada barang yang kurang")
                    return@setOnClickListener
                }
                confirmSaveLost(lost)
            }
        }
        val syncButton = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = "Samakan stok"
            isAllCaps = false
            textSize = 13f; maxLines = 2
            ButtonIcons.setIcon(this, R.drawable.btn3d_refresh, 20, 6)
            setOnClickListener {
                val extra = tracked.mapNotNull { p -> physical(p)?.takeIf { it > p.stock }?.let { p to it } }
                if (extra.isEmpty()) {
                    toast("Tidak ada stok lebih yang perlu disamakan")
                    return@setOnClickListener
                }
                val detail = extra.joinToString("\n") { (p, v) -> "${p.name}: ${p.stock} → $v" }
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle("Samakan stok yang lebih?")
                    .setMessage("Stok di aplikasi akan diubah mengikuti stok di toko:\n\n$detail\n\nPerubahan dicatat di Riwayat stok.")
                    .setPositiveButton("Ya, samakan") { _, _ ->
                        try {
                            val current = productStore.all().associateBy { it.id }
                            val deltas = mutableMapOf<Long, Int>()
                            extra.forEach { (p, v) ->
                                val now = current[p.id] ?: return@forEach
                                if (v != now.stock) deltas[p.id] = v - now.stock
                            }
                            productStore.adjustStock(deltas)
                            val after = productStore.all().associateBy { it.id }
                            deltas.forEach { (id, d) ->
                                val b = current[id] ?: return@forEach
                                val a = after[id]?.stock ?: (b.stock + d)
                                runCatching { stockMovementStore.add(id, b.name, "Koreksi stok", d, b.stock, a, "Cek stok toko: stok lebih") }
                            }
                            LocalBackup.autoBackup(this@MainActivity)
                        } catch (e: Exception) {
                            showError("Gagal menyamakan stok: ${e.message}")
                            return@setPositiveButton
                        }
                        products = productStore.all()
                        renderProducts()
                        toast("Stok aplikasi sudah disamakan")
                        clearStockCheckDraft()
                        renderStockCheckPage()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }

        box.addView(TextView(this).apply {
            text = "Hitung barang di toko, lalu isi jumlahnya. ✓ = sama dengan aplikasi, ✗ = berbeda. " +
                "Barang yang kurang ditandai HILANG beserta nominalnya. Tekan Simpan hasil agar hasil hitung tercatat dan bisa dilihat lagi."
            textSize = 13f; setTextColor(hintColor)
        })
        box.addView(summary)
        box.addView(breakdownButton)
        box.addView(search)
        box.addView(list)
        val saveResultButton = com.google.android.material.button.MaterialButton(this).apply {
            text = "Simpan hasil"
            isAllCaps = false
            textSize = 13f; maxLines = 2
            ButtonIcons.setIcon(this, R.drawable.btn3d_save, 20, 6)
            setOnClickListener {
                val checked = tracked.mapNotNull { p -> physical(p)?.let { StockCheckEntry(p.id, p.name, p.stock, it) } }
                if (checked.isEmpty()) {
                    toast("Isi jumlah stok di toko dulu")
                    return@setOnClickListener
                }
                confirmSaveStockCheck(checked, tracked.size - checked.size)
            }
        }
        val historyButton = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            val n = stockCheckStore.all().size
            text = if (n > 0) "Riwayat ($n)" else "Riwayat"
            isAllCaps = false
            textSize = 13f; maxLines = 2
            ButtonIcons.setIcon(this, R.drawable.btn3d_report, 20, 6)
            setOnClickListener { showStockCheckHistory() }
        }
        // Dua tombol per baris agar ringkas: [Simpan hasil | Riwayat] dan [Simpan hilang | Samakan stok]
        fun buttonRow(left: View, right: View, top: Int) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.addView(left, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(4) })
            row.addView(right, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(4) })
            box.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = top })
        }
        buttonRow(saveResultButton, historyButton, dp(12))
        buttonRow(saveLostButton, syncButton, dp(8))
        refreshSummary()
        rebuild()
    }

    /** Format jumlah stok untuk riwayat: rincian Dus/Pack/Pcs bila produknya masih ada dan berjenjang. */
    private fun stockCheckQty(entry: StockCheckEntry, qty: Int): String {
        val cols = productStore.all().firstOrNull { it.id == entry.productId }?.let { stockColumns(it) }.orEmpty()
        return if (cols.size >= 2) formatStockBreakdown(qty, cols) else qty.toString()
    }

    private fun stockCheckDiffText(entry: StockCheckEntry): String = when {
        entry.difference == 0 -> "sesuai"
        entry.difference < 0 -> "kurang ${stockCheckQty(entry, -entry.difference)}"
        else -> "lebih ${stockCheckQty(entry, entry.difference)}"
    }

    private fun stockCheckTimeText(time: Long): String =
        SimpleDateFormat("EEE, d MMM yyyy HH:mm", localeId).format(Date(time))

    /** Simpan hasil hitung (semua produk yang sudah diisi) sebagai riwayat. Stok aplikasi tidak berubah. */
    private fun confirmSaveStockCheck(checked: List<StockCheckEntry>, notChecked: Int) {
        val same = checked.count { it.difference == 0 }
        val less = checked.count { it.difference < 0 }
        val more = checked.count { it.difference > 0 }
        MaterialAlertDialogBuilder(this)
            .setTitle("Simpan hasil cek stok?")
            .setMessage(
                "${checked.size} produk akan disimpan:\n✓ $same sesuai   ✗ $less kurang   ✗ $more lebih" +
                    (if (notChecked > 0) "\n\n$notChecked produk belum diisi dan tidak ikut disimpan." else "") +
                    "\n\nIni hanya menyimpan catatan hasil hitung. Stok di aplikasi tidak berubah dan isian dikosongkan untuk cek berikutnya. " +
                    "Catatan bisa dilihat lagi dan dihapus lewat Riwayat cek stok."
            )
            .setPositiveButton("Simpan") { _, _ ->
                val rec = stockCheckStore.add(checked)
                if (rec == null) { toast("Tidak ada yang disimpan"); return@setPositiveButton }
                logActivity("Simpan hasil cek stok", "${checked.size} produk")
                LocalBackup.autoBackupAsync(this)
                toast("Hasil cek stok tersimpan")
                // Kosongkan isian agar cek stok berikutnya mulai dari awal. Status cek buka/tutup toko
                // tidak ikut diubah: sudah tercatat saat isian dihitung.
                stockCheckPrefs().edit().clear().apply()
                renderStockCheckPage()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** Daftar riwayat cek stok; ketuk satu untuk melihat rincian dan menghapus. */
    private fun showStockCheckHistory() {
        val records = stockCheckStore.all()
        if (records.isEmpty()) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Riwayat cek stok")
                .setMessage("Belum ada hasil cek stok yang disimpan. Isi jumlah stok di toko, lalu tekan Simpan hasil.")
                .setPositiveButton("Tutup", null)
                .show()
            return
        }
        val labels = records.map { r ->
            "${stockCheckTimeText(r.time)}\n${r.entries.size} produk • ✓ ${r.sameCount} sesuai • ✗ ${r.lessCount} kurang • ✗ ${r.moreCount} lebih"
        }.toTypedArray()
        MaterialAlertDialogBuilder(this)
            .setTitle("Riwayat cek stok (${records.size})")
            .setItems(labels) { _, which -> showStockCheckDetail(records[which]) }
            .setPositiveButton("Tutup", null)
            .setNegativeButton("Hapus semua") { _, _ -> confirmDeleteAllStockChecks(records) }
            .show()
    }

    private fun showStockCheckDetail(record: StockCheckRecord) {
        val body = record.entries.sortedWith(compareBy({ it.difference == 0 }, { it.productName.lowercase() })).joinToString("\n\n") { e ->
            val mark = if (e.difference == 0) "✓" else "✗"
            "$mark ${e.productName}\nAplikasi ${stockCheckQty(e, e.appStock)} • dihitung ${stockCheckQty(e, e.counted)} • ${stockCheckDiffText(e)}"
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(stockCheckTimeText(record.time))
            .setMessage("${record.entries.size} produk: ✓ ${record.sameCount} sesuai, ✗ ${record.lessCount} kurang, ✗ ${record.moreCount} lebih\n\n$body")
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Kembali") { _, _ -> showStockCheckHistory() }
            .setNegativeButton("Hapus") { _, _ -> confirmDeleteStockCheck(record) }
            .show()
    }

    private fun confirmDeleteStockCheck(record: StockCheckRecord) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus hasil cek stok?")
            .setMessage("Catatan cek stok ${stockCheckTimeText(record.time)} (${record.entries.size} produk) dihapus. Stok di aplikasi tidak berubah.")
            .setPositiveButton("Hapus") { _, _ ->
                requireOwnerPin("Masukkan PIN pemilik toko untuk menghapus riwayat cek stok.", "delete_records") {
                    stockCheckStore.delete(record.id)
                    logActivity("Hapus riwayat cek stok", stockCheckTimeText(record.time))
                    LocalBackup.autoBackupAsync(this)
                    toast("Riwayat cek stok dihapus")
                    if (pageStack.lastOrNull() == Page.STOCKCHECK || shownPage == Page.STOCKCHECK) renderStockCheckPage()
                    showStockCheckHistory()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDeleteAllStockChecks(records: List<StockCheckRecord>) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus semua riwayat?")
            .setMessage("${records.size} catatan cek stok akan dihapus. Stok di aplikasi tidak berubah.")
            .setPositiveButton("Hapus semua") { _, _ ->
                requireOwnerPin("Masukkan PIN pemilik toko untuk menghapus semua riwayat cek stok.", "delete_records") {
                    stockCheckStore.deleteMany(records.map { it.id }.toSet())
                    logActivity("Hapus riwayat cek stok", "${records.size} catatan")
                    LocalBackup.autoBackupAsync(this)
                    toast("Riwayat cek stok dihapus")
                    if (shownPage == Page.STOCKCHECK) renderStockCheckPage()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** Konfirmasi lalu mencatat barang yang kurang sebagai HILANG; stok aplikasi dikurangi. */
    private fun confirmSaveLost(lost: List<Pair<Product, Int>>) {
        val total = lost.sumOf { (p, q) -> q.toLong() * p.pricePerBase }
        val detail = lost.joinToString("\n") { (p, q) ->
            "${p.name}: hilang $q = Rp. ${ReceiptFormatter.rupiah(q.toLong() * p.pricePerBase)}"
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Simpan sebagai barang hilang?")
            .setMessage(
                "$detail\n\nTotal hilang: Rp. ${ReceiptFormatter.rupiah(total)}\n\n" +
                    "Stok aplikasi dikurangi sesuai barang yang hilang. Jika barangnya ketemu, tekan \"Barang ketemu\" " +
                    "agar stok bertambah normal lagi."
            )
            .setPositiveButton("Simpan hilang") { _, _ ->
                try {
                    val now = System.currentTimeMillis()
                    val current = productStore.all().associateBy { it.id }
                    val deltas = mutableMapOf<Long, Int>()
                    val records = mutableListOf<LostItem>()
                    lost.forEachIndexed { index, (p, q) ->
                        val cur = current[p.id] ?: return@forEachIndexed
                        // Hitung dari stok saat ini agar tidak berlebih bila stok berubah sejak dicek.
                        val qty = minOf(q, cur.stock).coerceAtLeast(0)
                        if (qty <= 0) return@forEachIndexed
                        deltas[p.id] = -qty
                        records += LostItem(now + index, now, p.id, p.name, qty, p.pricePerBase)
                    }
                    if (records.isEmpty()) {
                        toast("Stok sudah berubah, tidak ada yang disimpan")
                        return@setPositiveButton
                    }
                    productStore.adjustStock(deltas)
                    val after = productStore.all().associateBy { it.id }
                    records.forEach { r ->
                        val b = current[r.productId] ?: return@forEach
                        val a = after[r.productId]?.stock ?: (b.stock - r.qty)
                        runCatching { stockMovementStore.add(r.productId, r.productName, "Barang hilang", -r.qty, b.stock, a, "Cek stok toko: barang hilang") }
                    }
                    lostItemStore.add(records)
                    LocalBackup.autoBackup(this)
                } catch (e: Exception) {
                    showError("Gagal menyimpan barang hilang: ${e.message}")
                    return@setPositiveButton
                }
                products = productStore.all()
                renderProducts()
                clearStockCheckDraft()
                toast("Barang hilang tersimpan")
                refreshLostUi()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmLostFound(item: LostItem) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Barang ketemu?")
            .setMessage("${item.productName} (${item.qty} barang) ditandai sudah ketemu. Stok aplikasi bertambah ${item.qty} sehingga kembali normal.")
            .setPositiveButton("Ya, ketemu") { _, _ ->
                try {
                    val before = productStore.all().firstOrNull { it.id == item.productId }
                    if (before != null && before.trackStock) {
                        productStore.adjustStock(mapOf(item.productId to item.qty))
                        val after = productStore.all().firstOrNull { it.id == item.productId }?.stock ?: (before.stock + item.qty)
                        runCatching { stockMovementStore.add(item.productId, item.productName, "Barang ketemu", item.qty, before.stock, after, "Barang hilang sudah ketemu") }
                    }
                    lostItemStore.markFound(item.id, System.currentTimeMillis())
                    LocalBackup.autoBackup(this)
                } catch (e: Exception) {
                    showError("Gagal menandai barang ketemu: ${e.message}")
                    return@setPositiveButton
                }
                products = productStore.all()
                renderProducts()
                toast("Barang ketemu, stok ${item.productName} kembali normal")
                refreshLostUi()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** Render ulang halaman yang sedang tampil (Cek stok atau Barang hilang). */
    private fun refreshLostUi() {
        if (pageStack.lastOrNull() == Page.LOSTITEMS) renderLostItemsPage() else renderStockCheckPage()
    }

    private fun openLostItemsPage() {
        if (stockCheckUnlocked) { renderLostItemsPage(); return }
        // Dibuka langsung tanpa lewat Cek stok (mis. aplikasi dibuka ulang): minta PIN dulu.
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        requireOwnerPin("Masukkan PIN pemilik toko untuk membuka daftar barang hilang.", "lostitems") {
            stockCheckUnlocked = true
            renderLostItemsPage()
        }
    }

    /** Halaman Barang hilang: kartu merah = masih hilang, hijau = sudah ketemu. Bisa dihapus. */
    private fun renderLostItemsPage() {
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val badColor = ContextCompat.getColor(this, R.color.status_error)
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        fun rp(value: Long) = "Rp. ${ReceiptFormatter.rupiah(value)}"
        fun outlined(label: String, onClick: () -> Unit) = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = label
            isAllCaps = false
            ButtonIcons.iconFor(label)?.let { ButtonIcons.setIcon(this, it, 20, 6) }
            setOnClickListener { onClick() }
        }

        val all = lostItemStore.all()
        if (all.isEmpty()) {
            box.addView(TextView(this).apply {
                text = "Belum ada catatan barang hilang.\nBarang yang kurang saat Cek stok bisa disimpan sebagai hilang."
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(0, dp(24), 0, 0)
            })
            return
        }
        val open = all.filter { !it.isFound }
        val found = all.filter { it.isFound }
        box.addView(TextView(this).apply {
            if (open.isEmpty()) {
                text = "✓  Tidak ada barang hilang yang belum ketemu"
                setTextColor(okColor)
            } else {
                text = "⚠  MASIH HILANG: ${open.size} catatan • total ${rp(open.sumOf { it.value })}"
                setTextColor(badColor)
            }
            textSize = 15f; setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(4))
        })

        (open + found).forEach { item ->
            val isFound = item.isFound
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = GradientDrawable().apply {
                    setColor(ContextCompat.getColor(this@MainActivity, if (isFound) R.color.status_ok_bg else R.color.status_error_bg))
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(1), if (isFound) okColor else badColor)
                }
            }
            card.addView(TextView(this).apply {
                text = (if (isFound) "✓ KETEMU  •  " else "⚠ HILANG  •  ") + item.productName
                textSize = 15f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(if (isFound) okColor else badColor)
            })
            card.addView(TextView(this).apply {
                text = "${item.qty} barang x ${rp(item.unitPrice)} = ${rp(item.value)}"
                textSize = 13f; setTextColor(dark)
            })
            card.addView(TextView(this).apply {
                text = "Hilang: ${dateFormat.format(Date(item.time))}" +
                    if (isFound) "\nKetemu: ${dateFormat.format(Date(item.foundTime))} • stok sudah dikembalikan" else ""
                textSize = 12f; setTextColor(dark)
            })
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            if (!isFound) {
                actions.addView(outlined("Barang ketemu") { confirmLostFound(item) },
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            }
            actions.addView(outlined("Hapus") { confirmDeleteLost(item) },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { if (!isFound) marginStart = dp(8) })
            card.addView(actions, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            box.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
        }

        if (found.isNotEmpty()) {
            box.addView(outlined("Hapus semua yang sudah ketemu") {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Hapus yang sudah ketemu?")
                    .setMessage("${found.size} catatan barang yang sudah ketemu akan dihapus dari daftar. Stok aplikasi tidak berubah.")
                    .setPositiveButton("Hapus") { _, _ ->
                        lostItemStore.deleteFound()
                        runCatching { LocalBackup.autoBackup(this) }
                        toast("Catatan yang sudah ketemu dihapus")
                        renderLostItemsPage()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(16) })
        }
    }

    private fun confirmDeleteLost(item: LostItem) {
        val note = if (item.isFound) "Stok aplikasi tidak berubah."
            else "Barang ini belum ketemu: stok aplikasi TIDAK dikembalikan. Gunakan \"Barang ketemu\" jika barangnya ketemu."
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus catatan?")
            .setMessage("${item.productName} (${item.qty} barang) dihapus dari daftar barang hilang.\n\n$note")
            .setPositiveButton("Hapus") { _, _ ->
                requireOwnerPin("Verifikasi pemilik untuk menghapus catatan barang hilang.", "delete_records") {
                    lostItemStore.delete(item.id)
                    runCatching { LocalBackup.autoBackup(this) }
                    toast("Catatan dihapus")
                    renderLostItemsPage()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ---------- Pesanan nanti (bon titipan pelanggan, dicocokkan dengan scan barang) ----------

    private var pendingOpenOrderId: Long? = null
    private var pendingBonMode = false

    private fun pendingButton(label: String, filled: Boolean, onClick: () -> Unit): com.google.android.material.button.MaterialButton {
        val button = if (filled) com.google.android.material.button.MaterialButton(this)
        else com.google.android.material.button.MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle)
        return button.apply {
            text = label
            isAllCaps = false
            // Satu baris saja; teks panjang mengecil otomatis, jadi tombol sebaris tinggi dan posisinya sama.
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this, 10, 15, 1, android.util.TypedValue.COMPLEX_UNIT_SP
            )
            ButtonIcons.iconFor(label)?.let { ButtonIcons.setIcon(this, it, 20, 6) }
            setOnClickListener { onClick() }
        }
    }

    private fun pendingCard(bgColor: Int, strokeColor: Int): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = GradientDrawable().apply {
            setColor(bgColor)
            cornerRadius = dp(14).toFloat()
            setStroke(dp(1), strokeColor)
        }
    }

    private fun refreshPendingIfShown() {
        if (shownPage == Page.PENDING) renderPendingPage()
    }

    private fun savePendingItems(orderId: Long, list: List<PendingItem>) {
        pendingOrderStore.replaceItems(orderId, list)
        LocalBackup.autoBackupAsync(this)
    }

    private fun renderPendingPage() {
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        val open = pendingOpenOrderId?.let { pendingOrderStore.get(it) }
        if (open == null) {
            pendingOpenOrderId = null
            renderPendingList(box)
        } else {
            renderPendingDetail(box, open)
        }
    }

    private fun renderPendingList(box: LinearLayout) {
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val okBg = ContextCompat.getColor(this, R.color.status_ok_bg)
        val cardColor = ContextCompat.getColor(this, R.color.card)
        val brand = ContextCompat.getColor(this, R.color.brand)
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        val soft = ContextCompat.getColor(this, R.color.text_secondary)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        box.addView(pendingButton("Tambah pesanan nanti (scan bon)", true) { choosePendingBonSource() },
            LinearLayout.LayoutParams(match, wrap))

        val all = pendingOrderStore.all()
        if (all.isEmpty()) {
            box.addView(TextView(this).apply {
                text = "Belum ada pesanan nanti.\n\nContoh: pelanggan menitipkan bon belanjaan dan mengambilnya nanti. " +
                    "Foto bon itu, isinya muncul otomatis di sini. Saat barang disiapkan, scan satu per satu; " +
                    "barang yang cocok dicentang. Setelah semua cocok, masukkan ke transaksi."
                textSize = 14f
                setTextColor(soft)
                setPadding(0, dp(24), 0, 0)
            })
            return
        }
        val waiting = all.filter { !it.isDone }
        val done = all.filter { it.isDone }
        box.addView(TextView(this).apply {
            text = if (waiting.isEmpty()) "Tidak ada pesanan yang menunggu" else "${waiting.size} pesanan menunggu"
            textSize = 15f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(dark)
            setPadding(0, dp(12), 0, dp(4))
        })
        waiting.forEach { order ->
            val ready = order.completeCount == order.items.size
            val card = pendingCard(if (ready) okBg else cardColor, if (ready) okColor else brand)
            card.addView(TextView(this).apply {
                text = (if (ready) "✓ " else "🕒 ") + order.customer.ifBlank { "Pesanan tanpa nama" }
                textSize = 16f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(if (ready) okColor else dark)
            })
            card.addView(TextView(this).apply {
                text = "${order.items.size} jenis barang • ${order.completeCount} sudah cocok\n" +
                    "Dititipkan: ${dateFormat.format(Date(order.time))}"
                textSize = 13f; setTextColor(dark)
            })
            card.setOnClickListener { pendingOpenOrderId = order.id; renderPendingPage() }
            box.addView(card, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
        }
        if (done.isNotEmpty()) {
            box.addView(TextView(this).apply {
                text = "Sudah masuk transaksi"
                textSize = 14f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(soft)
                setPadding(0, dp(18), 0, dp(2))
            })
            done.forEach { order ->
                val card = pendingCard(okBg, okColor)
                card.addView(TextView(this).apply {
                    text = "✓ " + order.customer.ifBlank { "Pesanan tanpa nama" } + "  •  ${order.items.size} jenis barang"
                    textSize = 14f; setTypeface(typeface, Typeface.BOLD)
                    setTextColor(okColor)
                })
                card.addView(TextView(this).apply {
                    text = "Masuk transaksi: ${dateFormat.format(Date(order.doneTime))}"
                    textSize = 12f; setTextColor(dark)
                })
                val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                actions.addView(pendingButton("Masuk ke transaksi", true) { openDonePendingInTransaction(order.id) },
                    LinearLayout.LayoutParams(0, wrap, 1.6f))
                actions.addView(pendingButton("Hapus", false) { confirmDeletePendingOrder(order) },
                    LinearLayout.LayoutParams(0, wrap, 1f).apply { marginStart = dp(8) })
                card.addView(actions, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(6) })
                box.addView(card, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
            }
        }
    }

    private fun renderPendingDetail(box: LinearLayout, order: PendingOrder) {
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val okBg = ContextCompat.getColor(this, R.color.status_ok_bg)
        val cardColor = ContextCompat.getColor(this, R.color.card)
        val divider = ContextCompat.getColor(this, R.color.divider)
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        val soft = ContextCompat.getColor(this, R.color.text_secondary)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        box.addView(pendingButton("Kembali ke daftar pesanan", false) { pendingOpenOrderId = null; renderPendingPage() },
            LinearLayout.LayoutParams(match, wrap))
        box.addView(TextView(this).apply {
            text = order.customer.ifBlank { "Pesanan tanpa nama" }
            textSize = 19f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(dark)
            setPadding(0, dp(12), 0, 0)
        })
        val total = order.items.size
        val ready = order.completeCount
        box.addView(TextView(this).apply {
            text = "Dititipkan ${dateFormat.format(Date(order.time))}\n" +
                if (ready == total) "✓ Semua $total barang sudah cocok" else "$ready dari $total barang sudah cocok (dicentang)"
            textSize = 13f
            setTextColor(if (ready == total) okColor else soft)
            setPadding(0, dp(2), 0, dp(8))
        })
        if (ready < total) {
            box.addView(pendingButton("Scan barang satu per satu", true) { scanPendingItems(order.id) },
                LinearLayout.LayoutParams(match, wrap))
        }
        val (orderEstimate, allPriced) = pendingOrderTotal(order)
        val paid = order.paid
        box.addView(TextView(this).apply {
            text = "Perkiraan total: ${if (allPriced) "Rp ${ReceiptFormatter.rupiah(orderEstimate)}" else "belum lengkap (produk belum semua cocok)"}\n" +
                "DP diterima: Rp ${ReceiptFormatter.rupiah(paid)}" +
                if (allPriced) "\nSisa tagihan: Rp ${ReceiptFormatter.rupiah((orderEstimate - paid).coerceAtLeast(0L))}" else ""
            textSize = 13f; setTextColor(dark); setPadding(0, dp(4), 0, dp(8))
        })
        if (!order.isDone) {
            box.addView(pendingButton("Catat pembayaran DP", true) { showPendingDownPayment(order) },
                LinearLayout.LayoutParams(match, wrap).apply { bottomMargin = dp(6) })
            // Kabari pelanggan lewat WhatsApp bahwa pesanannya sudah disiapkan.
            val waButton = pendingButton(
                if (ready == total) "Kabari pelanggan: pesanan siap (WA)" else "Kirim WA ke pelanggan",
                ready == total
            ) { notifyPendingByWhatsApp(order.id) }
            ButtonIcons.setIcon(waButton, R.drawable.ic_brand_whatsapp, 22)
            box.addView(waButton, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(4) })
        }
        val tools = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tools.addView(pendingButton("Tambah barang", false) { addPendingItemDialog(order.id) },
            LinearLayout.LayoutParams(0, wrap, 1f))
        tools.addView(pendingButton("Hapus pesanan", false) { confirmDeletePendingOrder(order) },
            LinearLayout.LayoutParams(0, wrap, 1f).apply { marginStart = dp(8) })
        box.addView(tools, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(4) })

        order.items.forEachIndexed { index, item ->
            val complete = item.isComplete
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = GradientDrawable().apply {
                    setColor(if (complete) okBg else cardColor)
                    cornerRadius = dp(12).toFloat()
                    setStroke(dp(1), if (complete) okColor else divider)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { showPendingItemMenu(order.id, index) }
            }
            row.addView(TextView(this).apply {
                text = if (complete) "☑" else "☐"
                textSize = 28f
                setTextColor(if (complete) okColor else soft)
                setPadding(0, 0, dp(12), 0)
            })
            val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            col.addView(TextView(this).apply {
                text = item.name
                textSize = 15f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(if (complete) okColor else dark)
            })
            val productName = products.firstOrNull { it.id == item.productId }?.name
            col.addView(TextView(this).apply {
                text = "Jumlah di bon: ${item.qty}  •  cocok: ${item.scanned.coerceAtMost(item.qty)}/${item.qty}" +
                    when {
                        productName != null && !productName.equals(item.name, ignoreCase = true) -> "\nProduk toko: $productName"
                        productName == null -> "\nBelum terhubung ke produk toko (terhubung otomatis saat discan)"
                        else -> ""
                    }
                textSize = 12f; setTextColor(dark)
            })
            row.addView(col, LinearLayout.LayoutParams(0, wrap, 1f))
            box.addView(row, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
        }

        val rest = total - ready
        val label = if (rest == 0) "Masukkan ke transaksi ($total barang)" else "Masukkan yang sudah dicentang ke transaksi ($ready)"
        box.addView(pendingButton(label, ready > 0) { confirmMovePendingToCart(order.id) },
            LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(16) })
    }

    private fun showPendingDownPayment(order: PendingOrder) {
        val input = EditText(this).apply {
            hint = "Nominal DP (Rp)"
            inputType = InputType.TYPE_CLASS_NUMBER
            // Tampilkan DP saat ini agar pengguna bisa mengganti nominal, bukan menambahkannya lagi.
            if (order.paid > 0L) setText("Rp. ${ReceiptFormatter.rupiah(order.paid)}")
        }
        formatRupiahInput(input)
        MaterialAlertDialogBuilder(this)
            .setMessage("Masukkan total DP yang benar. Nominal ini akan menggantikan DP sebelumnya, bukan ditambahkan.")
            .setView(input).setPositiveButton("Simpan", null).setNegativeButton("Batal", null)
            .create().also { dialog ->
                val titleBar = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(24), dp(8), dp(16), dp(4))
                }
                titleBar.addView(ImageView(this@MainActivity).apply {
                    setImageResource(R.drawable.ic3d_dp)
                    contentDescription = "Ikon uang muka"
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    layoutParams = LinearLayout.LayoutParams(dp(42), dp(42)).apply { marginEnd = dp(10) }
                })
                titleBar.addView(TextView(this@MainActivity).apply {
                    text = "Masukkan total DP"
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                })
                dialog.setCustomTitle(titleBar)
                dialog.setOnShowListener {
                    dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                        val amount = parseNumber(input.text?.toString()) ?: 0L
                        val (estimated, priced) = pendingOrderTotal(order)
                        if (amount < 0L) { input.error = "Nominal DP tidak valid"; return@setOnClickListener }
                        if (priced && amount > estimated) {
                            input.error = "DP melebihi perkiraan total tagihan"; return@setOnClickListener
                        }
                        val difference = amount - order.paid
                        val updated = pendingOrderStore.setDownPayment(order.id, amount, "DP pelanggan")
                        if (updated != null && difference != 0L) runCatching {
                            cashInMovementStore.addAdjustment(difference, "Penyesuaian DP pesanan ${order.customer}")
                        }
                        if (updated == null) { input.error = "Pesanan tidak ditemukan"; return@setOnClickListener }
                        LocalBackup.autoBackupAsync(this); dialog.dismiss(); toast(if (amount == 0L) "DP pelanggan dihapus" else "DP pelanggan diperbarui"); renderPendingPage()
                    }
                }
                dialog.showWithTopClose()
            }
    }

    private fun confirmDeletePendingOrder(order: PendingOrder) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus pesanan?")
            .setMessage("Pesanan ${order.customer.ifBlank { "tanpa nama" }} (${order.items.size} jenis barang) akan dihapus dari daftar.")
            .setPositiveButton("Hapus") { _, _ ->
                pendingOrderStore.delete(order.id)
                LocalBackup.autoBackupAsync(this)
                if (pendingOpenOrderId == order.id) pendingOpenOrderId = null
                toast("Pesanan dihapus")
                refreshPendingIfShown()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // --- Menambah pesanan dari foto bon ---

    private fun choosePendingBonSource() {
        pendingBonMode = true
        MaterialAlertDialogBuilder(this)
            .setTitle("Scan bon titipan")
            .setItems(arrayOf("📷  Foto bon dengan kamera", "🖼️  Pilih foto bon dari galeri", "✍️  Input manual tanpa foto")) { _, which ->
                when (which) {
                    0 -> takePurchaseReceiptPhoto()
                    1 -> receiptGalleryLauncher.launch("image/*")
                    2 -> { pendingBonMode = false; showPendingBonReview("") }
                }
            }
            .setOnCancelListener { pendingBonMode = false }
            .show()
    }

    /** Foto dari kamera / galeri: bila sedang membuat pesanan nanti, isinya dibaca sebagai bon titipan. */
    private fun processReceiptPhoto(uri: Uri) {
        if (pendingBonMode) {
            pendingBonMode = false
            processPendingBon(uri)
        } else {
            processPurchaseReceipt(uri)
        }
    }

    private fun processPendingBon(uri: Uri) {
        toast("Membaca isi bon…")
        runCatching { InputImage.fromFilePath(this, uri) }
            .onSuccess { image ->
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                recognizer.process(image)
                    .addOnSuccessListener { result ->
                        recognizer.close()
                        showPendingBonReview(result.text)
                    }
                    .addOnFailureListener { error ->
                        recognizer.close()
                        showError("Bon belum bisa dibaca. Kamu tetap bisa input manual.\n\n${error.localizedMessage ?: "Coba foto ulang dengan pencahayaan lebih baik."}")
                    }
            }
            .onFailure { showError("Foto tidak bisa dibuka: ${it.message}") }
    }

    /** Daftar (nama barang, jumlah) dari teks hasil OCR bon. Bon tanpa harga pun dikenali. */
    private fun parsePendingBonLines(ocrText: String): List<Pair<String, Int>> {
        val result = mutableListOf<Pair<String, Int>>()
        val priced = parsePurchaseLines(ocrText)
        priced.forEach { result += it.first to it.second }
        val known = priced.map { it.first.lowercase() }
        val ignored = Regex("(?i)total|subtotal|tunai|kembali|diskon|ppn|tanggal|invoice|nota|faktur|alamat|telp|terima kasih|kasir|struk")
        val withQtyFirst = Regex("^(\\d{1,4})\\s*[xX×]?\\s+([A-Za-z].*)$")
        val withQtyLast = Regex("^([A-Za-z].*?)\\s*[xX×]\\s*(\\d{1,4})$")
        fun add(nameRaw: String, qtyRaw: String) {
            val name = nameRaw.trim().replace(Regex("\\s+"), " ").trim('-', ':', '.', '|')
            val qty = qtyRaw.toIntOrNull() ?: return
            if (name.length >= 2 && name.any(Char::isLetter) && qty in 1..99_999) result += name to qty
        }
        ocrText.lines().map { it.trim().replace(Regex("\\s+"), " ") }.filter { it.length >= 3 }.forEach { line ->
            if (ignored.containsMatchIn(line)) return@forEach
            if (known.any { line.lowercase().contains(it) }) return@forEach
            val first = withQtyFirst.find(line)
            val last = withQtyLast.find(line)
            when {
                first != null -> add(first.groupValues[2], first.groupValues[1])
                last != null -> add(last.groupValues[1], last.groupValues[2])
            }
        }
        return result
    }

    private fun showPendingBonReview(ocrText: String) {
        val parsed = parsePendingBonLines(ocrText)
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(4), dp(20), dp(4)) }
        // Nama pelanggan: pilih dari data pelanggan (bisa dicari), atau ketik nama baru lalu otomatis tersimpan.
        val customer = android.widget.AutoCompleteTextView(this).apply {
            hint = "Nama pelanggan (cari / ketik baru)"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            threshold = 1
            dropDownHeight = dp(220)
            setAdapter(SuggestAdapter(
                this@MainActivity, { customers },
                { list, q ->
                    val words = q.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
                    list.filter { c -> words.all { c.name.lowercase().contains(it) || c.phone.contains(it) } }
                        .sortedBy { it.name.lowercase() }
                },
                { it.name }, { it.phone }
            ))
            setOnFocusChangeListener { v, focused -> if (focused && text.isNullOrEmpty()) post { if (isAttachedToWindow) (v as android.widget.AutoCompleteTextView).showDropDown() } }
        }
        outer.addView(customer)
        outer.addView(TextView(this).apply {
            text = "Nama yang belum terdaftar otomatis disimpan ke data pelanggan."
            textSize = 11f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(dp(4), 0, 0, 0)
        })
        outer.addView(TextView(this).apply {
            text = when {
                ocrText.isBlank() -> "Isi barang titipan secara manual."
                parsed.isEmpty() -> "Tulisan terbaca, tetapi daftar barang belum dikenali otomatis. Isi manual di bawah."
                else -> "${parsed.size} barang terbaca dari bon. Periksa nama dan jumlahnya, perbaiki bila salah."
            }
            textSize = 12f
            setPadding(0, dp(8), 0, dp(8))
        })
        if (ocrText.isNotBlank() && parsed.isEmpty()) {
            outer.addView(TextView(this).apply {
                text = "Teks terbaca:\n$ocrText"
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(dp(10), dp(8), dp(10), dp(8))
                setBackgroundResource(R.drawable.bg_field)
            })
        }
        val rows = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        outer.addView(rows)
        val drafts = mutableListOf<Pair<EditText, EditText>>()

        fun addLine(nameValue: String = "", qtyValue: String = "1") {
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val name = android.widget.AutoCompleteTextView(this).apply {
                hint = "Nama barang (cari dari produk)"
                setSingleLine(true); setText(nameValue); textSize = 14f
                threshold = 1
                dropDownHeight = dp(220)
                setAdapter(SuggestAdapter(
                    this@MainActivity, { products },
                    { list, q -> ProductSearch.filter(list, q) },
                    { it.name }, { if (it.barcode.isNotBlank()) "Barcode ${it.barcode}" else "" }
                ))
                // Produk yang dipilih dari saran dicatat agar langsung terhubung ke produk itu.
                setOnItemClickListener { parent, _, position, _ ->
                    tag = parent.getItemAtPosition(position) as? Product
                }
            }
            val qty = EditText(this).apply {
                hint = "Jml"; setSingleLine(true); inputType = InputType.TYPE_CLASS_NUMBER
                filters = arrayOf<InputFilter>(InputFilter.LengthFilter(5))
                setText(qtyValue); textSize = 14f; gravity = Gravity.CENTER
            }
            val pair = name to qty
            val remove = TextView(this).apply {
                text = "✕"; textSize = 18f
                gravity = Gravity.CENTER
                contentDescription = "Hapus baris"
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.status_error))
                setOnClickListener { rows.removeView(line); drafts.remove(pair) }
            }
            line.addView(name, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            line.addView(qty, LinearLayout.LayoutParams(dp(64), ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(6) })
            line.addView(remove, LinearLayout.LayoutParams(dp(40), dp(40)))
            rows.addView(line)
            drafts += pair
        }
        parsed.forEach { addLine(it.first, it.second.toString()) }
        if (drafts.isEmpty()) addLine()
        val addButton = Button(this).apply { text = "+ Tambah barang"; isAllCaps = false }
        ButtonIcons.setIcon(addButton, R.drawable.btn3d_plus, 22)
        addButton.setOnClickListener { addLine() }
        outer.addView(addButton)

        MaterialAlertDialogBuilder(this).setTitle("Periksa isi bon")
            .setView(ScrollView(this).apply { addView(outer) })
            .setPositiveButton("Simpan pesanan", null)
            .setNegativeButton("Batal", null)
            .showWithTopClose().also { dialog ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                    val lines = drafts.mapNotNull { (nameField, qtyField) ->
                        val name = nameField.text.toString().trim()
                        val qty = qtyField.text.toString().trim().toIntOrNull() ?: 1
                        if (name.isBlank() || qty <= 0) null else name to qty.coerceAtMost(99_999)
                    }
                    if (lines.isEmpty()) { toast("Isi minimal satu barang"); return@setOnClickListener }
                    val picked = drafts.associate { (nameField, _) ->
                        nameField.text.toString().trim().lowercase() to
                            ((nameField.tag as? Product)?.takeIf { it.name.equals(nameField.text.toString().trim(), true) })
                    }
                    val newItems = lines.map { (name, qty) ->
                        val product = picked[name.lowercase()] ?: PendingMatch.productForName(products, name)
                        PendingItem(name = product?.name ?: name, qty = qty, productId = product?.id ?: 0L)
                    }
                    val customerName = ensureCustomerRegistered(customer.text.toString())
                    runCatching { pendingOrderStore.create(customerName, newItems) }
                        .onSuccess { order ->
                            dialog.dismiss()
                            LocalBackup.autoBackupAsync(this)
                            pendingOpenOrderId = order.id
                            toast("Pesanan nanti tersimpan: ${order.items.size} jenis barang")
                            if (shownPage == Page.PENDING) renderPendingPage() else openPage(Page.PENDING)
                        }
                        .onFailure { showError("Gagal menyimpan pesanan: ${it.message}") }
                }
            }
    }

    /**
     * Nama pelanggan dari pesanan: bila sudah ada di data pelanggan dipakai nama aslinya (huruf besar/kecil
     * disamakan); bila belum ada, otomatis disimpan sebagai pelanggan baru. Mengembalikan nama final.
     */
    private fun ensureCustomerRegistered(rawName: String): String {
        val name = rawName.trim()
        if (name.isEmpty()) return ""
        customers.firstOrNull { it.name.trim().equals(name, ignoreCase = true) }?.let { return it.name }
        runCatching { customerStore.save(Customer(id = 0L, name = name)) }
            .onSuccess { saved ->
                customers = customerStore.all()
                LocalBackup.autoBackupAsync(this)
                reportCustomerTelegram("👤 PELANGGAN BARU", saved, "Ditambahkan otomatis dari Pesanan Nanti.")
            }
        return name
    }

    // --- Kabari pelanggan lewat WhatsApp ---

    /** Nomor HP ke format wa.me (62...). Kosong bila tidak ada angka. */
    private fun whatsAppNumber(raw: String): String {
        var phone = raw.filter { it.isDigit() }
        if (phone.startsWith("0")) phone = "62" + phone.drop(1)
        else if (phone.startsWith("8")) phone = "62$phone"
        return phone
    }

    /**
     * Tombol WA di pesanan nanti: membuka WhatsApp ke nomor pelanggan dengan pesan "pesanan sudah disiapkan".
     * Nomor diambil dari data pelanggan; bila belum ada, ditanyakan lalu disimpan ke data pelanggan.
     */
    private fun notifyPendingByWhatsApp(orderId: Long) {
        val order = pendingOrderStore.get(orderId) ?: return
        val total = order.items.size
        val ready = order.completeCount
        if (ready < total) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Barang belum lengkap")
                .setMessage("Baru $ready dari $total barang yang dicocokkan. Tetap kirim kabar ke pelanggan?")
                .setPositiveButton("Tetap kirim") { _, _ -> prepareWhatsAppForPending(order) }
                .setNegativeButton("Batal", null)
                .showWithTopClose()
        } else {
            prepareWhatsAppForPending(order)
        }
    }

    private fun prepareWhatsAppForPending(order: PendingOrder) {
        val customer = customers.firstOrNull { it.name.trim().equals(order.customer.trim(), ignoreCase = true) }
        val phone = whatsAppNumber(customer?.phone.orEmpty())
        if (phone.isNotBlank()) {
            openPendingWhatsApp(order, phone)
            return
        }
        // Nomor belum ada: tanyakan sekali, lalu simpan ke data pelanggan supaya berikutnya otomatis.
        val input = EditText(this).apply {
            hint = "Nomor HP / WhatsApp, mis. 0812xxxxxxx"
            inputType = InputType.TYPE_CLASS_PHONE
            setSingleLine(true)
            filters = arrayOf<InputFilter>(InputFilter.LengthFilter(20))
        }
        val holder = FrameLayout(this).apply { setPadding(dp(24), dp(8), dp(24), 0); addView(input) }
        val who = order.customer.ifBlank { "pelanggan" }
        MaterialAlertDialogBuilder(this)
            .setTitle("Nomor WA $who belum ada")
            .setMessage("Isi nomornya. Nomor ini disimpan ke data pelanggan.")
            .setView(holder)
            .setPositiveButton("Kirim WA", null)
            .setNegativeButton("Batal", null)
            .showWithTopClose().also { dialog ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                    val number = whatsAppNumber(input.text?.toString().orEmpty())
                    if (number.length < 9) { toast("Nomor HP belum benar."); return@setOnClickListener }
                    val raw = input.text?.toString()?.trim().orEmpty()
                    runCatching {
                        if (customer != null) customerStore.save(customer.copy(phone = raw))
                        else if (order.customer.isNotBlank()) customerStore.save(Customer(id = 0L, name = order.customer.trim(), phone = raw))
                        else null
                    }.onSuccess {
                        customers = customerStore.all()
                        LocalBackup.autoBackupAsync(this)
                    }
                    dialog.dismiss()
                    openPendingWhatsApp(order, number)
                }
            }
    }

    /**
     * Perkiraan total pesanan dari harga jual produk toko (hanya total, bukan harga per barang).
     * Pasangan: (total, apakah semua barang punya harga). Barang tanpa produk yang cocok tidak ikut dihitung.
     */
    private fun pendingOrderTotal(order: PendingOrder): Pair<Long, Boolean> {
        var sum = 0L
        var allPriced = true
        order.items.forEach { item ->
            val product = products.firstOrNull { it.id == item.productId && item.productId > 0L }
                ?: PendingMatch.productForName(products, item.name)
            if (product == null) { allPriced = false; return@forEach }
            val units = product.sellUnits()
            val unit = units.firstOrNull { it.unitQty == item.unitQty } ?: units[0]
            val price = product.priceForUnit(unit.unitQty, unit.price)
            sum += price * item.qty
        }
        return sum to allPriced
    }

    private fun openPendingWhatsApp(order: PendingOrder, phone: String) {
        val store = prefs.storeName.trim().ifBlank { "toko kami" }
        val message = buildString {
            append(if (order.customer.isBlank()) "Halo," else "Halo ${order.customer.trim()},")
            append(" pesanan titipan Anda di $store sudah kami siapkan dan siap diambil.\n\n")
            order.items.take(15).forEach { append("• ${it.name} x${it.qty}\n") }
            if (order.items.size > 15) append("• dan ${order.items.size - 15} barang lainnya\n")
            val (sum, allPriced) = pendingOrderTotal(order)
            if (sum > 0L) {
                append("\n${if (allPriced) "Total" else "Total sementara"}: Rp ${ReceiptFormatter.rupiah(sum)}")
                if (!allPriced) append(" (belum termasuk barang yang harganya belum terdata)")
                append("\n")
                if (order.paid > 0L) {
                    append("DP diterima: Rp ${ReceiptFormatter.rupiah(order.paid)}\n")
                    if (allPriced) append("Sisa tagihan: Rp ${ReceiptFormatter.rupiah((sum - order.paid).coerceAtLeast(0L))}\n")
                }
            }
            append("\nTerima kasih.")
        }
        val url = "https://wa.me/$phone?text=${Uri.encode(message)}"
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            toast("Tidak dapat membuka WhatsApp atau browser.")
        }
    }

    // --- Menambah / mengubah barang pada pesanan ---

    private fun addPendingItemDialog(orderId: Long) {
        showReturnProductPicker { p ->
            askNumber("Jumlah ${p.name}", 1, "Berapa banyak yang dipesan?") { qty ->
                val order = pendingOrderStore.get(orderId) ?: return@askNumber
                if (qty <= 0) return@askNumber
                savePendingItems(orderId, order.items + PendingItem(p.name, qty.coerceAtMost(99_999), p.id))
                refreshPendingIfShown()
            }
        }
    }

    private fun updatePendingItem(orderId: Long, index: Int, transform: (PendingItem) -> PendingItem) {
        val order = pendingOrderStore.get(orderId) ?: return
        if (index !in order.items.indices) return
        val list = order.items.toMutableList()
        list[index] = transform(list[index])
        savePendingItems(orderId, list)
        refreshPendingIfShown()
    }

    private fun showPendingItemMenu(orderId: Long, index: Int) {
        val order = pendingOrderStore.get(orderId) ?: return
        val item = order.items.getOrNull(index) ?: return
        val labels = mutableListOf<String>()
        val actions = mutableListOf<() -> Unit>()
        if (item.isComplete) {
            labels += "Batalkan centang"
            actions += { updatePendingItem(orderId, index) { it.copy(scanned = 0) } }
        } else {
            labels += "Tandai cocok tanpa scan"
            actions += { checkPendingItemManually(orderId, index) }
        }
        labels += "Pilih produk toko untuk barang ini"
        actions += {
            showReturnProductPicker { p -> updatePendingItem(orderId, index) { it.copy(productId = p.id, unitQty = 1) } }
        }
        labels += "Ubah jumlah"
        actions += {
            askNumber("Jumlah ${item.name}", item.qty, "Isi 0 untuk menghapus barang dari pesanan.") { qty ->
                if (qty <= 0) {
                    val current = pendingOrderStore.get(orderId)
                    if (current != null) {
                        val list = current.items.toMutableList()
                        if (index in list.indices) list.removeAt(index)
                        if (list.isEmpty()) {
                            pendingOrderStore.delete(orderId)
                            LocalBackup.autoBackupAsync(this)
                            pendingOpenOrderId = null
                            refreshPendingIfShown()
                        } else {
                            savePendingItems(orderId, list)
                            refreshPendingIfShown()
                        }
                    }
                } else {
                    val newQty = qty.coerceAtMost(99_999)
                    updatePendingItem(orderId, index) { it.copy(qty = newQty, scanned = it.scanned.coerceAtMost(newQty)) }
                }
            }
        }
        labels += "Hapus dari pesanan"
        actions += {
            val current = pendingOrderStore.get(orderId)
            if (current != null) {
                val list = current.items.toMutableList()
                if (index in list.indices) list.removeAt(index)
                if (list.isEmpty()) {
                    pendingOrderStore.delete(orderId)
                    LocalBackup.autoBackupAsync(this)
                    pendingOpenOrderId = null
                } else {
                    savePendingItems(orderId, list)
                }
                refreshPendingIfShown()
            }
        }
        // Menu tindakan dibuat sebagai tombol agar setiap pilihan memiliki ikon 3D berwarna.
        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(4), dp(18), dp(10))
        }
        var menuDialog: androidx.appcompat.app.AlertDialog? = null
        labels.forEachIndexed { i, label ->
            val actionButton = pendingButton(label, false) {
                menuDialog?.dismiss()
                actions[i]()
            }
            actionButton.gravity = Gravity.START or Gravity.CENTER_VERTICAL
            actionButton.minHeight = dp(52)
            menu.addView(actionButton, LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                if (i > 0) topMargin = dp(5)
            })
        }
        menuDialog = MaterialAlertDialogBuilder(this)
            .setTitle(item.name)
            .setView(menu)
            .setNegativeButton("Tutup", null)
            .showWithTopClose()
    }

    /** Barang tanpa barcode: centang manual. Barang harus terhubung ke produk toko agar harganya jelas. */
    private fun checkPendingItemManually(orderId: Long, index: Int) {
        val item = pendingOrderStore.get(orderId)?.items?.getOrNull(index) ?: return
        if (item.isLinked && products.any { it.id == item.productId }) {
            updatePendingItem(orderId, index) { it.copy(scanned = it.qty) }
        } else {
            toast("Pilih produk toko untuk \"${item.name}\" dulu")
            showReturnProductPicker { p ->
                updatePendingItem(orderId, index) { it.copy(productId = p.id, unitQty = 1, scanned = it.qty) }
            }
        }
    }

    // --- Scan barang satu per satu ---

    private fun scanPendingItems(orderId: Long) {
        val order = pendingOrderStore.get(orderId) ?: return
        if (order.items.all { it.isComplete }) {
            toast("Semua barang sudah cocok ✓")
            return
        }
        val left = order.items.count { !it.isComplete }
        startScan("Scan barang pesanan (tersisa $left jenis)") { code -> handlePendingScan(orderId, code) }
    }

    /** Setelah satu barang cocok, kamera dibuka lagi otomatis sampai semua barang dicentang. */
    private fun continuePendingScan(orderId: Long) {
        binding.root.postDelayed({
            if (!isFinishing && !isDestroyed) scanPendingItems(orderId)
        }, 450)
    }

    private fun showPendingScanMessage(orderId: Long, title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Scan lagi") { _, _ -> scanPendingItems(orderId) }
            .setNegativeButton("Selesai", null)
            .show()
    }

    private fun handlePendingScan(orderId: Long, code: String) {
        val order = pendingOrderStore.get(orderId) ?: return
        val product = ProductSearch.findByBarcode(products, code)
        if (product == null) {
            showPendingScanMessage(orderId, "Barcode belum terdaftar", "Barcode $code belum ada di daftar produk, jadi belum bisa dicocokkan dengan bon.")
            return
        }
        val index = PendingMatch.itemIndexFor(order.items, product)
        if (index >= 0) {
            applyPendingScan(orderId, index, product)
            return
        }
        // Nama di bon tidak mirip dengan produk: tanya barang bon yang mana (hanya yang belum terhubung & belum dicentang).
        val open = order.items.withIndex().filter { (_, item) -> !item.isLinked && !item.isComplete }
        if (open.isEmpty()) {
            val already = order.items.any { it.productId == product.id && it.isComplete }
            showPendingScanMessage(
                orderId,
                if (already) "Sudah lengkap" else "Tidak ada di bon",
                if (already) "${product.name} sudah cocok semua jumlahnya."
                else "${product.name} tidak ada di bon pesanan ini."
            )
            return
        }
        val labels = open.map { "${it.value.name} (x${it.value.qty})" } + "Bukan bagian dari pesanan ini"
        MaterialAlertDialogBuilder(this)
            .setTitle("${product.name} sama dengan barang bon yang mana?")
            .setItems(labels.toTypedArray()) { _, which ->
                if (which < open.size) applyPendingScan(orderId, open[which].index, product)
                else scanPendingItems(orderId)
            }
            .setNegativeButton("Selesai", null)
            .show()
    }

    private fun applyPendingScan(orderId: Long, index: Int, product: Product) {
        val order = pendingOrderStore.get(orderId) ?: return
        val list = order.items.toMutableList()
        val current = list.getOrNull(index) ?: return
        val next = current.copy(productId = product.id, unitQty = 1, scanned = (current.scanned + 1).coerceAtMost(current.qty))
        list[index] = next
        savePendingItems(orderId, list)
        refreshPendingIfShown()
        if (list.all { it.isComplete }) {
            Snackbar.make(binding.root, "✓ Semua barang cocok. Siap dimasukkan ke transaksi.", Snackbar.LENGTH_INDEFINITE)
                .setAction("Masukkan") { confirmMovePendingToCart(orderId) }
                .show()
        } else {
            toast("✓ ${product.name} (${next.scanned}/${next.qty})")
            continuePendingScan(orderId)
        }
    }

    // --- Masukkan ke transaksi ---

    private fun confirmMovePendingToCart(orderId: Long) {
        val order = pendingOrderStore.get(orderId) ?: return
        val ready = order.items.count { it.isComplete && it.isLinked }
        val rest = order.items.size - ready
        if (ready == 0) {
            toast("Belum ada barang yang dicentang")
            return
        }
        if (rest == 0) {
            movePendingToCart(orderId)
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Masih ada barang belum cocok")
            .setMessage("$ready barang sudah dicentang, $rest belum.\n\nMasukkan yang sudah dicentang saja ke transaksi? Sisanya tetap tersimpan di pesanan.")
            .setPositiveButton("Masukkan yang dicentang") { _, _ -> movePendingToCart(orderId) }
            .setNegativeButton("Batal", null)
            .show()
    }

    /**
     * Pelanggan pesanan otomatis terpilih di Transaksi. Bila keranjang sudah berisi dan sudah punya
     * pelanggan lain, pelanggan itu tidak diganti (hanya diberi tahu).
     */
    private fun selectPendingCustomer(order: PendingOrder, cartWasEmpty: Boolean) {
        val name = order.customer.trim()
        if (name.isEmpty()) return
        if (cartWasEmpty || currentCustomer == null) {
            ensureCustomerRegistered(name)
            customers.firstOrNull { it.name.trim().equals(name, ignoreCase = true) }?.let { setCurrentCustomer(it) }
        } else if (currentCustomer?.name?.trim()?.equals(name, true) != true) {
            toast("Pelanggan transaksi tetap ${currentCustomer?.name.orEmpty()}")
        }
    }

    /**
     * Tombol "Masuk ke transaksi" di pesanan yang sudah dimasukkan: membuka halaman Transaksi.
     * Barang yang belum ada di keranjang (mis. keranjang sudah dikosongkan) ditambahkan lagi,
     * barang yang sudah ada tidak digandakan.
     */
    private fun openDonePendingInTransaction(orderId: Long) {
        val order = pendingOrderStore.get(orderId) ?: return
        val cartWasEmpty = items.isEmpty()
        var added = 0
        var found = 0
        order.items.forEach { pending ->
            val product = products.firstOrNull { it.id == pending.productId && pending.productId > 0L } ?: return@forEach
            found++
            val units = product.sellUnits()
            val unit = units.firstOrNull { it.unitQty == pending.unitQty } ?: units[0]
            val inCart = items.filter { it.productId == product.id && it.unitQty == unit.unitQty }.sumOf { it.qty }
            val need = pending.qty - inCart
            if (need > 0) {
                val unitPrice = product.priceForUnit(unit.unitQty, unit.price)
                CartOps.add(items, unit.cartName(product), unitPrice, need, unit.cost, product.id, unit.unitQty)
                announceCartAddition(unit.cartName(product), need, unitPrice)
                added++
            }
        }
        if (found == 0) {
            showError("Produk untuk pesanan ini tidak ditemukan lagi di daftar produk.")
            return
        }
        selectPendingCustomer(order, cartWasEmpty)
        renderItems()
        toast(if (added > 0) "$added jenis barang ditambahkan ke transaksi" else "Barang pesanan sudah ada di transaksi")
        openPage(Page.RECEIPT)
    }

    private fun movePendingToCart(orderId: Long) {
        val order = pendingOrderStore.get(orderId) ?: return
        val cartWasEmpty = items.isEmpty()
        val moved = mutableListOf<PendingItem>()
        val kept = mutableListOf<PendingItem>()
        order.items.forEach { pending ->
            val product = if (pending.isComplete && pending.isLinked) products.firstOrNull { it.id == pending.productId } else null
            if (product == null) {
                kept += pending
                return@forEach
            }
            val units = product.sellUnits()
            val unit = units.firstOrNull { it.unitQty == pending.unitQty } ?: units[0]
            val unitPrice = product.priceForUnit(unit.unitQty, unit.price)
            CartOps.add(items, unit.cartName(product), unitPrice, pending.qty, unit.cost, product.id, unit.unitQty)
            announceCartAddition(unit.cartName(product), pending.qty, unitPrice)
            moved += pending
        }
        if (moved.isEmpty()) {
            showError("Produk untuk barang yang dicentang tidak ditemukan lagi di daftar produk.")
            return
        }
        if (kept.isEmpty()) {
            pendingOrderStore.markDone(orderId, System.currentTimeMillis())
            pendingSalePrepaid = order.paid
        } else {
            pendingOrderStore.replaceItems(orderId, kept)
            pendingSalePrepaid = 0L
            if (order.paid > 0L) toast("DP tetap tercatat pada pesanan; alokasikan saat seluruh barang dimasukkan ke transaksi.")
        }
        LocalBackup.autoBackupAsync(this)
        pendingOpenOrderId = null
        // Pelanggan pesanan otomatis terpilih di Transaksi (tidak perlu memilih ulang).
        // Bila keranjang sudah berisi dan sudah punya pelanggan lain, pelanggan itu tidak diganti.
        selectPendingCustomer(order, cartWasEmpty)
        renderItems()
        toast("${moved.size} barang dimasukkan ke transaksi" + if (kept.isNotEmpty()) " (${kept.size} belum cocok tetap di pesanan)" else "")
        openPage(Page.RECEIPT)
    }

    // ---------- Modal kas harian (uang recehan untuk kembalian) ----------

    private fun todayKey(time: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(time))

    /**
     * Data Riwayat/rekap: transaksi cicilan diperluas dengan baris angsuran untuk rincian arus kas.
     * SalesRecap menghitung omzet, modal, dan keuntungan penuh pada tanggal transaksi barang;
     * baris angsuran tidak dihitung ulang sebagai penjualan. Panggil dari thread latar.
     */
    private fun salesLedger(): List<Sale> = CreditSales.expand(saleStore.all(), debtStore.all())

    /**
     * Pengeluaran yang memengaruhi uang di laci. "Pembelian stok" dikecualikan: itu modal usaha milik
     * pemilik toko dan sudah tercatat di Pengeluaran toko, bukan dari uang kembalian di laci kasir.
     */
    private fun drawerExpenses(from: Long, to: Long): List<Expense> =
        expenseStore.all().filter { it.time >= from && it.time < to && it.category != "Pembelian stok" }

    /** Uang tunai yang masuk/keluar laci hari ini (penjualan tunai, cicilan diterima, pengeluaran). */
    private fun todayCashSummary(): CashSummary {
        val p = Periods.of(PeriodKind.TODAY, System.currentTimeMillis(), TimeZone.getDefault())
        val sales = saleStore.all().filter { it.time >= p.from && it.time < p.to }
        val spent = drawerExpenses(p.from, p.to).map { it.amount }
        val otherCashIn = cashInMovementStore.all().filter { it.time >= p.from && it.time < p.to }.sumOf { it.amount }
        return CashCalc.summarize(sales, debtStore.all(), spent, p.from, p.to, otherCashIn)
    }

    /** Kas kasir real-time di kartu printer Beranda: perkiraan uang di laci (modal + tunai masuk − pengeluaran). */
    private fun refreshHomeCash() {
        if (!::cashFloatStore.isInitialized) return
        lifecycleScope.launch {
            val total = withContext(Dispatchers.IO) {
                runCatching {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                    val opening = cashFloatStore.get(today)?.opening ?: 0L
                    todayCashSummary().expected(opening)
                }.getOrNull()
            } ?: return@launch
            val text = money(total)
            val tv = binding.sectionHome.txtHomeCash
            if (tv.text.toString() != text) tv.text = text
        }
    }

    private var homeChecklistLastRefresh = 0L

    private val homeCashTicker = object : Runnable {
        override fun run() {
            if (binding.scrollHome.isVisible) {
                refreshHomeCash()
                val now = System.currentTimeMillis()
                // Perbarui kartu sesuai jadwal meskipun Beranda dibiarkan terbuka.
                if (now - homeChecklistLastRefresh >= 30_000L) {
                    homeChecklistLastRefresh = now
                    refreshHomeChecklist()
                }
            }
            binding.root.postDelayed(this, 2000L)
        }
    }

    /** Sekali tiap aplikasi dibuka: ingatkan mengisi modal kas bila hari ini belum diisi. */
    private fun maybePromptCashFloat() {
        if (cashPromptChecked) return
        cashPromptChecked = true
        val today = todayKey()
        if (prefs.cashPromptOff || prefs.cashPromptSkipDate == today) return
        if (cashFloatStore.get(today) != null) return
        if (isFinishing || isDestroyed) return
        MaterialAlertDialogBuilder(this)
            .setTitle("Modal kas hari ini")
            .setMessage("Sudah menyiapkan uang recehan untuk kembalian? Catat modal awalnya agar uang di laci bisa dicek saat tutup toko.")
            .setPositiveButton("Isi modal") { _, _ -> showCashFloatDialog() }
            .setNegativeButton("Nanti", null)
            .setNeutralButton("Lewati hari ini") { _, _ -> prefs.cashPromptSkipDate = today }
            .showWithTopClose("Modal kas hari ini", R.drawable.more3d_cash)
    }

    /** Mengisi / mengubah modal awal hari ini: total langsung, atau dibantu hitung per pecahan. */
    private fun showCashFloatDialog() {
        val date = todayKey()
        val existing = cashFloatStore.get(date)
        val saved = CashCalc.parseCounts(existing?.counts.orEmpty())
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(8), dp(22), dp(4)) }
        val total = EditText(this).apply {
            hint = "Total modal (Rp)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        formatRupiahInput(total)
        if (existing != null) total.setText(existing.opening.toString())
        column.addView(total)
        column.addView(TextView(this).apply {
            text = "Bantu hitung per pecahan (boleh dikosongkan)"
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, dp(12), 0, dp(4))
        })
        val fields = linkedMapOf<Long, EditText>()
        fun recompute() {
            val sum = fields.entries.sumOf { (value, field) -> value * (field.text.toString().toIntOrNull() ?: 0) }
            if (sum > 0L) total.setText(sum.toString())
        }
        CashCalc.DENOMINATIONS.forEach { value ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(TextView(this).apply {
                text = "Rp ${ReceiptFormatter.rupiah(value)}" + if (value <= 1_000L) "  (koin)" else ""
                textSize = 15f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            val count = EditText(this).apply {
                hint = "0"; gravity = Gravity.CENTER; setSingleLine(true)
                inputType = InputType.TYPE_CLASS_NUMBER
                filters = arrayOf<InputFilter>(InputFilter.LengthFilter(5))
                saved[value]?.let { setText(it.toString()) }
            }
            count.doAfterTextChanged { recompute() }
            fields[value] = count
            row.addView(count, LinearLayout.LayoutParams(dp(90), ViewGroup.LayoutParams.WRAP_CONTENT))
            row.addView(TextView(this).apply { text = "  lembar/keping"; textSize = 11f; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary)) })
            column.addView(row)
        }
        val note = EditText(this).apply { hint = "Catatan (opsional)"; setSingleLine(true); setText(existing?.note.orEmpty()) }
        column.addView(note, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(10) })
        MaterialAlertDialogBuilder(this)
            .setTitle(if (existing == null) "Modal kas hari ini" else "Ubah modal kas hari ini")
            .setView(ScrollView(this).apply { addView(column) })
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .showWithTopClose(
                if (existing == null) "Modal kas hari ini" else "Ubah modal kas hari ini",
                R.drawable.btn3d_wallet
            ).also { dialog ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                    val amount = parseNumber(total.text?.toString())
                    if (amount == null || amount < 0L) { toast("Isi total modal."); return@setOnClickListener }
                    val counts = fields.mapValues { it.value.text.toString().toIntOrNull() ?: 0 }
                    if (existing != null && existing.opening != amount) {
                        logActivity("Ubah modal kas", "${money(existing.opening)} → ${money(amount)}")
                    }
                    cashFloatStore.saveOpening(date, amount, CashCalc.encodeCounts(counts), note.text?.toString().orEmpty())
                    LocalBackup.autoBackupAsync(this)
                    dialog.dismiss()
                    toast("Modal kas hari ini: ${money(amount)}")
                    if (shownPage == Page.CASH) renderCashPage()
                }
            }
    }

    /** Tutup kas: hitung uang di laci, bandingkan dengan perkiraan aplikasi. */
    private fun showCashCloseDialog() {
        val date = todayKey()
        val day = cashFloatStore.get(date)
        if (day == null) { toast("Isi modal awal hari ini dulu."); return }
        val expected = todayCashSummary().expected(day.opening)
        askLong(
            "Hitung uang di laci",
            "Hitung semua uang di laci sekarang, lalu isi totalnya.\nPerkiraan aplikasi: ${money(expected)}",
            0L, 11, rupiah = true
        ) { actual ->
            cashFloatStore.saveClosing(date, actual, expected, System.currentTimeMillis())
            LocalBackup.autoBackupAsync(this)
            sendClosingReport(day.opening, expected, actual)
            val diff = actual - expected
            val result = when {
                diff == 0L -> "Pas. Uang di laci sama dengan perkiraan."
                diff > 0L -> "Lebih ${money(diff)} dari perkiraan."
                else -> "Kurang ${money(-diff)} dari perkiraan."
            }
            MaterialAlertDialogBuilder(this)
                .setTitle("Hasil hitung kas")
                .setMessage("Uang di laci: ${money(actual)}\nPerkiraan: ${money(expected)}\n\n$result")
                .setPositiveButton("OK", null)
                .showWithTopClose()
            if (shownPage == Page.CASH) renderCashPage()
        }
    }

    private fun showActivityLog() {
        val entries = activityLog.all().take(200)
        val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.US)
        val text = if (entries.isEmpty()) "Belum ada aktivitas tercatat."
        else entries.joinToString("\n\n") { e ->
            "${fmt.format(Date(e.time))} · ${e.who}\n${e.action}" + if (e.detail.isNotBlank()) "\n${e.detail}" else ""
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Catatan aktivitas")
            .setView(ScrollView(this).apply {
                addView(TextView(this@MainActivity).apply {
                    this.text = text
                    textSize = 13f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                    setPadding(dp(22), dp(8), dp(22), dp(8))
                })
            })
            .setPositiveButton("Tutup", null)
            .showWithTopClose()
    }

    /** Setelah laci dihitung: kirim ringkasan hari ini ke Telegram pemilik (bila laporan aktif). */
    private fun sendClosingReport(opening: Long, expected: Long, actual: Long) {
        val tg = TelegramReporter.settings()
        if (!tg.enabled) return
        val tz = TimeZone.getDefault()
        val period = Periods.of(PeriodKind.TODAY, System.currentTimeMillis(), tz)
        val sales = SalesRecap.filter(salesLedger(), period)
        val spent = drawerExpenses(period.from, period.to).sumOf { it.amount }
        val text = TelegramFormat.closing(
            store = prefs.storeName,
            dateTime = nowText(),
            recap = SalesRecap.summarize(sales),
            expenses = spent,
            opening = opening,
            expected = expected,
            actual = actual,
            traffic = TrafficCalc.byHour(sales, tz),
            top = SalesRecap.topProducts(sales, 3),
            methods = PayMethod.breakdown(sales),
            showProfit = tg.showProfit
        )
        TelegramReporter.report(text, sendNow = true)
        toast("Laporan tutup toko dikirim ke Telegram")
    }

    private fun renderCashPage() {
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        val cardColor = ContextCompat.getColor(this, R.color.card)
        val lineColor = ContextCompat.getColor(this, R.color.divider)
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        val soft = ContextCompat.getColor(this, R.color.text_secondary)
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val badColor = ContextCompat.getColor(this, R.color.status_error)
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        val today = todayKey()
        val day = cashFloatStore.get(today)
        val summary = todayCashSummary()

        fun section(title: String): LinearLayout {
            box.addView(TextView(this).apply {
                text = title; textSize = 16f; setTypeface(typeface, Typeface.BOLD); setTextColor(dark)
                setPadding(dp(2), dp(14), 0, dp(6))
            })
            val card = pendingCard(cardColor, lineColor)
            box.addView(card, LinearLayout.LayoutParams(match, wrap))
            return card
        }
        fun line(parent: LinearLayout, label: String, value: String, bold: Boolean = false, color: Int = dark): LinearLayout {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(4), 0, dp(4)) }
            row.addView(TextView(this).apply {
                text = label; textSize = if (bold) 16f else 14f; setTextColor(if (bold) dark else soft)
                if (bold) setTypeface(typeface, Typeface.BOLD)
            }, LinearLayout.LayoutParams(0, wrap, 1f))
            row.addView(TextView(this).apply {
                text = value; textSize = if (bold) 16f else 14f; setTextColor(color)
                if (bold) setTypeface(typeface, Typeface.BOLD)
            })
            parent.addView(row, LinearLayout.LayoutParams(match, wrap))
            return row
        }

        // ----- Modal awal -----
        val dateText = SimpleDateFormat("EEEE, d MMM yyyy", localeId).format(Date())
        val openCard = section("Modal awal · $dateText")
        if (day == null) {
            openCard.addView(TextView(this).apply {
                text = "Belum diisi. Catat uang recehan yang kamu siapkan untuk kembalian hari ini."
                textSize = 14f; setTextColor(soft); setPadding(0, 0, 0, dp(8))
            })
            openCard.addView(pendingButton("Isi modal hari ini", true) { showCashFloatDialog() }, LinearLayout.LayoutParams(match, wrap))
        } else {
            line(openCard, "Modal awal", money(day.opening), bold = true)
            val counts = CashCalc.parseCounts(day.counts)
            if (counts.isNotEmpty()) {
                openCard.addView(TextView(this).apply {
                    text = counts.entries.sortedBy { it.key }.joinToString("  •  ") { "${ReceiptFormatter.rupiah(it.key)} × ${it.value}" }
                    textSize = 12f; setTextColor(soft); setPadding(0, dp(10), 0, dp(4))
                })
            }
            if (day.note.isNotBlank()) openCard.addView(TextView(this).apply { text = "Catatan: ${day.note}"; textSize = 12f; setTextColor(soft) })
            openCard.addView(pendingButton("Ubah modal (PIN pemilik)", false) {
                requireOwnerPin("Mengubah modal kas hanya boleh dengan PIN pemilik toko.", "cash_float") { showCashFloatDialog() }
            }, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
            openCard.addView(pendingButton("Hapus modal hari ini", false) { confirmDeleteCashFloat(day) },
                LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(6) })
        }

        // ----- Perkiraan uang di laci -----
        if (day != null) {
            val expected = summary.expected(day.opening)
            val drawer = section("Perkiraan uang di laci sekarang")
            line(drawer, "Modal awal", money(day.opening))
            line(drawer, "+ Penjualan tunai (${summary.salesCount} transaksi)", money(summary.salesCash))
            if (summary.debtCash > 0L) line(drawer, "+ Cicilan / hutang diterima", money(summary.debtCash))
            if (summary.nonCashSales > 0L) line(drawer, "Transfer / QRIS (tidak masuk laci)", money(summary.nonCashSales))
            if (summary.expenses > 0L) line(drawer, "− Pengeluaran hari ini", money(summary.expenses))
            line(drawer, "Perkiraan di laci", money(expected), bold = true, color = okColor)
            drawer.addView(TextView(this).apply {
                text = "Kembalian sudah dihitung: uang yang masuk laci hanya sebesar belanja. " +
                    "Kembalian yang diberikan hari ini ${money(summary.changeGiven)}."
                textSize = 12f; setTextColor(soft); setPadding(0, dp(6), 0, dp(6))
            })
            if (day.isClosed) {
                val diff = day.difference
                line(drawer, "Hitung terakhir", money(day.closing))
                line(drawer, "Selisih saat dihitung", when {
                    diff == 0L -> "Pas"
                    diff > 0L -> "Lebih ${money(diff)}"
                    else -> "Kurang ${money(-diff)}"
                }, bold = true, color = if (diff == 0L) okColor else badColor)
            }
            drawer.addView(pendingButton(if (day.isClosed) "Hitung ulang uang di laci" else "Hitung uang di laci (tutup kas)", true) {
                showCashCloseDialog()
            }, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
        }

        // ----- Pengingat -----
        val remindCard = section("Pengingat")
        remindCard.addView(com.google.android.material.materialswitch.MaterialSwitch(this).apply {
            text = "Ingatkan isi modal tiap buka aplikasi"; textSize = 14f; setTextColor(dark)
            isChecked = !prefs.cashPromptOff
            setOnCheckedChangeListener { _, on -> prefs.cashPromptOff = !on }
        }, LinearLayout.LayoutParams(match, wrap))

        // ----- Riwayat (semua hari, ketuk untuk lihat detail / hapus) -----
        val history = cashFloatStore.all().filter { it.date != today }.sortedByDescending { it.date }
        if (history.isNotEmpty()) {
            val histCard = section("Riwayat modal kas (${history.size} hari)")
            histCard.addView(TextView(this).apply {
                text = "Ketuk satu hari untuk melihat rincian atau menghapusnya."
                textSize = 12f; setTextColor(soft); setPadding(0, 0, 0, dp(6))
            })
            val parse = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val show = SimpleDateFormat("EEE, d MMM yyyy", localeId)
            history.take(cashHistoryShown).forEach { h ->
                val label = runCatching { show.format(parse.parse(h.date)!!) }.getOrDefault(h.date)
                val row = line(histCard, label, "Modal ${money(h.opening)}  ›")
                val extra = if (h.isClosed) {
                    val diff = h.difference
                    TextView(this).apply {
                        text = "Hitung ${money(h.closing)} · " + when {
                            diff == 0L -> "pas"
                            diff > 0L -> "lebih ${money(diff)}"
                            else -> "kurang ${money(-diff)}"
                        }
                        textSize = 12f; setTextColor(if (diff == 0L) okColor else badColor)
                        setPadding(0, 0, 0, dp(4))
                        setOnClickListener { showCashHistoryDetail(h) }
                    }
                } else null
                row.setOnClickListener { showCashHistoryDetail(h) }
                if (extra != null) histCard.addView(extra)
            }
            if (history.size > cashHistoryShown) {
                histCard.addView(pendingButton("Tampilkan lebih banyak (${history.size - cashHistoryShown} lagi)", false) {
                    cashHistoryShown += 10
                    renderCashPage()
                }, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
            }
            histCard.addView(pendingButton("Hapus semua riwayat (${history.size} hari)", false) {
                confirmDeleteAllCashHistory(history)
            }, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
        }
    }

    /** Jumlah hari riwayat modal kas yang ditampilkan; bertambah saat "Tampilkan lebih banyak". */
    private var cashHistoryShown = 10

    /** Rincian modal kas satu hari: pecahan, catatan, dan hasil hitung saat tutup kas, plus tombol hapus. */
    private fun showCashHistoryDetail(day: CashFloatDay) {
        val parse = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val show = SimpleDateFormat("EEEE, d MMMM yyyy", localeId)
        val dateLabel = runCatching { show.format(parse.parse(day.date)!!) }.getOrDefault(day.date)
        val counts = CashCalc.parseCounts(day.counts)
        val message = buildString {
            append("Modal awal: ${money(day.opening)}")
            if (counts.isNotEmpty()) {
                append("\n\nPecahan:\n")
                append(counts.entries.sortedBy { it.key }.joinToString("\n") { "• ${ReceiptFormatter.rupiah(it.key)} × ${it.value}" })
            }
            if (day.note.isNotBlank()) append("\n\nCatatan: ${day.note}")
            append("\n\n")
            if (day.isClosed) {
                val diff = day.difference
                append("Hitung uang di laci: ${money(day.closing)}")
                append("\nPerkiraan aplikasi: ${money(day.expectedAtClose)}")
                append("\nSelisih: " + when {
                    diff == 0L -> "pas"
                    diff > 0L -> "lebih ${money(diff)}"
                    else -> "kurang ${money(-diff)}"
                })
                if (day.closingTime > 0L) {
                    append("\nDihitung pada: " + SimpleDateFormat("d MMM yyyy HH:mm", localeId).format(Date(day.closingTime)))
                }
            } else {
                append("Uang di laci belum dihitung pada hari itu.")
            }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(dateLabel)
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .setNegativeButton("Hapus") { _, _ -> confirmDeleteCashFloat(day) }
            .show()
    }

    /** Hapus catatan modal kas satu hari (perlu PIN pemilik). Penjualan & pengeluaran tidak berubah. */
    private fun confirmDeleteCashFloat(day: CashFloatDay) {
        val isToday = day.date == todayKey()
        val note = if (isToday) "\n\nPerkiraan uang di laci hari ini hilang sampai modal diisi lagi."
            else "\n\nData penjualan dan pengeluaran tidak ikut terhapus."
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus modal kas?")
            .setMessage("Modal ${money(day.opening)} tanggal ${day.date}" +
                (if (day.isClosed) " beserta hasil hitung lacinya" else "") + " akan dihapus." + note)
            .setPositiveButton("Hapus") { _, _ ->
                requireOwnerPin("Masukkan PIN pemilik toko untuk menghapus riwayat modal kas.", "delete_records") {
                    cashFloatStore.delete(day.date)
                    logActivity("Hapus modal kas", "${day.date} · ${money(day.opening)}")
                    LocalBackup.autoBackupAsync(this)
                    toast("Modal kas dihapus")
                    if (shownPage == Page.CASH) renderCashPage()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** Hapus seluruh riwayat modal kas hari-hari sebelumnya (modal hari ini tidak disentuh). */
    private fun confirmDeleteAllCashHistory(history: List<CashFloatDay>) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus semua riwayat?")
            .setMessage("${history.size} hari riwayat modal kas akan dihapus. Modal hari ini tidak ikut terhapus, dan data penjualan tidak berubah.")
            .setPositiveButton("Hapus semua") { _, _ ->
                requireOwnerPin("Masukkan PIN pemilik toko untuk menghapus semua riwayat modal kas.", "delete_records") {
                    cashFloatStore.deleteMany(history.map { it.date }.toSet())
                    logActivity("Hapus riwayat modal kas", "${history.size} hari")
                    LocalBackup.autoBackupAsync(this)
                    toast("${history.size} hari riwayat dihapus")
                    cashHistoryShown = 10
                    if (shownPage == Page.CASH) renderCashPage()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ---------- Poin & diskon (aturannya dibuat pemilik toko) ----------

    private fun invalidatePointBalances() = pointBalanceCache.clear()

    /** Saldo poin pelanggan, dihitung dari riwayat penjualan + penyesuaian pemilik (disimpan sementara agar cepat). */
    private fun pointBalanceOf(customerId: Long, excludeSaleId: Long = 0L): Int =
        pointBalanceCache.getOrPut(customerId to excludeSaleId) {
            LoyaltyCalc.balance(customerId, saleStore.all(), loyaltyStore.adjustments(), excludeSaleId)
        }

    /** Harga transaksi saat ini: subtotal, diskon, poin yang dipakai, total bayar, dan poin yang akan didapat. */
    private fun currentPricing(): Pricing {
        applyBanding()
        val cu = currentCustomer
        val discount = if (loyalty.discountEnabled) appliedDiscount else null
        val balance = if (cu != null && loyalty.pointsEnabled) pointBalanceOf(cu.id, currentSale?.id ?: 0L) else 0
        val pricing = LoyaltyCalc.price(
            items.sumOf { it.subtotal }, discount, pointsWanted, balance, cu != null, loyalty, ReceiptFormatter::rupiah
        )
        pointsWanted = pricing.pointsUsed
        return pricing
    }

    private fun updateLoyaltyUi(pricing: Pricing) {
        val r = binding.sectionReceipt
        if (!loyalty.discountEnabled) appliedDiscount = null
        val cu = currentCustomer
        val showDiscount = loyalty.discountEnabled
        val showPoints = loyalty.pointsEnabled && cu != null
        r.layoutDiscountPoints.isVisible = showDiscount || showPoints
        r.btnDiscount.isVisible = showDiscount
        r.btnUsePoints.isVisible = showPoints
        r.btnDiscount.text = if (pricing.discount > 0L) "Diskon -Rp ${ReceiptFormatter.rupiah(pricing.discount)}" else "Diskon"
        r.btnUsePoints.text = if (pricing.pointsUsed > 0) "Poin ${pricing.pointsUsed}" else "Pakai poin"
        r.txtPricingDetail.isVisible = pricing.hasAdjustment
        if (pricing.hasAdjustment) {
            r.txtPricingDetail.text = buildString {
                append("Subtotal Rp ${ReceiptFormatter.rupiah(pricing.subtotal)}")
                if (pricing.discount > 0L) {
                    append("\nDiskon")
                    if (pricing.discountLabel.isNotBlank()) append(" (${pricing.discountLabel})")
                    append(": -Rp ${ReceiptFormatter.rupiah(pricing.discount)}")
                }
                if (pricing.pointsUsed > 0) append("\nPoin ${pricing.pointsUsed}: -Rp ${ReceiptFormatter.rupiah(pricing.pointsValue)}")
            }
        }
        val info = when {
            !loyalty.pointsEnabled -> null
            cu == null -> "Pilih pelanggan agar bisa mengumpulkan dan memakai poin."
            else -> {
                val bal = pointBalanceOf(cu.id, currentSale?.id ?: 0L)
                "Saldo poin ${cu.name}: $bal" + if (pricing.pointsEarned > 0) " • dapat +${pricing.pointsEarned} poin dari belanja ini" else ""
            }
        }
        r.txtPointsInfo.isVisible = info != null
        if (info != null) r.txtPointsInfo.text = info
    }

    private fun afterPricingChanged() {
        updateTotals()
        updateSaleStatus()
    }

    private fun askLong(title: String, message: String?, initial: Long, maxDigits: Int, rupiah: Boolean = false, onResult: (Long) -> Unit) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            imeOptions = EditorInfo.IME_ACTION_DONE
            // Mode Rupiah: batas digit diatur oleh format Rp. (titik ribuan ikut dihitung bila memakai filter panjang).
            if (!rupiah) filters = arrayOf<InputFilter>(InputFilter.LengthFilter(maxDigits))
            else formatRupiahInput(this)
            if (initial > 0L) setText(initial.toString())
            selectAll()
        }
        val container = FrameLayout(this).apply {
            setPadding(dp(24), dp(8), dp(24), 0)
            addView(input)
        }
        val builder = MaterialAlertDialogBuilder(this).setTitle(title).setView(container)
        if (message != null) builder.setMessage(message)
        val dialog = builder
            .setPositiveButton("OK") { _, _ ->
                input.text?.toString()?.filter { it.isDigit() }?.toLongOrNull()?.let(onResult)
            }
            .setNegativeButton("Batal", null)
            .create()
        input.setOnEditorActionListener { _, _, _ ->
            dialog.getButton(DialogInterface.BUTTON_POSITIVE)?.performClick()
            true
        }
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        dialog.showWithTopClose()
        input.requestFocus()
    }

    /** Kasir memilih salah satu diskon buatan pemilik. Diskon manual wajib PIN pemilik. */
    private fun showDiscountPicker() {
        val subtotal = items.sumOf { it.subtotal }
        if (subtotal <= 0L) {
            toast("Tambahkan barang dulu.")
            return
        }
        val labels = mutableListOf("Tanpa diskon")
        val actions = mutableListOf<() -> Unit>({ appliedDiscount = null; afterPricingChanged() })
        loyalty.discounts.forEach { d ->
            labels += "${d.label(ReceiptFormatter::rupiah)}  (-Rp ${ReceiptFormatter.rupiah(d.amountOn(subtotal))})"
            actions += { appliedDiscount = d; afterPricingChanged() }
        }
        if (loyalty.allowManualDiscount) {
            labels += "Diskon manual (PIN pemilik)"
            actions += { requireOwnerPin("Diskon manual hanya boleh dengan PIN pemilik toko.", "manual_discount") { showManualDiscount() } }
        }
        if (labels.size == 1) {
            toast("Belum ada pilihan diskon. Pemilik toko bisa menambahkannya di menu Poin & Diskon.")
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih diskon")
            .setItems(labels.toTypedArray()) { _, which -> actions[which]() }
            .setNegativeButton("Batal", null)
            .showWithTopClose()
    }

    private fun showManualDiscount() {
        val subtotal = items.sumOf { it.subtotal }
        MaterialAlertDialogBuilder(this)
            .setTitle("Diskon manual")
            .setItems(arrayOf("Persen (%)", "Rupiah (Rp)")) { _, which ->
                if (which == 0) {
                    askLong("Diskon manual (%)", "Isi 1 sampai 100.", 0L, 3) { v ->
                        if (v in 1L..100L) { appliedDiscount = Discount(0L, "Diskon manual", DiscountType.PERCENT, v); afterPricingChanged() }
                        else toast("Isi antara 1 dan 100.")
                    }
                } else {
                    askLong("Diskon manual (Rp)", "Paling banyak Rp ${ReceiptFormatter.rupiah(subtotal)} (total belanja).", 0L, 9) { v ->
                        if (v in 1L..subtotal) { appliedDiscount = Discount(0L, "Diskon manual", DiscountType.NOMINAL, v); afterPricingChanged() }
                        else toast("Diskon tidak boleh 0 atau lebih dari total belanja.")
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .showWithTopClose()
    }

    private fun showUsePointsDialog() {
        val cu = currentCustomer ?: return
        val subtotal = items.sumOf { it.subtotal }
        if (subtotal <= 0L) {
            toast("Tambahkan barang dulu.")
            return
        }
        val balance = pointBalanceOf(cu.id, currentSale?.id ?: 0L)
        val afterDiscount = subtotal - (if (loyalty.discountEnabled) appliedDiscount?.amountOn(subtotal) ?: 0L else 0L)
        val usable = LoyaltyCalc.maxUsable(balance, afterDiscount, loyalty)
        if (usable <= 0) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Poin belum bisa dipakai")
                .setMessage(
                    "Saldo poin ${cu.name}: $balance.\n\n" +
                        "Poin bisa dipakai bila minimal ${loyalty.minRedeem} poin, dan paling banyak membayar " +
                        "${loyalty.maxRedeemPercent}% dari belanja. 1 poin = Rp ${ReceiptFormatter.rupiah(loyalty.pointValue)}."
                )
                .setPositiveButton("OK", null)
                .showWithTopClose()
            return
        }
        val labels = mutableListOf(
            "Pakai $usable poin (-Rp ${ReceiptFormatter.rupiah(usable * loyalty.pointValue)})",
            "Jumlah poin lain…"
        )
        val actions = mutableListOf<() -> Unit>(
            { pointsWanted = usable; afterPricingChanged() },
            {
                askLong(
                    "Jumlah poin", "Saldo $balance poin. Boleh dipakai ${loyalty.minRedeem} sampai $usable poin.",
                    pointsWanted.toLong(), 7
                ) { v ->
                    if (v < loyalty.minRedeem || v > usable) toast("Isi antara ${loyalty.minRedeem} dan $usable poin.")
                    else { pointsWanted = v.toInt(); afterPricingChanged() }
                }
            }
        )
        if (pointsWanted > 0) {
            labels += "Tidak pakai poin"
            actions += { pointsWanted = 0; afterPricingChanged() }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Pakai poin ${cu.name} (saldo $balance)")
            .setItems(labels.toTypedArray()) { _, which -> actions[which]() }
            .setNegativeButton("Batal", null)
            .showWithTopClose()
    }

    // --- Halaman pengaturan (hanya terbuka dengan PIN pemilik) ---

    private fun saveLoyalty(newSettings: LoyaltySettings) {
        loyaltyStore.save(newSettings)
        loyalty = newSettings
        if (!loyalty.discountEnabled) appliedDiscount = null
        if (!loyalty.pointsEnabled) pointsWanted = 0
        invalidatePointBalances()
        LocalBackup.autoBackupAsync(this)
        if (shownPage == Page.LOYALTY) renderLoyaltyPage()
        updateTotals()
        updateSaleStatus()
    }

    private fun renderLoyaltyPage() {
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        val cardColor = ContextCompat.getColor(this, R.color.card)
        val lineColor = ContextCompat.getColor(this, R.color.divider)
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        val soft = ContextCompat.getColor(this, R.color.text_secondary)
        val brand = ContextCompat.getColor(this, R.color.brand)
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        fun rp(v: Long) = ReceiptFormatter.rupiah(v)

        fun section(title: String): LinearLayout {
            box.addView(TextView(this).apply {
                text = title; textSize = 16f; setTypeface(typeface, Typeface.BOLD); setTextColor(dark)
                setPadding(dp(2), dp(16), 0, dp(6))
            })
            val card = pendingCard(cardColor, lineColor)
            box.addView(card, LinearLayout.LayoutParams(match, wrap))
            return card
        }
        fun note(parent: LinearLayout, text: String) = parent.addView(TextView(this).apply {
            this.text = text; textSize = 13f; setTextColor(soft); setPadding(0, dp(4), 0, dp(4))
        })
        fun toggle(parent: LinearLayout, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
            parent.addView(com.google.android.material.materialswitch.MaterialSwitch(this).apply {
                text = label; textSize = 15f; setTextColor(dark); isChecked = checked
                setOnCheckedChangeListener { _, value -> onChange(value) }
            }, LinearLayout.LayoutParams(match, wrap))
        }
        fun valueRow(parent: LinearLayout, title: String, value: String, onClick: () -> Unit) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(2), dp(10), dp(2), dp(10)); isClickable = true; isFocusable = true
                setOnClickListener { onClick() }
            }
            row.addView(TextView(this).apply { text = title; textSize = 13f; setTextColor(soft) })
            row.addView(TextView(this).apply { text = "$value  ›"; textSize = 16f; setTypeface(typeface, Typeface.BOLD); setTextColor(brand) })
            parent.addView(row, LinearLayout.LayoutParams(match, wrap))
        }

        // ----- Poin -----
        val pointCard = section("Poin pelanggan")
        toggle(pointCard, "Aktifkan poin", loyalty.pointsEnabled) { saveLoyalty(loyalty.copy(pointsEnabled = it)) }
        if (loyalty.pointsEnabled) {
            valueRow(pointCard, "Dapat 1 poin setiap belanja", "Rp ${rp(loyalty.earnPerPoint)}") {
                askLong("Belanja berapa untuk 1 poin?", "Contoh: 10000 berarti belanja Rp 10.000 dapat 1 poin.", loyalty.earnPerPoint, 9) { v ->
                    if (v >= 1L) saveLoyalty(loyalty.copy(earnPerPoint = v)) else toast("Isi minimal Rp 1.")
                }
            }
            valueRow(pointCard, "Nilai 1 poin saat dipakai", "Rp ${rp(loyalty.pointValue)}") {
                askLong("Nilai 1 poin (Rp)", "Contoh: 100 berarti 50 poin = Rp 5.000.", loyalty.pointValue, 7) { v ->
                    if (v >= 1L) saveLoyalty(loyalty.copy(pointValue = v)) else toast("Isi minimal Rp 1.")
                }
            }
            valueRow(pointCard, "Poin minimal yang boleh dipakai", "${loyalty.minRedeem} poin") {
                askLong("Poin minimal dipakai", null, loyalty.minRedeem.toLong(), 6) { v ->
                    if (v >= 1L) saveLoyalty(loyalty.copy(minRedeem = v.toInt())) else toast("Isi minimal 1.")
                }
            }
            valueRow(pointCard, "Poin paling banyak membayar", "${loyalty.maxRedeemPercent}% dari belanja") {
                askLong("Batas poin (%)", "Isi 1 sampai 100. Contoh: 50 berarti poin hanya boleh membayar setengah belanja.", loyalty.maxRedeemPercent.toLong(), 3) { v ->
                    if (v in 1L..100L) saveLoyalty(loyalty.copy(maxRedeemPercent = v.toInt())) else toast("Isi antara 1 dan 100.")
                }
            }
            note(pointCard, "Poin hanya untuk pelanggan yang dipilih di transaksi. Poin dihitung dari total bayar (setelah diskon dan poin).")
        } else {
            note(pointCard, "Nyalakan agar pelanggan mengumpulkan poin tiap belanja dan bisa menukarnya jadi potongan harga.")
        }

        // ----- Diskon -----
        val discountCard = section("Diskon")
        toggle(discountCard, "Aktifkan diskon", loyalty.discountEnabled) { saveLoyalty(loyalty.copy(discountEnabled = it)) }
        if (loyalty.discountEnabled) {
            toggle(discountCard, "Kasir boleh diskon manual (wajib PIN pemilik)", loyalty.allowManualDiscount) {
                saveLoyalty(loyalty.copy(allowManualDiscount = it))
            }
            if (loyalty.discounts.isEmpty()) note(discountCard, "Belum ada pilihan diskon. Tambahkan, misalnya \"Member 5%\" atau \"Promo Rp 2.000\".")
            loyalty.discounts.forEach { d ->
                valueRow(discountCard, d.name, if (d.type == DiscountType.PERCENT) "${d.value}%" else "Rp ${rp(d.value)}") { showDiscountEditor(d) }
            }
            discountCard.addView(pendingButton("Tambah diskon", true) { showDiscountEditor(null) },
                LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
        } else {
            note(discountCard, "Nyalakan agar kasir bisa memilih diskon yang kamu buat.")
        }

        // ----- Saldo poin pelanggan -----
        if (loyalty.pointsEnabled) {
            val saldoCard = section("Saldo poin pelanggan")
            if (customers.isEmpty()) {
                note(saldoCard, "Belum ada pelanggan.")
            } else {
                note(saldoCard, "Ketuk nama untuk menambah atau mengurangi poin.")
                customers.sortedBy { it.name.lowercase() }.forEach { cu ->
                    valueRow(saldoCard, cu.name, "${pointBalanceOf(cu.id)} poin") { showPointAdjust(cu) }
                }
            }
        }
    }

    private fun showDiscountEditor(existing: Discount?) {
        val pad = dp(24)
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, dp(8), pad, 0) }
        val name = EditText(this).apply {
            hint = "Nama diskon, mis. Member"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            filters = arrayOf<InputFilter>(InputFilter.LengthFilter(30))
            setText(existing?.name.orEmpty())
        }
        val group = android.widget.RadioGroup(this).apply { orientation = LinearLayout.HORIZONTAL }
        val rbPercent = android.widget.RadioButton(this).apply { text = "Persen (%)"; id = View.generateViewId() }
        val rbNominal = android.widget.RadioButton(this).apply { text = "Rupiah (Rp)"; id = View.generateViewId() }
        group.addView(rbPercent); group.addView(rbNominal)
        group.check(if (existing?.type == DiscountType.NOMINAL) rbNominal.id else rbPercent.id)
        val value = EditText(this).apply {
            hint = "Besar diskon"
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf<InputFilter>(InputFilter.LengthFilter(9))
            if (existing != null) setText(existing.value.toString())
        }
        column.addView(name); column.addView(group); column.addView(value)
        val builder = MaterialAlertDialogBuilder(this)
            .setTitle(if (existing == null) "Tambah diskon" else "Ubah diskon")
            .setView(column)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
        if (existing != null) builder.setNeutralButton("Hapus", null)
        val dialog = builder.create()
        dialog.setOnShowListener {
            ButtonIcons.decorateDialog(dialog)
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val label = name.text?.toString()?.trim().orEmpty()
                val amount = value.text?.toString()?.trim()?.toLongOrNull() ?: 0L
                val type = if (group.checkedRadioButtonId == rbNominal.id) DiscountType.NOMINAL else DiscountType.PERCENT
                when {
                    label.isEmpty() -> toast("Isi nama diskon.")
                    type == DiscountType.PERCENT && amount !in 1L..100L -> toast("Persen harus 1 sampai 100.")
                    type == DiscountType.NOMINAL && amount < 1L -> toast("Isi besar diskon.")
                    else -> {
                        val list = loyalty.discounts.toMutableList()
                        if (existing == null) list += Discount(loyaltyStore.nextDiscountId(loyalty), label, type, amount)
                        else {
                            val i = list.indexOfFirst { it.id == existing.id }
                            if (i >= 0) list[i] = existing.copy(name = label, type = type, value = amount)
                        }
                        if (appliedDiscount?.id == existing?.id && existing != null) appliedDiscount = null
                        dialog.dismiss()
                        saveLoyalty(loyalty.copy(discounts = list))
                    }
                }
            }
            if (existing != null) {
                dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
                    dialog.dismiss()
                    if (appliedDiscount?.id == existing.id) appliedDiscount = null
                    saveLoyalty(loyalty.copy(discounts = loyalty.discounts.filter { it.id != existing.id }))
                }
            }
        }
        dialog.showWithTopClose()
    }

    private fun showPointAdjust(cu: Customer) {
        val balance = pointBalanceOf(cu.id)
        MaterialAlertDialogBuilder(this)
            .setTitle("${cu.name} · $balance poin")
            .setItems(arrayOf("Tambah poin", "Kurangi poin")) { _, which ->
                val add = which == 0
                askLong(if (add) "Tambah poin" else "Kurangi poin", if (add) null else "Saldo sekarang $balance poin.", 0L, 7) { v ->
                    val amount = v.toInt()
                    when {
                        amount <= 0 -> toast("Isi jumlah poin.")
                        !add && amount > balance -> toast("Poin tidak cukup. Saldo $balance.")
                        else -> {
                            loyaltyStore.addAdjustment(cu.id, if (add) amount else -amount, "Penyesuaian pemilik")
                            logActivity(if (add) "Tambah poin" else "Kurangi poin", "${cu.name}: $amount poin (saldo sebelumnya $balance)")
                            invalidatePointBalances()
                            LocalBackup.autoBackupAsync(this)
                            toast(if (add) "$amount poin ditambahkan" else "$amount poin dikurangi")
                            renderLoyaltyPage()
                            updateTotals()
                        }
                    }
                }
            }
            .setNegativeButton("Tutup", null)
            .showWithTopClose()
    }

    // ---------- Retur barang (barang reject diambil sales, ditukar belakangan) ----------

    /**
     * Halaman Retur barang. Kartu merah = BELUM DITUKAR (sales belum membawa penggantinya),
     * kartu hijau = SUDAH DITUKAR. Menghapus catatan wajib PIN pemilik toko.
     */
    private fun renderReturnsPage() {
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val badColor = ContextCompat.getColor(this, R.color.status_error)
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        fun rp(value: Long) = "Rp. ${ReceiptFormatter.rupiah(value)}"
        fun outlined(label: String, onClick: () -> Unit) = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = label
            isAllCaps = false
            ButtonIcons.iconFor(label)?.let { ButtonIcons.setIcon(this, it, 20, 6) }
            setOnClickListener { onClick() }
        }

        box.addView(com.google.android.material.button.MaterialButton(this).apply {
            text = "Catat retur baru"
            isAllCaps = false
            ButtonIcons.iconFor(text)?.let { ButtonIcons.setIcon(this, it, 20, 6) }
            setOnClickListener { showAddReturnDialog() }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val all = returnItemStore.all()
        if (all.isEmpty()) {
            box.addView(TextView(this).apply {
                text = "Belum ada catatan retur.\nCatat barang reject yang diambil sales, lalu tandai saat sudah ditukar."
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(0, dp(24), 0, 0)
            })
            return
        }
        val pending = all.filter { !it.isExchanged }
        val done = all.filter { it.isExchanged }
        box.addView(TextView(this).apply {
            if (pending.isEmpty()) {
                text = "✓  Semua produk retur sudah ditukar"
                setTextColor(okColor)
            } else {
                text = "⚠  BELUM DITUKAR: ${pending.size} catatan • total ${rp(pending.sumOf { it.value })}"
                setTextColor(badColor)
            }
            textSize = 15f; setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(12), 0, dp(4))
        })

        (pending + done).forEach { item ->
            val isDone = item.isExchanged
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = GradientDrawable().apply {
                    setColor(ContextCompat.getColor(this@MainActivity, if (isDone) R.color.status_ok_bg else R.color.status_error_bg))
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(1), if (isDone) okColor else badColor)
                }
            }
            card.addView(TextView(this).apply {
                text = (if (isDone) "✓ SUDAH DITUKAR  •  " else "⚠ BELUM DITUKAR  •  ") + item.productName
                textSize = 15f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(if (isDone) okColor else badColor)
            })
            card.addView(TextView(this).apply {
                text = "${item.qty} barang x ${rp(item.unitAmount)} = ${rp(item.value)}"
                textSize = 13f; setTextColor(dark)
            })
            card.addView(TextView(this).apply {
                text = (if (item.salesName.isNotBlank()) "Sales: ${item.salesName}\n" else "") +
                    "Dicatat: ${dateFormat.format(Date(item.time))}" +
                    if (isDone) "\nDitukar: ${dateFormat.format(Date(item.exchangedTime))}" else ""
                textSize = 12f; setTextColor(dark)
            })
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            if (!isDone) {
                actions.addView(outlined("Sudah ditukar") { confirmReturnExchanged(item) },
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            }
            actions.addView(outlined("Hapus") { confirmDeleteReturn(item) },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { if (!isDone) marginStart = dp(8) })
            card.addView(actions, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            box.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
        }
    }

    /** Dialog cari & pilih produk (dengan kolom pencarian). Hasilnya dikirim ke [onPick]. */
    private fun showReturnProductPicker(onPick: (Product) -> Unit) {
        val all = productStore.all()
        if (all.isEmpty()) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Belum ada produk")
                .setMessage("Masukkan dulu produk toko di menu Produk, lalu pilih di sini tanpa mengetik nama barang.")
                .setPositiveButton("Buka Produk") { _, _ -> openPage(Page.PRODUCTS) }
                .setNegativeButton("Nanti", null)
                .show()
            return
        }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        val search = EditText(this).apply {
            hint = "Cari nama produk / barcode"
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine()
            setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_search, 0, 0, 0)
            compoundDrawablePadding = dp(8)
        }
        val empty = TextView(this).apply {
            text = "Produk tidak ditemukan."
            textSize = 13f
            setPadding(0, dp(12), 0, dp(12))
            visibility = View.GONE
        }
        val list = android.widget.ListView(this)
        var shown: List<Product> = emptyList()
        val adapter = object : ArrayAdapter<Product>(this, android.R.layout.simple_list_item_2, android.R.id.text1, mutableListOf()) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)
                val p = getItem(position)
                v.findViewById<TextView>(android.R.id.text1).text = p?.name.orEmpty()
                v.findViewById<TextView>(android.R.id.text2).text = p?.let { "Rp. ${ReceiptFormatter.rupiah(it.price)}" }.orEmpty()
                return v
            }
        }
        list.adapter = adapter
        fun refresh() {
            shown = ProductSearch.filter(all, search.text?.toString().orEmpty())
            adapter.clear(); adapter.addAll(shown)
            empty.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { refresh() }
        })
        refresh()
        box.addView(search)
        box.addView(empty)
        box.addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(320)))

        val dialog = MaterialAlertDialogBuilder(this).setTitle("Pilih produk").setView(box)
            .setNegativeButton("Batal", null).create()
        list.setOnItemClickListener { _, _, position, _ ->
            shown.getOrNull(position)?.let { onPick(it); dialog.dismiss() }
        }
        dialog.show()
    }

    private fun showAddReturnDialog() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(8), dp(24), 0) }
        var picked: Product? = null

        // Nama barang: ketuk untuk memilih dari daftar produk (tanpa mengetik).
        val name = EditText(this).apply {
            hint = "Pilih produk (ketuk untuk mencari)"
            inputType = InputType.TYPE_NULL
            isFocusable = false
            isCursorVisible = false
            setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_search, 0)
        }
        val qty = EditText(this).apply { hint = "Jumlah barang (contoh: 3)"; inputType = InputType.TYPE_CLASS_NUMBER }
        // Nominal per barang diisi otomatis dari harga produk (format Rp. 100.000).
        val amount = EditText(this).apply { hint = "Nominal per barang (otomatis dari produk)"; inputType = InputType.TYPE_CLASS_NUMBER }
        val sales = EditText(this).apply {
            hint = "Nama sales / keterangan (opsional)"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }
        val totalText = TextView(this).apply {
            textSize = 14f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(0, dp(10), 0, 0)
        }
        fun digits(e: EditText) = e.text.toString().filter { it.isDigit() }.toLongOrNull() ?: 0L
        fun updateTotal() { totalText.text = "Total retur: Rp. ${ReceiptFormatter.rupiah(digits(qty) * digits(amount))}" }

        formatRupiahInput(amount, "Rp. ")
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { updateTotal() }
        }
        qty.addTextChangedListener(watcher)
        amount.addTextChangedListener(watcher)

        val openPicker = {
            showReturnProductPicker { p ->
                picked = p
                name.setText(p.name)
                name.error = null
                amount.setText("Rp. ${ReceiptFormatter.rupiah(p.pricePerBase)}")
                if (digits(qty) <= 0L) qty.setText("1")
                qty.requestFocus()
                qty.setSelection(qty.text.length)
                updateTotal()
            }
        }
        name.setOnClickListener { openPicker() }
        updateTotal()
        box.addView(name); box.addView(qty); box.addView(amount); box.addView(sales); box.addView(totalText)

        MaterialAlertDialogBuilder(this).setTitle("Catat retur barang").setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton("Simpan", null).setNegativeButton("Batal", null).showWithTopClose().also { dialog ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                    val itemName = (picked?.name ?: name.text.toString()).trim()
                    val q = digits(qty)
                    val a = amount.text.toString().filter { it.isDigit() }.toLongOrNull()
                    if (itemName.isBlank()) { name.error = "Pilih produk dulu"; return@setOnClickListener }
                    if (q <= 0L || q > Int.MAX_VALUE) { qty.error = "Jumlah tidak valid"; return@setOnClickListener }
                    if (a == null || a <= 0L) { amount.error = "Nominal tidak valid"; return@setOnClickListener }
                    runCatching {
                        returnItemStore.add(itemName, q.toInt(), a, sales.text.toString())
                        LocalBackup.autoBackup(this)
                    }.onSuccess {
                        dialog.dismiss()
                        toast("Retur tersimpan: belum ditukar")
                        renderReturnsPage()
                    }.onFailure { showError("Gagal menyimpan retur: ${it.message}") }
                }
            }
    }

    private fun confirmReturnExchanged(item: ReturnItem) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Tandai sudah ditukar?")
            .setMessage("${item.productName} (${item.qty} barang) sudah diganti oleh sales.\n\nStatus akan berubah menjadi SUDAH DITUKAR.")
            .setPositiveButton("Sudah ditukar") { _, _ ->
                returnItemStore.markExchanged(item.id, System.currentTimeMillis())
                runCatching { LocalBackup.autoBackup(this) }
                toast("Ditandai sudah ditukar")
                renderReturnsPage()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** Hapus catatan retur: konfirmasi dulu, lalu wajib PIN pemilik toko. */
    private fun confirmDeleteReturn(item: ReturnItem) {
        val note = if (item.isExchanged) "Barang ini sudah ditukar."
            else "Barang ini BELUM ditukar. Pastikan memang tidak perlu dilacak lagi."
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus catatan retur?")
            .setMessage("${item.productName} (${item.qty} barang) akan dihapus dari daftar retur.\n\n$note")
            .setPositiveButton("Hapus") { _, _ ->
                requireOwnerPin("Masukkan PIN pemilik toko untuk menghapus catatan retur.", "delete_records") {
                    returnItemStore.delete(item.id)
                    runCatching { LocalBackup.autoBackup(this) }
                    toast("Catatan retur dihapus")
                    renderReturnsPage()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    /**
     * Halaman Peringatan stok (menu bawah "Stok menipis"): produk habis / menipis,
     * lalu produk yang sudah kedaluwarsa dan yang segera kedaluwarsa.
     */
    private fun renderLowStockPage() {
        val box = binding.sectionStockCheck.root as LinearLayout
        box.removeAllViews()
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val badColor = ContextCompat.getColor(this, R.color.status_error)
        val warnColor = ContextCompat.getColor(this, R.color.status_warn)
        val warnBg = ContextCompat.getColor(this, R.color.status_warn_bg)
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        val now = System.currentTimeMillis()
        val low = productStore.all().filter { it.trackStock && it.stock <= StockOps.LOW_STOCK }.sortedBy { it.stock }
        val all = productStore.all()
        val expired = all.filter { ExpiryOps.isExpired(it, now) }.sortedBy { ExpiryOps.daysLeft(it, now) }
        val near = all.filter { ExpiryOps.isNear(it, now) }.sortedBy { ExpiryOps.daysLeft(it, now) }

        fun header(text: String, color: Int) = box.addView(TextView(this).apply {
            this.text = text
            textSize = 15f; setTypeface(typeface, Typeface.BOLD); setTextColor(color)
            setPadding(0, dp(16), 0, dp(4))
        })
        fun card(title: String, detail: String, tint: Int, bg: Int) {
            val c = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = GradientDrawable().apply {
                    setColor(bg)
                    cornerRadius = dp(14).toFloat()
                    setStroke(dp(1), tint)
                }
            }
            c.addView(TextView(this).apply {
                text = title
                textSize = 15f; setTypeface(typeface, Typeface.BOLD); setTextColor(tint)
            })
            c.addView(TextView(this).apply { text = detail; textSize = 13f; setTextColor(dark) })
            box.addView(c, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
        }

        // ---- Stok
        box.addView(TextView(this).apply {
            if (low.isEmpty()) {
                text = "✓  Semua produk punya stok di atas batas minimum (${StockOps.LOW_STOCK})"
                setTextColor(okColor)
            } else {
                text = "⚠  ${low.size} produk habis atau menipis (batas minimum ${StockOps.LOW_STOCK})"
                setTextColor(badColor)
            }
            textSize = 15f; setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(4))
        })
        low.forEach { p ->
            val empty = p.stock <= 0
            card(
                (if (empty) "✗ HABIS  •  " else "⚠ MENIPIS  •  ") + p.name,
                "Sisa stok: ${p.stock}",
                if (empty) badColor else warnColor,
                if (empty) ContextCompat.getColor(this, R.color.status_error_bg) else warnBg
            )
        }

        // ---- Kedaluwarsa
        if (expired.isNotEmpty()) {
            header("✗  SUDAH KEDALUWARSA: ${expired.size} produk", badColor)
            expired.forEach { p ->
                card("✗ KEDALUWARSA  •  ${p.name}",
                    ExpiryOps.label(p, now) + if (p.trackStock) "\nSisa stok: ${p.stock}" else "",
                    badColor, ContextCompat.getColor(this, R.color.status_error_bg))
            }
        }
        if (near.isNotEmpty()) {
            header("⚠  SEGERA KEDALUWARSA (${ExpiryOps.WARN_DAYS} hari): ${near.size} produk", warnColor)
            near.forEach { p ->
                card("⚠ ${p.name}",
                    ExpiryOps.label(p, now) + if (p.trackStock) "\nSisa stok: ${p.stock}" else "",
                    warnColor, warnBg)
            }
        }
        if (expired.isEmpty() && near.isEmpty()) {
            header("✓  Tidak ada produk kedaluwarsa atau segera kedaluwarsa", okColor)
        }

        // ---- Cek harga jual (harga beli naik dari Scan Struk)
        val costUp = all.filter { it.costAlert }.sortedByDescending { costAlertRisk(it) }
        if (costUp.isNotEmpty()) {
            header("💰  CEK HARGA JUAL: ${costUp.size} produk (harga beli naik)", warnColor)
            costUp.forEach { p ->
                val risk = costAlertRisk(p)
                card(
                    (if (risk == 2) "✗ RUGI  •  " else if (risk == 1) "⚠ UNTUNG TIPIS  •  " else "⚠ ") + p.name,
                    costAlertLines(p).joinToString("\n") + "\n(ketuk untuk mengubah harga jual)",
                    if (risk == 2) badColor else warnColor,
                    if (risk == 2) ContextCompat.getColor(this, R.color.status_error_bg) else warnBg
                )
                box.getChildAt(box.childCount - 1).setOnClickListener { showProductDialog(p) }
            }
        }

        // ---- Saran restok (dari kecepatan terjual)
        val restock = RestockAdvisor.suggest(all, saleStore.all(), now)
        if (restock.isNotEmpty()) {
            header("🛒  SARAN RESTOK: ${restock.size} produk", dark)
            restock.forEach { r ->
                card(
                    r.product.name,
                    "Beli ± ${RestockAdvisor.qtyLabel(r)}\n" +
                        "Terjual ± ${"%.1f".format(Locale.US, r.perDay)} per hari, sisa ${r.product.stock}, ${RestockAdvisor.daysLabel(r)}",
                    dark, ContextCompat.getColor(this, R.color.card)
                )
            }
            box.addView(TextView(this).apply {
                text = "Dihitung dari penjualan ${RestockAdvisor.WINDOW_DAYS} hari terakhir, supaya stok cukup ${RestockAdvisor.COVER_DAYS} hari setelah barang datang (± ${RestockAdvisor.LEAD_DAYS} hari)."
                textSize = 12f; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(0, dp(6), 0, 0)
            })
        }

        fun outlined(label: String, onClick: () -> Unit) = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = label
            isAllCaps = false
            setOnClickListener { onClick() }
        }
        box.addView(outlined("Scan stok masuk") { scanForRestock() },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(16) })
        box.addView(outlined("Buka daftar produk") { openPage(Page.PRODUCTS) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
    }

    // ---------- Buat barcode / QR produk sekaligus ----------

    /** Digit cek EAN-13 untuk 12 digit pertama. */
    private fun ean13CheckDigit(first12: String): Int {
        val sum = first12.mapIndexed { i, c -> (c - '0') * (if (i % 2 == 0) 1 else 3) }.sum()
        return (10 - sum % 10) % 10
    }

    /** Kode internal toko 13 digit (awalan 2 = rentang kode dalam toko), dijamin belum dipakai produk lain. */
    private fun nextInternalCode(used: MutableSet<String>): String {
        val sp = getSharedPreferences("batch_code", MODE_PRIVATE)
        var serial = sp.getLong("serial", 0L)
        while (true) {
            serial++
            val first12 = "2" + serial.toString().padStart(11, '0')
            val code = first12 + ean13CheckDigit(first12)
            if (code !in used) {
                used += code
                sp.edit().putLong("serial", serial).apply()
                return code
            }
        }
    }

    /** Membuat gambar kode untuk sebuah produk; barcode yang bukan angka EAN-13 jatuh ke Code 128. */
    private fun codeImageFor(code: String, qr: Boolean): MonoImage {
        val currentPaper = paper
        if (qr) return CodeGenerator.generate(CodeType.QR, code, currentPaper, 55)
        val ean = code.length == 13 && code.all { it.isDigit() }
        return try {
            CodeGenerator.generate(if (ean) CodeType.EAN13 else CodeType.CODE128, code, currentPaper, 85)
        } catch (e: IllegalArgumentException) {
            CodeGenerator.generate(CodeType.CODE128, code, currentPaper, 85)
        }
    }

    /**
     * Pilih banyak produk sekaligus, pilih Barcode atau QR, lalu buat kodenya semua dalam sekali tekan.
     * Produk yang belum punya kode diberi kode baru; hasilnya siap dicetak sekaligus.
     */
    private fun showBatchCodeDialog() {
        if (products.isEmpty()) {
            toast("Belum ada produk. Tambah produk dulu.")
            return
        }
        val primary = ContextCompat.getColor(this, R.color.text_primary)
        val hintColor = ContextCompat.getColor(this, R.color.text_hint)
        val checked = mutableSetOf<Long>()
        var includeExisting = false
        val boxes = mutableMapOf<Long, android.widget.CheckBox>()

        val typeGroup = android.widget.RadioGroup(this).apply { orientation = LinearLayout.HORIZONTAL }
        val radioBarcode = android.widget.RadioButton(this).apply { id = View.generateViewId(); text = "Barcode"; isChecked = true }
        val radioQr = android.widget.RadioButton(this).apply { id = View.generateViewId(); text = "QR code" }
        typeGroup.addView(radioBarcode)
        typeGroup.addView(radioQr, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(24) })

        val existingBox = android.widget.CheckBox(this).apply {
            text = "Tampilkan juga produk yang sudah punya kode (hanya cetak ulang, kode lama tidak diganti)"
            textSize = 13f
        }
        val selectAll = android.widget.CheckBox(this).apply { text = "Pilih semua"; setTypeface(typeface, Typeface.BOLD) }
        val countText = TextView(this).apply { textSize = 12f; setTextColor(hintColor) }
        val copiesInput = EditText(this).apply {
            hint = "Jumlah salinan tiap barcode"
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
            setText("1")
            filters = arrayOf(android.text.InputFilter.LengthFilter(3))
        }
        val copiesRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(this@MainActivity).apply {
                text = "Salinan per produk"
                textSize = 13f
                setTextColor(primary)
            }, LinearLayout.LayoutParams(0, dp(48), 1f))
            addView(copiesInput, LinearLayout.LayoutParams(dp(92), dp(48)))
        }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        var updatingAll = false

        fun visibleProducts() = products.filter { includeExisting || it.barcode.isEmpty() }
            .sortedBy { it.name.lowercase() }

        fun refreshCount() {
            val vis = visibleProducts()
            val withoutCode = vis.count { it.id in checked && it.barcode.isEmpty() }
            val reprint = vis.count { it.id in checked && it.barcode.isNotEmpty() }
            countText.text = "Dipilih ${checked.size} dari ${vis.size} produk" +
                (if (withoutCode > 0) " • $withoutCode dibuatkan kode baru" else "") +
                (if (reprint > 0) " • $reprint cetak ulang" else "")
            updatingAll = true
            selectAll.isChecked = vis.isNotEmpty() && vis.all { it.id in checked }
            updatingAll = false
        }

        fun rebuild() {
            list.removeAllViews()
            boxes.clear()
            val vis = visibleProducts()
            checked.retainAll(vis.map { it.id }.toSet())
            if (vis.isEmpty()) {
                list.addView(TextView(this).apply {
                    text = "Semua produk sudah punya barcode/QR.\nCentang pilihan di atas untuk mencetak ulang."
                    setTextColor(hintColor); setPadding(0, dp(12), 0, dp(12))
                })
            }
            vis.forEach { p ->
                list.addView(android.widget.CheckBox(this).apply {
                    text = p.name + "  •  Rp. ${ReceiptFormatter.rupiah(p.listPrice)}" +
                        if (p.barcode.isNotEmpty()) "\nSudah ada kode: ${p.barcode}" else ""
                    textSize = 14f
                    setTextColor(primary)
                    isChecked = p.id in checked
                    setOnCheckedChangeListener { _, on ->
                        if (on) checked += p.id else checked -= p.id
                        refreshCount()
                    }
                    boxes[p.id] = this
                })
            }
            refreshCount()
        }
        // Semua produk tanpa kode dipilih dari awal.
        checked += products.filter { it.barcode.isEmpty() }.map { it.id }
        existingBox.setOnCheckedChangeListener { _, on ->
            includeExisting = on
            rebuild()
        }
        selectAll.setOnCheckedChangeListener { _, on ->
            if (updatingAll) return@setOnCheckedChangeListener
            val vis = visibleProducts()
            if (on) checked += vis.map { it.id } else checked.removeAll(vis.map { it.id }.toSet())
            rebuild()
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(TextView(this@MainActivity).apply {
                text = "Pilih jenis kode:"
                textSize = 13f; setTextColor(hintColor)
            })
            addView(typeGroup)
            addView(existingBox)
            addView(selectAll)
            addView(copiesRow)
            addView(countText)
            addView(ScrollView(this@MainActivity).apply { addView(list) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (resources.displayMetrics.heightPixels * 0.38f).toInt()))
        }
        rebuild()

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Buat barcode / QR produk")
            .setView(root)
            .setPositiveButton("Buat sekarang", null)
            .setNegativeButton("Batal", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val chosen = products.filter { it.id in checked }.sortedBy { it.name.lowercase() }
                if (chosen.isEmpty()) {
                    toast("Pilih minimal satu produk")
                    return@setOnClickListener
                }
                if (chosen.size > 200) {
                    toast("Maksimal 200 produk sekali buat")
                    return@setOnClickListener
                }
                val copies = copiesInput.text?.toString()?.toIntOrNull() ?: 1
                if (copies !in 1..200 || chosen.size.toLong() * copies > 500L) {
                    copiesInput.error = "1–200 salinan; total maksimal 500 label"
                    copiesInput.requestFocus()
                    toast("Jumlah salinan tidak valid. Total label maksimal 500.")
                    return@setOnClickListener
                }
                val qr = radioQr.isChecked
                val labels = try {
                    generateProductCodes(chosen, qr)
                } catch (e: Exception) {
                    showError("Gagal membuat kode: ${e.message}")
                    return@setOnClickListener
                }
                dialog.dismiss()
                showProductLabelsPreview(labels, qr, copies)
            }
        }
        dialog.show()
    }

    /** Memberi kode baru ke produk yang belum punya, menyimpannya, lalu menyusun label cetak semua produk terpilih. */
    private fun generateProductCodes(chosen: List<Product>, qr: Boolean): List<CodeLabel> {
        val used = products.map { it.barcode }.filter { it.isNotEmpty() }.toMutableSet()
        val labels = mutableListOf<CodeLabel>()
        var created = 0
        chosen.forEach { p ->
            val code = if (p.barcode.isEmpty()) nextInternalCode(used) else p.barcode
            val image = codeImageFor(code, qr)   // dibuat dulu agar produk tidak berubah bila kode gagal dibuat
            if (p.barcode.isEmpty()) {
                productStore.save(p.copy(barcode = code))
                created++
            }
            labels += CodeLabel(p.name, code, image)
        }
        products = productStore.all()
        renderProducts()
        if (created > 0) runCatching { LocalBackup.autoBackup(this) }
        return labels
    }

    /** Pratinjau semua label; satu tombol untuk mencetak semuanya dalam sekali cetak. */
    private fun showProductLabelsPreview(labels: List<CodeLabel>, qr: Boolean, copiesPerProduct: Int = 1) {
        val primary = ContextCompat.getColor(this, R.color.text_primary)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        labels.forEach { label ->
            list.addView(TextView(this).apply {
                text = label.title
                textSize = 14f; setTypeface(typeface, Typeface.BOLD); setTextColor(primary)
                setPadding(0, dp(12), 0, dp(4))
            })
            list.addView(ImageView(this).apply {
                ImageUtils.show(this, label.image)
                adjustViewBounds = true
                setBackgroundColor(0xFFFFFFFF.toInt())
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            })
            list.addView(TextView(this).apply {
                text = label.caption
                textSize = 12f; gravity = Gravity.CENTER
                setTextColor(primary)
            })
            list.addView(com.google.android.material.button.MaterialButton(this).apply {
                text = "Salin kode"
                setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Barcode ${label.title}", label.caption))
                    toast("Kode ${label.caption} disalin")
                }
            }, LinearLayout.LayoutParams(-2, dp(40)).apply { gravity = Gravity.CENTER })
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(TextView(this@MainActivity).apply {
                text = "Kode sudah tersimpan. ${labels.size} produk × $copiesPerProduct salinan = ${labels.size * copiesPerProduct} label."
                textSize = 13f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_hint))
            })
            addView(com.google.android.material.button.MaterialButton(this@MainActivity).apply {
                text = "Salin semua kode"
                setOnClickListener {
                    val allCodes = labels.joinToString("\n") { "${it.title}: ${it.caption}" }
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Daftar barcode produk", allCodes))
                    toast("${labels.size} kode disalin")
                }
            }, LinearLayout.LayoutParams(-1, dp(44)).apply { topMargin = dp(8); bottomMargin = dp(4) })
            addView(ScrollView(this@MainActivity).apply { addView(list) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (resources.displayMetrics.heightPixels * 0.5f).toInt()))
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("${labels.size} ${if (qr) "QR code" else "barcode"} siap cetak")
            .setView(root)
            .setPositiveButton("Cetak semua (${labels.size * copiesPerProduct})") { _, _ ->
                val currentPaper = paper
                val printLabels = buildList {
                    labels.forEach { label -> repeat(copiesPerProduct) { add(label) } }
                }
                printJob("${printLabels.size} label ${if (qr) "QR" else "barcode"}") {
                    PrintJobs.productLabels(printLabels, currentPaper)
                }
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    // ---------- THR ----------

    private fun thrColumn() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), dp(8))
    }

    private fun thrText(value: String, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = 15f
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, dp(8), 0, dp(8))
    }

    private fun thrInput(hintText: String, type: Int = android.text.InputType.TYPE_CLASS_TEXT) =
        android.widget.EditText(this).apply { hint = hintText; inputType = type }

    private fun thrContent(program: com.printerstruk.app.management.ThrProgram) = listOf(
        if (program.amount > 0) "Rp ${ReceiptFormatter.rupiah(program.amount)}" else "",
        program.note
    ).filter { it.isNotBlank() }.joinToString(" + ")

    /** Rekaman milik seorang penerima (cocok id/nama/HP). */
    private fun thrSame(
        r: com.printerstruk.app.management.ThrRecipient,
        p: com.printerstruk.app.management.ThrRecipient
    ): Boolean {
        val sameName = r.name.equals(p.name, ignoreCase = true)
        val samePhone = p.phone.isNotBlank() && r.phone == p.phone
        // Id pelanggan yang dihapus bisa dipakai ulang, jadi nama/HP ikut dicocokkan.
        return if (r.customerId == 0L) sameName && (r.phone.isBlank() || p.phone.isBlank() || samePhone)
        else r.customerId == p.customerId && (sameName || samePhone)
    }

    /** Semua pelanggan, ditambah penerima manual dan pelanggan terhapus yang pernah menerima. */
    private fun thrPeople(saved: List<com.printerstruk.app.management.ThrRecipient>): List<com.printerstruk.app.management.ThrRecipient> {
        val people = customerStore.all().map {
            com.printerstruk.app.management.ThrRecipient(0L, it.id, it.name.trim(), it.phone.trim(), 0L)
        }.toMutableList()
        saved.forEach { r -> if (people.none { thrSame(r, it) }) people.add(r.copy(programId = 0L, givenAt = 0L)) }
        return people.sortedBy { it.name.lowercase() }
    }

    private fun thrIsManual(p: com.printerstruk.app.management.ThrRecipient) = p.customerId == 0L

    /** Ikon ceklis 3D hijau di sisi kanan. */
    private fun thrCheckIcon() = ContextCompat.getDrawable(this, R.drawable.btn3d_check)!!.apply {
        setBounds(0, 0, dp(32), dp(32))
    }

    /** Kotak ceklis dengan tanda di kanan: lingkaran kosong, atau ikon hijau bila dipilih. */
    private fun thrCheckBox() = android.widget.CheckBox(this).apply {
        buttonDrawable = null
        // Tanpa ini efek sentuh bawaan muncul sebagai lingkaran di tengah baris.
        background = null
        val empty = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setStroke(dp(2), ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
        }
        val icon = android.graphics.drawable.StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_checked), thrCheckIcon())
            addState(intArrayOf(), empty)
            setBounds(0, 0, dp(32), dp(32))
        }
        setCompoundDrawablesRelative(null, null, icon, null)
        compoundDrawablePadding = dp(12)
        gravity = Gravity.CENTER_VERTICAL
    }

    /** Ikon 3D untuk tombol-tombol dialog THR. */
    private fun thrIcons(dialog: androidx.appcompat.app.AlertDialog) {
        ButtonIcons.decorateDialog(dialog)
        intArrayOf(
            androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE,
            androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE,
            androidx.appcompat.app.AlertDialog.BUTTON_NEUTRAL
        ).forEach { which ->
            val button = dialog.getButton(which) ?: return@forEach
            val icon = when (button.text.toString()) {
                "Kembali" -> R.drawable.btn3d_back
                "Jenis THR" -> R.drawable.btn3d_category
                "Tambah Manual" -> R.drawable.btn3d_user_add
                else -> return@forEach
            }
            ButtonIcons.setIcon(button, icon, 20, 6)
        }
    }

    private fun thrCloseIcon(description: String, action: () -> Unit) = ImageView(this).apply {
        setImageResource(R.drawable.btn3d_close)
        contentDescription = description
        setPadding(dp(6), dp(6), dp(6), dp(6))
        setOnClickListener { action() }
    }

    /** Menu THR: daftar nama penerima. */
    private fun showThr() {
        val store = com.printerstruk.app.management.ThrStore(this)
        val data = runCatching { store.programs() to store.recipients() }.getOrElse {
            showError("Data THR gagal dibaca.")
            return
        }
        val types = data.first
        val typeIds = types.map { it.id }.toSet()
        val people = thrPeople(data.second)
        val root = thrColumn()
        root.addView(thrText(
            if (types.isEmpty()) "Buat jenis THR dulu lewat tombol Jenis THR."
            else "${types.size} jenis THR. Ketuk nama untuk mencentang THR yang diberikan.", true
        ))
        val search = thrInput("Cari nama atau No. HP")
        root.addView(search)
        var dialog: androidx.appcompat.app.AlertDialog? = null
        val views = people.map { person ->
            val done = data.second.filter { it.programId in typeIds && thrSame(it, person) }
                .map { it.programId }.distinct().size
            // Satu jenis saja sudah cukup untuk dianggap sudah diberikan.
            val status = when {
                types.isEmpty() -> ""
                done == 0 -> "Belum diberikan"
                else -> "Sudah diberikan ($done jenis)"
            }
            thrText(person.name + (if (thrIsManual(person)) " (manual)" else "") + "\n" + status).also { view ->
                view.gravity = Gravity.CENTER_VERTICAL
                view.compoundDrawablePadding = dp(12)
                if (done > 0) view.setCompoundDrawablesRelative(null, null, thrCheckIcon(), null)
                view.setOnClickListener {
                    if (types.isEmpty()) toast("Buat jenis THR dulu.")
                    else {
                        dialog?.dismiss()
                        showThrPerson(store, person)
                    }
                }
                root.addView(view, LinearLayout.LayoutParams(-1, -2))
            }
        }
        if (people.isEmpty()) root.addView(thrText("Belum ada pelanggan. Ketuk Tambah Manual."))
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val q = s.toString().trim()
                views.forEachIndexed { i, view ->
                    view.isVisible = people[i].name.contains(q, ignoreCase = true) || people[i].phone.contains(q)
                }
            }
        })
        dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setCustomTitle(LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(24), dp(16), dp(12), dp(4))
                addView(thrText("THR", true).apply { textSize = 20f }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(thrCloseIcon("Tutup") { dialog?.dismiss() }, LinearLayout.LayoutParams(dp(44), dp(44)))
            })
            .setView(ScrollView(this).apply { addView(root) })
            .setNeutralButton("Jenis THR") { _, _ -> showThrTypes(store) }
            .setPositiveButton("Tambah Manual") { _, _ -> showThrManual(store, people) }
            .show().also { thrIcons(it) }
    }

    /** Ceklis jenis THR untuk satu penerima. */
    private fun showThrPerson(
        store: com.printerstruk.app.management.ThrStore,
        person: com.printerstruk.app.management.ThrRecipient
    ) {
        val data = runCatching { store.programs() to store.recipients() }.getOrElse {
            showError("Data THR gagal dibaca.")
            return
        }
        val types = data.first
        val date = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale("id", "ID"))
        val old = types.map { type -> data.second.firstOrNull { it.programId == type.id && thrSame(it, person) }?.givenAt ?: 0L }
        val root = thrColumn()
        val all = thrCheckBox().apply { text = "Pilih semua" }
        root.addView(all, LinearLayout.LayoutParams(-1, -2))
        val boxes = types.mapIndexed { i, type ->
            thrCheckBox().apply {
                text = type.title + "\n" + thrContent(type) +
                    if (old[i] > 0) "\nDiberikan ${date.format(java.util.Date(old[i]))}" else ""
                isChecked = old[i] > 0
                setPadding(0, dp(8), 0, dp(8))
                root.addView(this, LinearLayout.LayoutParams(-1, -2))
            }
        }
        all.isChecked = boxes.all { it.isChecked }
        all.setOnClickListener { boxes.forEach { it.isChecked = all.isChecked } }
        boxes.forEach { box -> box.setOnClickListener { all.isChecked = boxes.all { it.isChecked } } }
        var dialog: androidx.appcompat.app.AlertDialog? = null
        val title = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(16), dp(12), dp(4))
            addView(thrText(person.name, true).apply { textSize = 20f }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(thrCloseIcon("Kembali") {
                dialog?.dismiss()
                showThr()
            }, LinearLayout.LayoutParams(dp(44), dp(44)))
        }
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
            .setCustomTitle(title)
            .setView(ScrollView(this).apply { addView(root) })
            .setPositiveButton("Simpan") { _, _ ->
                runCatching {
                    val ids = types.map { it.id }.toSet()
                    val list = store.recipients().filterNot { it.programId in ids && thrSame(it, person) }.toMutableList()
                    // Penanda agar penerima manual tetap ada walau belum ada yang dicentang.
                    if (thrIsManual(person) && list.none { it.programId == 0L && thrSame(it, person) }) list.add(person)
                    val now = System.currentTimeMillis()
                    boxes.forEachIndexed { i, box ->
                        if (box.isChecked) list.add(person.copy(programId = types[i].id, givenAt = if (old[i] > 0) old[i] else now))
                    }
                    store.saveRecipients(list)
                }.onSuccess { toast("THR ${person.name} disimpan.") }
                    .onFailure { showError("THR gagal disimpan.") }
                showThr()
            }
        // Pelanggan yang sudah diberikan: catatan THR-nya bisa dihapus manual, data pelanggan tetap ada.
        if (!thrIsManual(person) && old.any { it > 0 }) builder.setNeutralButton("Hapus") { _, _ ->
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setMessage("Hapus catatan THR ${person.name}? Statusnya kembali menjadi belum diberikan.")
                .setNegativeButton("Batal") { _, _ -> showThrPerson(store, person) }
                .setPositiveButton("Hapus") { _, _ ->
                    runCatching { store.saveRecipients(store.recipients().filterNot { thrSame(it, person) }) }
                        .onSuccess { toast("Catatan THR ${person.name} dihapus.") }
                        .onFailure { showError("Catatan THR gagal dihapus.") }
                    showThr()
                }
                .show().also { thrIcons(it) }
        }
        if (thrIsManual(person)) builder.setNeutralButton("Hapus") { _, _ ->
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setMessage("Hapus ${person.name} beserta ceklis THR-nya?")
                .setNegativeButton("Batal") { _, _ -> showThrPerson(store, person) }
                .setPositiveButton("Hapus") { _, _ ->
                    runCatching { store.saveRecipients(store.recipients().filterNot { thrSame(it, person) }) }
                        .onFailure { showError("Nama gagal dihapus.") }
                    showThr()
                }
                .show().also { thrIcons(it) }
        }
        dialog = builder.show().also { thrIcons(it) }
    }

    /** Daftar jenis THR yang dibuat pemilik toko. */
    private fun showThrTypes(store: com.printerstruk.app.management.ThrStore) {
        val data = runCatching { store.programs() to store.recipients() }.getOrElse {
            showError("Data THR gagal dibaca.")
            return
        }
        val people = thrPeople(data.second)
        val root = thrColumn()
        root.addView(thrText(if (data.first.isEmpty()) "Belum ada jenis THR." else "Ketuk jenis THR untuk menghapus."))
        var dialog: androidx.appcompat.app.AlertDialog? = null
        data.first.forEach { type ->
            val done = people.count { p -> data.second.any { it.programId == type.id && thrSame(it, p) } }
            root.addView(thrText("${type.title}\n${thrContent(type)}\nSudah $done  •  Belum ${people.size - done}", true).apply {
                setOnClickListener {
                    dialog?.dismiss()
                    androidx.appcompat.app.AlertDialog.Builder(this@MainActivity)
                        .setMessage("Hapus ${type.title} beserta seluruh ceklisnya?")
                        .setNegativeButton("Batal") { _, _ -> showThrTypes(store) }
                        .setPositiveButton("Hapus") { _, _ ->
                            runCatching {
                                store.savePrograms(store.programs().filterNot { it.id == type.id })
                                store.saveRecipients(store.recipients().filterNot { it.programId == type.id })
                            }.onFailure { showError("Jenis THR gagal dihapus.") }
                            showThrTypes(store)
                        }
                        .show().also { thrIcons(it) }
                }
            })
        }
        dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Jenis THR")
            .setView(ScrollView(this).apply { addView(root) })
            .setNegativeButton("Kembali") { _, _ -> showThr() }
            .setPositiveButton("Tambah Jenis THR") { _, _ -> showThrForm(store) }
            .show().also { thrIcons(it) }
    }

    /** Penerima yang belum ada di data pelanggan. */
    private fun showThrManual(
        store: com.printerstruk.app.management.ThrStore,
        people: List<com.printerstruk.app.management.ThrRecipient>
    ) {
        val root = thrColumn()
        val name = thrInput("Nama penerima", android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        val phone = thrInput("No. HP (opsional)", android.text.InputType.TYPE_CLASS_PHONE)
        root.addView(name)
        root.addView(phone)
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Tambah penerima manual")
            .setView(root)
            .setNegativeButton("Batal") { _, _ -> showThr() }
            .setPositiveButton("Simpan") { _, _ ->
                val person = com.printerstruk.app.management.ThrRecipient(
                    0L, 0L, name.text.toString().trim(), phone.text.toString().trim(), 0L
                )
                when {
                    person.name.isEmpty() -> toast("Nama penerima belum diisi.")
                    people.any {
                        it.name.equals(person.name, ignoreCase = true) &&
                            (it.phone == person.phone || it.phone.isBlank() || person.phone.isBlank())
                    } ->
                        toast("${person.name} sudah ada di daftar.")
                    else -> runCatching { store.saveRecipients(store.recipients() + person) }
                        .onFailure { showError("Penerima gagal disimpan.") }
                }
                showThr()
            }
            .show().also { thrIcons(it) }
    }

    /** Input jenis THR beserta isinya, jumlah keterangan tidak dibatasi. */
    private fun showThrForm(store: com.printerstruk.app.management.ThrStore) {
        val root = thrColumn()
        val types = listOf("Uang Tunai", "Sembako", "Parsel", "Voucher Belanja", "Pakaian", "Lainnya")
        val spinner = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, types)
        }
        val other = thrInput("Tulis jenis THR (jika Lainnya)")
        val details = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val inputs = mutableListOf<android.widget.EditText>()
        fun hintFor(): String = when (types[spinner.selectedItemPosition]) {
            "Uang Tunai" -> "Keterangan uang"
            "Sembako" -> "Isi sembako"
            "Parsel" -> "Isi parsel"
            "Voucher Belanja" -> "Keterangan voucher"
            "Pakaian" -> "Jenis pakaian"
            else -> "Keterangan"
        }
        fun addDetail() {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val input = thrInput(hintFor())
            row.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(thrCloseIcon("Hapus keterangan") {
                inputs.remove(input)
                details.removeView(row)
            }, LinearLayout.LayoutParams(dp(40), dp(40)))
            inputs.add(input)
            details.addView(row)
        }
        val addButton = com.google.android.material.button.MaterialButton(this).apply {
            text = "Tambah Keterangan"
            ButtonIcons.setIcon(this, R.drawable.btn3d_plus, 22)
            setOnClickListener {
                addDetail()
                inputs.last().requestFocus()
            }
        }
        listOf(thrText("Jenis THR", true), spinner, other, details, addButton).forEach { root.addView(it) }
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                other.isVisible = types[position] == "Lainnya"
                inputs.forEach { it.hint = hintFor() }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Tambah Jenis THR")
            .setView(ScrollView(this).apply { addView(root) })
            .setNegativeButton("Batal") { _, _ -> showThrTypes(store) }
            .setPositiveButton("Simpan", null)
            .create()
        dialog.setOnShowListener {
            thrIcons(dialog)
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val selected = types[spinner.selectedItemPosition]
                val type = if (selected == "Lainnya") other.text.toString().trim() else selected
                val detail = inputs.map { it.text.toString().trim() }.filter { it.isNotEmpty() }.joinToString(", ")
                if (type.isEmpty()) return@setOnClickListener toast("Isi jenis THR.")
                val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                runCatching {
                    val all = store.programs()
                    // Jenis yang sama boleh dibuat berkali-kali; diberi nomor agar bisa dibedakan.
                    var title = "$type $year"
                    var number = 2
                    while (all.any { it.title.equals(title, ignoreCase = true) }) title = "$type $year (${number++})"
                    store.savePrograms(all + com.printerstruk.app.management.ThrProgram(System.currentTimeMillis(), title, 0L, detail))
                }.onSuccess {
                    dialog.dismiss()
                    showThrTypes(store)
                }.onFailure { showError("Jenis THR gagal disimpan.") }
            }
        }
        dialog.show()
    }

    private fun showExpenses() {
        val list = expenseStore.all().sortedByDescending { it.time }
        val total = list.sumOf { it.amount }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }
        val summary = TextView(this).apply {
            text = "TOTAL PENGELUARAN\nRp ${ReceiptFormatter.rupiah(total)}\n${list.size} transaksi tercatat"
            textSize = 16f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setTypeface(typeface, Typeface.BOLD)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                setColor(ContextCompat.getColor(this@MainActivity, R.color.card))
                cornerRadius = dp(14).toFloat()
            }
        }
        root.addView(summary, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        val scroll = ScrollView(this)
        val entries = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        if (list.isEmpty()) {
            entries.addView(TextView(this).apply {
                text = "Belum ada pengeluaran yang tercatat."
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(dp(8), dp(18), dp(8), dp(18))
            })
        } else {
            list.take(100).forEachIndexed { index, expense ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                    background = GradientDrawable().apply {
                        setColor(ContextCompat.getColor(this@MainActivity, R.color.card))
                        cornerRadius = dp(12).toFloat()
                        setStroke(dp(1), ContextCompat.getColor(this@MainActivity, R.color.divider))
                    }
                }
                val top = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                top.addView(TextView(this).apply {
                    text = expense.category
                    textSize = 14f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                }, LinearLayout.LayoutParams(0, -2, 1f))
                top.addView(TextView(this).apply {
                    text = "Rp ${ReceiptFormatter.rupiah(expense.amount)}"
                    textSize = 14f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.brand))
                })
                card.addView(top)
                val date = SimpleDateFormat("EEEE, dd MMM yyyy • HH:mm", Locale("id", "ID")).format(Date(expense.time))
                card.addView(TextView(this).apply {
                    text = date
                    textSize = 11f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                    setPadding(0, dp(5), 0, dp(5))
                })
                if (expense.note.isNotBlank()) {
                    val noteParts = expense.note.split(" • ").filter { it.isNotBlank() }
                    val detailPart = noteParts.firstOrNull { it.startsWith("RINCIAN:") }
                    noteParts.filterNot { it.startsWith("RINCIAN:") }.forEach { item ->
                        card.addView(TextView(this).apply {
                            text = item
                            textSize = 12f
                            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                            setPadding(0, dp(2), 0, 0)
                        })
                    }
                    if (detailPart != null) {
                        val divider = View(this).apply {
                            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.divider))
                        }
                        card.addView(divider, LinearLayout.LayoutParams(-1, dp(1)).apply {
                            topMargin = dp(8); bottomMargin = dp(6)
                        })
                        card.addView(TextView(this).apply {
                            text = "Rincian barang"
                            textSize = 11f
                            setTypeface(typeface, Typeface.BOLD)
                            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                        })
                        detailPart.removePrefix("RINCIAN:").split(" ; ").filter { it.isNotBlank() }.forEach { item ->
                            card.addView(TextView(this).apply {
                                // Catatan lama menulis "satuan"; tampilkan sesuai jenis toko (Renceng untuk grosir).
                                text = "– " + StoreType.localize(item.replace(Regex("= (\\d+) satuan"), "= $1 ${StoreType.baseWord}"))
                                textSize = 12f
                                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                                setPadding(0, dp(3), 0, 0)
                            })
                        }
                    }
                }
                entries.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(9)
                })
            }
            if (list.size > 100) entries.addView(TextView(this).apply {
                text = "Menampilkan 100 transaksi terbaru dari ${list.size} transaksi."
                textSize = 11f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            })
        }
        scroll.addView(entries)
        root.addView(scroll, LinearLayout.LayoutParams(-1, dp(420)))
        MaterialAlertDialogBuilder(this)
            .setTitle("Pengeluaran toko")
            .setView(root)
            .setPositiveButton("Tambah pengeluaran") { _, _ -> addExpenseDialog() }
            // Samakan dengan dialog lain: tombol Tutup footer diganti ikon X 3D di kanan atas.
            .setNegativeButton("Tutup", null)
            .showWithTopClose()
    }

    private fun addExpenseDialog() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(8), dp(24), 0) }
        val category = EditText(this).apply { hint = "Kategori (contoh: Listrik)" }
        val note = EditText(this).apply { hint = "Keterangan (opsional)" }
        val amount = EditText(this).apply { hint = "Nominal pengeluaran"; inputType = InputType.TYPE_CLASS_NUMBER }
        formatRupiahInput(amount)
        box.addView(category); box.addView(note); box.addView(amount)
        MaterialAlertDialogBuilder(this).setTitle("Tambah pengeluaran").setView(box)
            .setPositiveButton("Simpan", null).setNegativeButton("Batal", null).showWithTopClose().also { dialog ->
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                    val cat = category.text.toString().trim(); val value = amount.text.toString().filter { it.isDigit() }.toLongOrNull()
                    if (cat.isBlank()) { category.error = "Isi kategori"; return@setOnClickListener }
                    if (value == null || value <= 0L) { amount.error = "Nominal tidak valid"; return@setOnClickListener }
                    runCatching { expenseStore.add(cat, note.text.toString(), value); LocalBackup.autoBackup(this) }
                        .onSuccess { dialog.dismiss(); toast("Pengeluaran disimpan"); showExpenses() }
                        .onFailure { showError("Gagal menyimpan pengeluaran: ${it.message}") }
                }
            }
    }

    /**
     * Jumlah stok dalam Dus + Pack + satuan dasar, mis. "2 Dus + 3 Pack + 4 pcs". Bila produk punya hierarki
     * satuan, total dalam satuan dasar ikut ditulis di dalam kurung. Produk yang sudah dihapus tampil dalam pcs.
     */
    private fun stockQtyDetail(p: Product?, qty: Int): String {
        val n = qty.coerceAtLeast(0)
        if (p == null) return "$n pcs"
        val text = StockOps.formatQuantity(p, n)
        val parts = if (text.contains('(')) emptyList()
            else Regex("\\d+ \\D+?(?= \\d|$)").findAll(text).map { it.value.trim() }.toList()
        val joined = if (parts.size > 1) parts.joinToString(" + ") else text
        val hasHierarchy = p.sellsBase && (p.hasPack || p.hasDus)
        return if (hasHierarchy && joined != "$n ${p.baseUnitWord}") "$joined ($n ${p.baseUnitWord})" else joined
    }

    /** Rincian satu pergerakan stok: Sebelum, Sesudah, dan Perubahan (masing-masing dalam Dus/Pack/pcs). */
    private fun stockMovementText(m: com.printerstruk.app.management.StockMovement, products: Map<String, Product>): List<String> {
        val p = products[m.productName.trim().lowercase(Locale.ROOT)]
        val delta = if (m.after != m.before) m.after - m.before else m.quantity
        val sign = if (delta >= 0) "+" else "-"
        return listOf(
            "Sebelum: ${stockQtyDetail(p, m.before)}",
            "Sesudah: ${stockQtyDetail(p, m.after)}",
            "Perubahan: $sign${stockQtyDetail(p, kotlin.math.abs(delta))}"
        )
    }

    private fun showStockHistory() {
        val rows = stockMovementStore.all().take(60)
        val productMap = productStore.all().associateBy { it.name.trim().lowercase(Locale.ROOT) }
        val text = if (rows.isEmpty()) "Belum ada riwayat stok baru. Perubahan stok berikutnya akan tercatat di sini."
            else rows.joinToString("\n\n") { row ->
                "${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID")).format(Date(row.time))} · ${row.type}\n${row.productName}\n${stockMovementText(row, productMap).joinToString("\n")}${if (row.note.isBlank()) "" else "\n${row.note}"}"
            }
        MaterialAlertDialogBuilder(this).setTitle("Riwayat stok").setMessage(text).setPositiveButton("Tutup", null).show()
    }

    private fun scanForRestock() {
        startScan("Scan barcode produk yang akan ditambah stoknya") { code ->
            val p = ProductSearch.findByBarcode(productStore.all(), code)
            if (p == null) MaterialAlertDialogBuilder(this).setTitle("Produk tidak ditemukan")
                .setMessage("Barcode $code belum terdaftar. Daftarkan produk terlebih dahulu.")
                .setPositiveButton("Daftarkan") { _, _ -> showProductDialog(null, code) }.setNegativeButton("Batal", null).showWithTopClose()
            else showRestockDialog(p)
        }
    }

    /** Tombol bergaris (outlined) berukuran sama untuk baris tombol di dalam isi dialog; lebar dibagi rata. */
    private fun dialogActionButton(label: String, icon: Int, onClick: () -> Unit) =
        com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = label
            isAllCaps = false
            maxLines = 2
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            ButtonIcons.setIcon(this, icon, 22, 6)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }

    private fun archiveKindLabel(kind: String): String = when (kind) {
        "SALES" -> "Penjualan"
        "EXPENSE" -> "Pengeluaran"
        "STOCK" -> "Riwayat stok"
        else -> "Semua riwayat"
    }

    /** Kolom tanggal tanpa mengetik: ketuk untuk memilih lewat kalender. Isinya berformat dd/MM/yyyy. */
    private fun calendarDateField(initialMillis: Long, onPicked: (Long) -> Unit = {}): EditText {
        val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }
        return EditText(this).apply {
            setText(fmt.format(Date(initialMillis)))
            isFocusable = false
            isFocusableInTouchMode = false
            isCursorVisible = false
            isLongClickable = false
            setCompoundDrawablesWithIntrinsicBounds(0, 0, android.R.drawable.ic_menu_my_calendar, 0)
            setOnClickListener {
                val cal = Calendar.getInstance()
                runCatching { fmt.parse(text.toString().trim()) }.getOrNull()?.let { cal.time = it }
                DatePickerDialog(this@MainActivity, { _, y, m, d ->
                    val picked = Calendar.getInstance().apply { clear(); set(y, m, d) }
                    setText(fmt.format(picked.time))
                    onPicked(picked.timeInMillis)
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
    }

    private fun showArchiveHistory() {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        val dateFmt = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }
        lateinit var start: EditText
        lateinit var end: EditText
        // Tanggal awal tidak boleh lebih besar dari tanggal akhir: kolom lawannya ikut disesuaikan.
        start = calendarDateField(System.currentTimeMillis() - 6L * 86400000L) { picked ->
            val e = runCatching { dateFmt.parse(end.text.toString().trim())?.time }.getOrNull()
            if (e != null && picked > e) end.setText(dateFmt.format(Date(picked)))
        }
        end = calendarDateField(System.currentTimeMillis()) { picked ->
            val b = runCatching { dateFmt.parse(start.text.toString().trim())?.time }.getOrNull()
            if (b != null && picked < b) start.setText(dateFmt.format(Date(picked)))
        }
        val kind = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Semua riwayat", "Penjualan saja", "Pengeluaran saja", "Riwayat stok saja"))
            setSelection(listOf("ALL", "SALES", "EXPENSE", "STOCK").indexOf(archiveKind).coerceAtLeast(0))
        }
        val search = EditText(this).apply { hint = "Cari produk, pelanggan, supplier, kategori, keterangan…"; setText(archiveQuery) }
        box.addView(TextView(this).apply { text = "Pilih kategori yang ingin diunduh atau dihapus. PDF dan penghapusan hanya mencakup kategori terpilih."; textSize = 13f })
        box.addView(TextView(this).apply { text = "Kategori arsip"; textSize = 12f; setPadding(0, dp(10), 0, dp(2)) })
        box.addView(kind)
        box.addView(TextView(this).apply { text = "Tanggal awal"; textSize = 12f; setPadding(0, dp(10), 0, 0) })
        box.addView(start, LinearLayout.LayoutParams(-1, dp(48)))
        box.addView(TextView(this).apply { text = "Tanggal akhir"; textSize = 12f; setPadding(0, dp(8), 0, 0) })
        box.addView(end, LinearLayout.LayoutParams(-1, dp(48)))
        box.addView(search)
        MaterialAlertDialogBuilder(this).setTitle("Arsip & hapus riwayat").setView(box)
            .setPositiveButton("Cari & lanjut") { _, _ ->
                val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }
                val a = runCatching { fmt.parse(start.text.toString().trim())?.time }.getOrNull()
                val b = runCatching { fmt.parse(end.text.toString().trim())?.time }.getOrNull()
                if (a == null || b == null || b < a) { showError("Tanggal tidak valid. Pilih tanggal dari kalender dan pastikan tanggal akhir tidak lebih awal."); return@setPositiveButton }
                val cal = Calendar.getInstance().apply { timeInMillis = b; set(Calendar.HOUR_OF_DAY,23); set(Calendar.MINUTE,59); set(Calendar.SECOND,59); set(Calendar.MILLISECOND,999) }
                archiveStart = a; archiveEnd = cal.timeInMillis; archiveQuery = search.text.toString().trim()
                archiveKind = listOf("ALL", "SALES", "EXPENSE", "STOCK")[kind.selectedItemPosition.coerceIn(0,3)]
                showArchivePreview()
            }.setNegativeButton("Batal", null).showWithTopClose()
    }

    private fun archiveLines(start: Long, end: Long, query: String, kind: String = "ALL"): List<String> {
        val q = query.lowercase(Locale.ROOT)
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id","ID"))
        val rows = mutableListOf<String>()
        val archiveProducts by lazy { productStore.all().associateBy { it.name.trim().lowercase(Locale.ROOT) } }
        if (kind == "ALL" || kind == "SALES") {
            val sales = saleStore.all().filter { sale ->
                sale.time in start..end && (q.isBlank() || listOf(sale.receiptNo, sale.cashier, sale.customerName, sale.items.joinToString(" ") { it.name }).any { value -> value.lowercase(Locale.ROOT).contains(q) })
            }
            sales.forEach { sale ->
                val transactionLabel = "Struk ${sale.receiptNo}" + sale.customerName.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
                sale.items.forEach { item ->
                    val lineAmount = item.subtotal
                    rows += "PENJUALAN | ${date.format(Date(sale.time))} | $transactionLabel | ${item.name} x${item.qty} @ Rp ${ReceiptFormatter.rupiah(item.price)} = Rp ${ReceiptFormatter.rupiah(lineAmount)} | Rp ${ReceiptFormatter.rupiah(lineAmount)}"
                }
                if (sale.discount + sale.pointsValue > 0L) {
                    rows += "POTONGAN STRUK | ${date.format(Date(sale.time))} | $transactionLabel | Diskon & poin | -Rp ${ReceiptFormatter.rupiah(sale.discount + sale.pointsValue)}"
                }
                // Subtotal setiap struk ditampilkan sendiri agar waktu dan jumlah tidak tergabung.
                rows += "TOTAL STRUK | ${date.format(Date(sale.time))} | $transactionLabel | Subtotal transaksi | Rp ${ReceiptFormatter.rupiah(sale.total)}"
            }
            if (sales.isNotEmpty()) {
                rows += "TOTAL PENJUALAN |  |  | ${sales.size} transaksi | Rp ${ReceiptFormatter.rupiah(sales.sumOf { it.total })}"
            }
        }
        if (kind == "ALL" || kind == "EXPENSE") {
            val expenses = expenseStore.all().filter { it.time in start..end && (q.isBlank() || "${it.category} ${it.note}".lowercase(Locale.ROOT).contains(q)) }
            expenses.forEach { rows += "PENGELUARAN/PEMBELIAN | ${date.format(Date(it.time))} | ${it.category} | ${it.note} | Rp ${ReceiptFormatter.rupiah(it.amount)}" }
            if (expenses.isNotEmpty()) {
                // Total keseluruhan, plus rincian per kategori bila ada lebih dari satu kategori.
                val byCategory = expenses.groupBy { it.category.ifBlank { "Lainnya" } }
                    .map { (cat, list) -> cat to list.sumOf { it.amount } }.sortedByDescending { it.second }
                val detail = buildList {
                    add("${expenses.size} pengeluaran")
                    if (byCategory.size > 1) byCategory.forEach { (cat, sum) -> add("$cat: Rp ${ReceiptFormatter.rupiah(sum)}") }
                }.joinToString("; ")
                rows += "TOTAL PENGELUARAN |  |  | $detail | Rp ${ReceiptFormatter.rupiah(expenses.sumOf { it.amount })}"
            }
        }
        if (kind == "ALL" || kind == "STOCK") stockMovementStore.all().filter { it.time in start..end && (q.isBlank() || "${it.productName} ${it.type} ${it.note}".lowercase(Locale.ROOT).contains(q)) }.forEach { rows += "RIWAYAT STOK | ${date.format(Date(it.time))} | ${it.productName} | ${it.type} | ${stockMovementText(it, archiveProducts).joinToString("; ")} | ${it.note}" }
        return rows
    }

    private fun showArchivePreview() {
        val rows = archiveLines(archiveStart, archiveEnd, archiveQuery, archiveKind)
        val startText = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(archiveStart))
        val endText = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(archiveEnd))
        val preview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(8))
        }
        val summary = TextView(this).apply {
            text = "Kategori: ${archiveKindLabel(archiveKind)}\nPeriode: $startText sampai $endText\nKata kunci: ${archiveQuery.ifBlank { "Semua" }}\nDitemukan: ${rows.size} baris rincian"
            textSize = 13f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(0, 0, 0, dp(10))
        }
        preview.addView(summary)
        val divider = View(this).apply {
            setBackgroundColor(android.graphics.Color.rgb(220, 225, 232))
        }
        preview.addView(divider, LinearLayout.LayoutParams(-1, dp(1)))
        if (rows.isEmpty()) {
            preview.addView(TextView(this).apply {
                text = "Tidak ada riwayat yang cocok dengan pencarian ini."
                textSize = 14f
                setPadding(0, dp(18), 0, dp(18))
            })
        } else {
            // 80 baris pertama + baris ringkasan total (selalu tampil walau datanya banyak).
            (rows.take(80) + rows.drop(80).filter { it.startsWith("TOTAL PENGELUARAN") || it.startsWith("TOTAL PENJUALAN") })
                .forEachIndexed { index, raw ->
                val parts = raw.trim().split(" | ")
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12), dp(9), dp(12), dp(9))
                    background = GradientDrawable().apply {
                        setColor(ContextCompat.getColor(this@MainActivity, if (index % 2 == 0) R.color.archive_row else R.color.archive_row_alt))
                        cornerRadius = dp(9).toFloat()
                        setStroke(dp(1), ContextCompat.getColor(this@MainActivity, R.color.archive_row_stroke))
                    }
                }
                val heading = TextView(this).apply {
                    text = parts.firstOrNull()?.removePrefix("-")?.trim().orEmpty().ifBlank { "Rincian" }
                    textSize = 13f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                }
                item.addView(heading)
                val detailText = if (parts.firstOrNull()?.trim() == "PENGELUARAN/PEMBELIAN" && parts.size >= 5) {
                    val note = parts[3].trim()
                    val fields = mutableListOf<String>()
                    fields += "Waktu: ${parts[1].trim()}"
                    fields += "Kategori: ${parts[2].trim()}"
                    val supplier = Regex("Supplier:\\s*(.*?)\\s*(?:•|$)", RegexOption.IGNORE_CASE).find(note)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                    val purchaseDate = Regex("Tanggal:\\s*(.*?)\\s*(?:•|$)", RegexOption.IGNORE_CASE).find(note)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                    if (supplier.isNotBlank()) fields += "Supplier: $supplier"
                    if (purchaseDate.isNotBlank()) fields += "Tanggal pembelian: $purchaseDate"
                    val detail = Regex("RINCIAN:\\s*(.*)$", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(note)?.groupValues?.getOrNull(1).orEmpty()
                    val items = detail.split(Regex("\\s*;\\s*")).mapNotNull { item ->
                        val m = Regex("(.+?)\\s*\\((\\d+)\\s*pcs,\\s*Rp\\s*([\\d.]+)\\)", RegexOption.IGNORE_CASE).matchEntire(item.trim())
                        if (m == null) null else Triple(m.groupValues[1].trim(), m.groupValues[2].toLongOrNull() ?: 0L, m.groupValues[3].replace(".", "").toLongOrNull() ?: 0L)
                    }
                    if (items.isNotEmpty()) {
                        fields += "Rincian barang:"
                        items.forEach { (name, qty, lineTotal) ->
                            val unitPrice = if (qty > 0) lineTotal / qty else 0L
                            fields += "• $name × $qty pcs @ Rp ${ReceiptFormatter.rupiah(unitPrice)} /pcs = Rp ${ReceiptFormatter.rupiah(lineTotal)}"
                        }
                    } else {
                        val clean = note.substringBefore(" • RINCIAN:").replace(" • ", "\n")
                        if (clean.isNotBlank()) fields += "Keterangan: $clean"
                    }
                    fields += "Jumlah: ${parts[4].trim()}"
                    fields.joinToString("\n")
                } else if ((parts.firstOrNull()?.trim() == "TOTAL PENGELUARAN" || parts.firstOrNull()?.trim() == "TOTAL PENJUALAN") && parts.size >= 5) {
                    parts[3].trim().replace("; ", "\n") + "\nTotal: ${parts[4].trim()}"
                } else if (parts.size > 1) parts.drop(1).mapIndexed { i, value ->
                    val label = when (i) {
                        0 -> "Waktu"
                        1 -> "Nama / Keterangan"
                        2 -> "Rincian"
                        3 -> "Jumlah"
                        else -> "Info"
                    }
                    if (parts.firstOrNull()?.trim() == "RIWAYAT STOK" && i == 3 && value.contains("Sebelum:"))
                        "$label:\n" + value.trim().split("; ").joinToString("\n") { "   $it" }
                    else "$label: ${value.trim()}"
                }.joinToString("\n") else raw.trim()
                item.addView(TextView(this).apply {
                    text = detailText
                    textSize = 12f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                    setLineSpacing(dp(2).toFloat(), 1f)
                    setPadding(0, dp(4), 0, 0)
                })
                val lp = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) }
                preview.addView(item, lp)
            }
            if (rows.size > 80) preview.addView(TextView(this).apply {
                text = "Menampilkan 80 dari ${rows.size} baris. Semua hasil tetap akan dimasukkan ke PDF."
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(0, dp(10), 0, dp(4))
            })
        }
        preview.addView(TextView(this).apply {
            text = "Download PDF harus berhasil sebelum penghapusan dapat dilakukan."
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, dp(12), 0, 0)
        })
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(preview)
        }
        // Dialog hasil arsip: tombol pencarian di kiri bawah, unduh PDF di kanan bawah,
        // dan tombol tutup berbentuk X di pojok kanan atas.
        val dialogContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(12))
        }
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
        topBar.addView(TextView(this).apply {
            text = "Hasil pencarian arsip"
            textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        val closeButton = ImageView(this).apply {
            setImageResource(R.drawable.btn3d_close)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Tutup"
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        topBar.addView(closeButton, LinearLayout.LayoutParams(dp(44), dp(48)))
        dialogContent.addView(topBar)
        dialogContent.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val actionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, 0)
        }
        // Ukuran teks diperkecil dan kapitalisasi default dimatikan agar kedua
        // label tetap satu baris pada layar ponsel yang sempit.
        val searchButton = Button(this).apply {
            text = "Ubah pencarian"
            textSize = 12f
            isAllCaps = false
            maxLines = 1
            minWidth = 0
            setPadding(dp(2), 0, dp(2), 0)
        }
        val downloadButton = Button(this).apply {
            text = "Download PDF"
            textSize = 12f
            isAllCaps = false
            maxLines = 1
            minWidth = 0
            setPadding(dp(2), 0, dp(2), 0)
        }
        ButtonIcons.setIcon(searchButton, R.drawable.btn3d_search, 18, 4)
        ButtonIcons.setIcon(downloadButton, R.drawable.btn3d_download, 18, 4)
        actionBar.addView(searchButton, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(8) })
        actionBar.addView(downloadButton, LinearLayout.LayoutParams(0, dp(48), 1f))
        dialogContent.addView(actionBar)
        val resultDialog = MaterialAlertDialogBuilder(this).setView(dialogContent).create()
        closeButton.setOnClickListener { resultDialog.dismiss() }
        searchButton.setOnClickListener {
            resultDialog.dismiss()
            showArchiveHistory()
        }
        downloadButton.setOnClickListener {
            if (rows.isEmpty()) toast("Tidak ada data untuk diarsipkan")
            else archivePdfLauncher.launch("KasIm-${archiveKindLabel(archiveKind).replace(' ','-').replace('/','-')}-${startText.replace('/','-')}-${endText.replace('/','-')}.pdf")
        }
        resultDialog.show()
        resultDialog.window?.setLayout((resources.displayMetrics.widthPixels * 0.92f).toInt(), dp(620))
    }

    private fun buildArchivePdf(start: Long, end: Long, query: String, kind: String): ByteArray {
        data class ArchiveTableRow(val category: String, val time: String, val subject: String, val detail: String, val amount: String)
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val left = 28f
        val widths = floatArrayOf(94f, 76f, 112f, 178f, 79f)
        val headers = listOf("KATEGORI", "WAKTU", "NAMA / KETERANGAN", "RINCIAN", "JUMLAH")
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 8.5f; color = android.graphics.Color.rgb(35, 42, 52) }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 8f; typeface = Typeface.DEFAULT_BOLD; color = android.graphics.Color.WHITE }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 17f; typeface = Typeface.DEFAULT_BOLD; color = android.graphics.Color.rgb(25, 45, 70) }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9f; color = android.graphics.Color.rgb(75, 85, 99) }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(210, 216, 224); strokeWidth = 0.7f; style = Paint.Style.STROKE }
        val cellFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE; style = Paint.Style.FILL }
        val altFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(246, 248, 251); style = Paint.Style.FILL }
        val tableHeadFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(42, 62, 86); style = Paint.Style.FILL }
        val rows = mutableListOf<ArchiveTableRow>()
        archiveLines(start, end, query, kind).forEach { raw ->
            val p = raw.split(" | ")
            when {
                p.size >= 5 && p[0] == "PENJUALAN" -> rows += ArchiveTableRow(p[0], p[1], p[2], p[3], p.getOrElse(4) { "" })
                p.size >= 5 && p[0] == "TOTAL STRUK" -> rows += ArchiveTableRow("TOTAL STRUK", p[1], p[2], p[3], p[4])
                p.size >= 5 && p[0] == "TOTAL PENJUALAN" -> rows += ArchiveTableRow("TOTAL PENJUALAN", "", "RINGKASAN PENJUALAN", p[3], p[4])
                p.size >= 5 && p[0] == "TOTAL PENGELUARAN" -> rows += ArchiveTableRow("TOTAL PENGELUARAN", "", "RINGKASAN PENGELUARAN", p[3].replace("; ", "\n"), p[4])
                p.size >= 5 && p[0] == "PENGELUARAN/PEMBELIAN" -> {
                    val note = p[3]
                    val supplier = Regex("Supplier:\\s*(.*?)\\s*(?:•|$)", RegexOption.IGNORE_CASE).find(note)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                    val purchaseDate = Regex("Tanggal:\\s*(.*?)\\s*(?:•|$)", RegexOption.IGNORE_CASE).find(note)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                    val detailText = Regex("RINCIAN:\\s*(.*)$", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(note)?.groupValues?.getOrNull(1).orEmpty()
                    val items = detailText.split(Regex("\\s*;\\s*")).mapNotNull { item ->
                        val m = Regex("(.+?)\\s*\\((\\d+)\\s*pcs,\\s*Rp\\s*([\\d.]+)\\)", RegexOption.IGNORE_CASE).matchEntire(item.trim())
                        if (m != null) Triple(m.groupValues[1].trim(), m.groupValues[2], m.groupValues[3]) else null
                    }
                    val subject = listOf(p[2], supplier.takeIf { it.isNotBlank() }?.let { "Supplier: $it" }, purchaseDate.takeIf { it.isNotBlank() }?.let { "Tanggal: $it" }).filterNotNull().joinToString("\n")
                    if (items.isNotEmpty()) {
                        items.forEach { (name, qty, amount) ->
                            val quantity = qty.toLongOrNull() ?: 0L
                            val lineTotal = amount.replace(".", "").toLongOrNull() ?: 0L
                            val unitPrice = if (quantity > 0) lineTotal / quantity else 0L
                            rows += ArchiveTableRow(
                                "PENGELUARAN", p[1], subject,
                                "$name\nQty: $qty pcs\n@ Rp ${ReceiptFormatter.rupiah(unitPrice)} /pcs",
                                "Rp $amount"
                            )
                        }
                        rows += ArchiveTableRow("PENGELUARAN", p[1], "TOTAL PEMBELIAN", "${items.size} item", p[4])
                    } else {
                        val cleanNote = note.substringBefore(" • RINCIAN:")
                            .split(Regex("\\s*•\\s*|\\s*;\\s*|\\n+"))
                            .map { it.trim() }.filter { it.isNotBlank() }
                            .joinToString("\n") { "• $it" }
                        rows += ArchiveTableRow("PENGELUARAN", p[1], p[2], cleanNote.ifBlank { "-" }, p[4])
                    }
                }
                p.size >= 6 && p[0] == "RIWAYAT STOK" -> {
                    // Setiap pergerakan stok memiliki waktu sendiri dan kolom JUMLAH
                    // menampilkan stok produk saat ini, bukan total gabungan seluruh produk.
                    val currentProduct = productStore.all().firstOrNull {
                        it.name.equals(p[2].trim(), ignoreCase = true)
                    }
                    val currentStock = currentProduct?.stock
                    val movement = p.getOrElse(4) { "" }.trim().replace("; ", "\n")
                    val note = p.getOrElse(5) { "" }.trim()
                    val detail = buildList {
                        if (movement.isNotBlank()) add(movement)
                        if (note.isNotBlank()) add(note)
                    }.joinToString("\n")
                    val quantityLabel = currentStock?.let { "${stockQtyDetail(currentProduct, it)}\n(stok sekarang)" } ?: "Tidak tersedia"
                    rows += ArchiveTableRow("RIWAYAT STOK", p[1].trim(), p[2].trim(), detail, quantityLabel)
                }
                else -> rows += ArchiveTableRow("RIWAYAT", "", raw, "", "")
            }
        }
        val output = ByteArrayOutputStream()
        var pageNo = 0
        var page: PdfDocument.Page? = null
        var y = 0f
        var rowIndex = 0
        // Baris ringkasan (TOTAL PENJUALAN / TOTAL PENGELUARAN) dicetak tebal agar mudah ditemukan.
        val totalPaint = Paint(bodyPaint).apply { typeface = Typeface.create(bodyPaint.typeface, Typeface.BOLD) }
        fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
            if (text.isBlank()) return listOf("")
            val result = mutableListOf<String>()
            text.split("\n").forEach { paragraph ->
                var rest = paragraph
                while (rest.isNotEmpty()) {
                    val count = paint.breakText(rest, true, maxWidth, null).coerceAtLeast(1)
                    var cut = count
                    if (count < rest.length) {
                        val space = rest.lastIndexOf(' ', count - 1)
                        if (space > 0) cut = space
                    }
                    result += rest.substring(0, cut).trim()
                    rest = rest.substring(cut).trimStart()
                }
            }
            return result.ifEmpty { listOf("") }
        }
        fun drawTableHeader(canvas: Canvas) {
            var x = left
            val h = 23f
            canvas.drawRect(left, y, left + widths.sum(), y + h, tableHeadFill)
            headers.forEachIndexed { i, label ->
                canvas.drawText(label, x + 5f, y + 15f, headerPaint)
                x += widths[i]
            }
            y += h
        }
        fun newPage() {
            if (page != null) document.finishPage(page!!)
            pageNo++
            page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNo).create())
            val c = page!!.canvas
            c.drawText("ARSIP RIWAYAT KASIM - ${archiveKindLabel(kind).uppercase(Locale.ROOT)}", left, 34f, titlePaint)
            c.drawText("Periode: ${SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(start))} - ${SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(end))}", left, 53f, metaPaint)
            c.drawText("Pencarian: ${query.ifBlank { "Semua data" }}     |     Total: ${rows.size} baris", left, 68f, metaPaint)
            y = 84f
            drawTableHeader(c)
        }
        newPage()
        rows.forEach { row ->
            val values = listOf(row.category, row.time, row.subject, row.detail, row.amount)
            val wrapped = values.mapIndexed { i, value -> wrap(value, bodyPaint, widths[i] - 10f) }
            val lineCount = wrapped.maxOf { it.size }
            val rowHeight = maxOf(25f, lineCount * 11f + 12f)
            if (y + rowHeight > pageHeight - 34f) newPage()
            val c = page!!.canvas
            val fill = if (rowIndex % 2 == 0) cellFill else altFill
            c.drawRect(left, y, left + widths.sum(), y + rowHeight, fill)
            var x = left
            wrapped.forEachIndexed { col, lines ->
                lines.forEachIndexed { lineNo, line ->
                    c.drawText(line, x + 5f, y + 14f + lineNo * 11f, if (row.category.startsWith("TOTAL P")) totalPaint else bodyPaint)
                }
                x += widths[col]
            }
            c.drawRect(left, y, left + widths.sum(), y + rowHeight, borderPaint)
            x = left
            widths.dropLast(1).forEach { w -> x += w; c.drawLine(x, y, x, y + rowHeight, borderPaint) }
            y += rowHeight
            rowIndex++
        }
        if (rows.isEmpty()) {
            page!!.canvas.drawText("Tidak ada data pada periode dan pencarian ini.", left + 5f, y + 18f, bodyPaint)
        }
        page!!.canvas.drawText("Dokumen arsip KasIm • Halaman $pageNo", left, pageHeight - 16f, metaPaint)
        document.finishPage(page!!)
        document.writeTo(output)
        document.close()
        return output.toByteArray()
    }

    private fun deleteArchivedHistory(start: Long, end: Long, query: String, kind: String) {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val q = query.lowercase(Locale.ROOT)
                    val sales = if (kind == "ALL" || kind == "SALES") saleStore.all().filter { it.time in start..end && (q.isBlank() || listOf(it.receiptNo,it.cashier,it.customerName,it.items.joinToString(" ") { x -> x.name }).any { v -> v.lowercase(Locale.ROOT).contains(q) }) } else emptyList()
                    invalidatePointBalances()
                    val salesDeleted = if (kind == "ALL" || kind == "SALES") saleStore.delete(sales.map { it.id }.toSet()) else 0
                    val expenseDeleted = if (kind == "ALL" || kind == "EXPENSE") expenseStore.deleteBetween(start,end,query) else 0
                    val stockDeleted = if (kind == "ALL" || kind == "STOCK") stockMovementStore.deleteBetween(start,end,query) else 0
                    logActivity("Hapus riwayat per kategori", "${archiveKindLabel(kind)}: $salesDeleted penjualan, $expenseDeleted pengeluaran, $stockDeleted pergerakan stok")
                    Triple(salesDeleted, expenseDeleted, stockDeleted)
                }
            }
            result.onSuccess { (s,e,h) -> LocalBackup.autoBackup(this@MainActivity); toast("Kategori ${archiveKindLabel(kind)} dihapus: $s penjualan, $e pengeluaran/pembelian, $h pergerakan stok. Kategori lain dan stok saat ini tidak diubah."); refreshHistory() }
                .onFailure { showError("Penghapusan gagal: ${it.message}") }
        }
    }

    private fun showCashierManagement() {
        requireOwnerPin("Masukkan PIN pemilik untuk membuka manajemen kasir.", "cashier_mgmt") {
            val input = EditText(this).apply { hint = "Nama kasir/pemilik"; setText(prefs.cashier); inputType = InputType.TYPE_CLASS_TEXT }
            MaterialAlertDialogBuilder(this).setTitle("Manajemen kasir")
                .setMessage("Mode akun tunggal aktif. Menu penting bisa dikunci dengan PIN pemilik lewat Keamanan & Kunci Menu.")
                .setView(input).setPositiveButton("Simpan nama") { _, _ ->
                    prefs.cashier = input.text.toString().trim()
                    binding.sectionReceipt.inputCashier.setText(prefs.cashier)
                    toast("Nama kasir diperbarui")
                }.setNeutralButton("Kelola PIN") { _, _ -> manageOwnerPin() }
                .setNegativeButton("Tutup", null).show()
        }
    }

    private fun showBackupOptions() {
        val tg = com.printerstruk.app.telegram.TelegramSettings(this)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(4), dp(24), dp(4))
        }
        box.addView(TextView(this).apply {
            text = "Backup mencakup data toko, foto produk, riwayat transaksi dan cicilan, modal kas, serta pengaturan aplikasi. " +
                "Lisensi/trial tidak dipindahkan karena terikat pada perangkat. " +
                "Backup ZIP berisi konfigurasi sensitif seperti token Telegram, jadi simpan di tempat aman."
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        })
        box.addView(TextView(this).apply {
            text = "Backup otomatis ke Telegram"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(16), 0, 0)
        })
        val statusView = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setPadding(0, dp(2), 0, dp(4))
        }
        fun refreshStatus() {
            val at = tg.lastBackupAt
            val error = tg.lastBackupError
            statusView.text = when {
                !tg.isConnected -> "Telegram belum terhubung. Hubungkan dulu di menu Telegram."
                error != null -> "Terakhir gagal: $error"
                at > 0 -> "Terakhir terkirim: " + SimpleDateFormat("d MMM yyyy HH:mm", Locale("id", "ID")).format(Date(at))
                else -> "Belum pernah dikirim. Data di aplikasi tetap tersimpan; yang dikirim hanya salinan."
            }
        }
        var switchBusy = false
        val autoSwitch = com.google.android.material.materialswitch.MaterialSwitch(this).apply {
            text = "Kirim backup otomatis tiap hari"
            isChecked = tg.autoBackup
        }
        val sendNowButton = com.google.android.material.button.MaterialButton(this).apply {
            text = "Kirim backup ke Telegram sekarang"
            isAllCaps = false
        }
        ButtonIcons.setIcon(sendNowButton, R.drawable.nav_icon_telegram, 26, 8)
        fun runSendNow() {
            sendNowButton.isEnabled = false
            sendNowButton.text = "Mengirim..."
            com.printerstruk.app.telegram.TelegramBackup.sendAsync(this) { result ->
                if (isFinishing || isDestroyed) return@sendAsync
                sendNowButton.isEnabled = true
                sendNowButton.text = "Kirim backup ke Telegram sekarang"
                refreshStatus()
                toast(result.message)
            }
        }
        autoSwitch.setOnCheckedChangeListener { _, checked ->
            if (switchBusy) return@setOnCheckedChangeListener
            fun revert() { switchBusy = true; autoSwitch.isChecked = !checked; switchBusy = false }
            if (!checked) {
                tg.autoBackup = false
                com.printerstruk.app.telegram.TelegramBackup.cancel(this)
                toast("Backup otomatis dimatikan")
                return@setOnCheckedChangeListener
            }
            if (!tg.isConnected) {
                revert()
                toast("Hubungkan Telegram dulu di menu Telegram")
                return@setOnCheckedChangeListener
            }
            val group = tg.chatId.startsWith("-")
            MaterialAlertDialogBuilder(this)
                .setTitle("Aktifkan backup otomatis?")
                .setMessage(
                    "Setiap hari (saat ada internet) aplikasi mengirim file backup ke chat Telegram yang terhubung" +
                        (if (tg.chatName.isNotBlank()) " (${tg.chatName})" else "") + ". " +
                        "File ini berisi seluruh data toko dan token bot, jadi pastikan hanya Anda yang bisa membuka chat tersebut." +
                        (if (group) "\n\nPERHATIAN: chat ini adalah grup/kanal. Semua anggota grup bisa mengunduh backup. Disarankan memakai chat pribadi dengan bot." else "") +
                        "\n\nData di aplikasi tidak dihapus; yang dikirim hanya salinan."
                )
                .setPositiveButton("Aktifkan") { _, _ ->
                    tg.autoBackup = true
                    com.printerstruk.app.telegram.TelegramBackup.schedule(this, replace = true)
                    runSendNow() // kirim langsung sekali untuk memastikan Telegram bisa menerima
                }
                .setNegativeButton("Batal") { _, _ -> revert() }
                .setOnCancelListener { revert() }
                .show()
        }
        sendNowButton.setOnClickListener {
            if (!tg.isConnected) toast("Hubungkan Telegram dulu di menu Telegram") else runSendNow()
        }
        refreshStatus()
        box.addView(autoSwitch)
        box.addView(statusView)
        box.addView(sendNowButton)

        var backupDialog: androidx.appcompat.app.AlertDialog? = null
        fun backupActionButton(label: String, icon: Int, onClick: () -> Unit) =
            com.google.android.material.button.MaterialButton(
                this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = label
                isAllCaps = false
                maxLines = 2
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                ButtonIcons.setIcon(this, icon, 22, 6)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener {
                    backupDialog?.dismiss()
                    onClick()
                }
            }
        // Download di kiri, Upload / Restore di kanan.
        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(16), 0, dp(12))
        }
        val downloadButton = backupActionButton("Download backup", R.drawable.btn3d_download) {
            createBackupLauncher.launch("KasIm-Backup-${SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())}.zip")
        }.also { (it.layoutParams as LinearLayout.LayoutParams).marginEnd = dp(4) }
        val uploadButton = backupActionButton("Upload / Restore", R.drawable.btn3d_upload) {
            restoreBackupLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
        }.also { (it.layoutParams as LinearLayout.LayoutParams).marginStart = dp(4) }
        actionRow.addView(downloadButton)
        actionRow.addView(uploadButton)
        box.addView(actionRow)

        backupDialog = MaterialAlertDialogBuilder(this).setTitle("Backup & Restore")
            .setView(box)
            .showWithTopClose("Backup & Restore")
    }

    /** Pindah ke salah satu menu bawah (Beranda, Cek stok, Produk, Telegram, Lainnya). */
    private fun selectRoot(root: Page) {
        requestPageAccess(root) {
            if (binding.bottomNav.selectedItemId == navIdFor(root) && pageStack.size <= 1) {
                navForward = false
                pageStack.clear()
                pageStack.add(root)
                showPage(root)
            } else {
                binding.bottomNav.selectedItemId = navIdFor(root)
            }
        }
    }

    /** Meminta verifikasi bila menu dipilih sebagai menu terkunci. */
    private fun requestPageAccess(page: Page, onGranted: () -> Unit) {
        // Tiga halaman ini sudah memiliki verifikasi pemilik tersendiri di alur lamanya.
        val alreadyProtected = page == Page.STOCKCHECK || page == Page.LOSTITEMS || page == Page.LOYALTY
        if (!alreadyProtected && securitySettings.isLocked(page.name)) {
            // Pulihkan sorotan menu bawah saat halaman tujuan meminta autentikasi.
            if (::binding.isInitialized && shownPage != null) {
                syncingNav = true
                binding.bottomNav.selectedItemId = navIdFor(shownPage!!)
                syncingNav = false
            }
            requireOwnerPin("Menu ${pageTitle(page)} dikunci. Verifikasi dengan sidik jari atau PIN pemilik.", onGranted)
        } else onGranted()
    }

    /** Membuka halaman di atas halaman sekarang (tombol kembali menuju halaman sebelumnya). */
    private fun openPage(page: Page) {
        requestPageAccess(page) {
            val index = pageStack.indexOf(page)
            if (index >= 0) {
                while (pageStack.size > index + 1) pageStack.removeAt(pageStack.size - 1)
            } else {
                pageStack.add(page)
            }
            navForward = true
            showPage(page)
        }
    }

    /** Kembali ke halaman sebelumnya. False = sudah di Beranda (aplikasi boleh ditutup). */
    private fun goBack(): Boolean {
        if (shownPage == Page.RECEIPT && receiptStep == 2) {
            receiptStep = 1
            applyReceiptStep()
            return true
        }
        if (shownPage == Page.PENDING && pendingOpenOrderId != null) {
            pendingOpenOrderId = null
            renderPendingPage()
            return true
        }
        if (pageStack.size > 1) {
            val target = pageStack[pageStack.lastIndex - 1]
            requestPageAccess(target) {
                pageStack.removeAt(pageStack.size - 1)
                navForward = false
                showPage(pageStack.last())
            }
            return true
        }
        if (pageStack.firstOrNull() != Page.HOME) {
            selectRoot(Page.HOME)
            return true
        }
        return false
    }

    private fun showPage(page: Page) {
        hideKeyboard()
        val isHome = page == Page.HOME
        binding.scrollHome.isVisible = isHome
        binding.pageContainer.isVisible = !isHome
        binding.pagePrinter.isVisible = page == Page.PRINTER
        binding.sectionReceipt.root.isVisible = page == Page.RECEIPT
        binding.sectionProducts.root.isVisible = page == Page.PRODUCTS
        binding.sectionCustomers.root.isVisible = page == Page.CUSTOMERS
        binding.sectionDebts.root.isVisible = page == Page.DEBTS
        binding.sectionHistory.root.isVisible = page == Page.HISTORY || page == Page.REPORT
        binding.sectionTelegram.root.isVisible = page == Page.TELEGRAM
        binding.sectionText.root.isVisible = page == Page.TEXT
        binding.sectionImage.root.isVisible = page == Page.IMAGE
        binding.sectionCode.root.isVisible = page == Page.CODE
        binding.sectionChrome.root.isVisible = page == Page.CHROME
        binding.sectionMore.root.isVisible = page == Page.MORE
        binding.sectionStockCheck.root.isVisible = page == Page.STOCKCHECK || page == Page.LOSTITEMS || page == Page.LOWSTOCK || page == Page.RETURNS || page == Page.PENDING || page == Page.LOYALTY || page == Page.CASH
        if (page != Page.STOCKCHECK && page != Page.LOSTITEMS) stockCheckUnlocked = false
        binding.sectionDocument.root.isVisible = page == Page.DOCUMENT

        if (!isHome) {
            val canGoBack = pageStack.size > 1
            binding.btnBack.isVisible = canGoBack
            binding.spaceTitleStart.isVisible = !canGoBack
            binding.txtPageTitle.text = pageTitle(page)
            val subtitle = pageSubtitle(page)
            binding.txtPageSubtitle.text = subtitle
            binding.txtPageSubtitle.isVisible = subtitle != null
            binding.chipTopPrinter.isVisible = page != Page.PRINTER
            binding.scrollView.scrollTo(0, 0)
        }

        val previousPage = shownPage
        shownPage = page
        updateStickySearch(page)
        if (page != Page.RECEIPT) binding.cartBar.isVisible = false
        if (previousPage != page) animatePageChange(page, previousPage)

        when (page) {
            Page.HOME -> {
                binding.scrollHome.scrollTo(0, 0)
                refreshHome()
            }
            Page.HISTORY, Page.REPORT -> {
                binding.sectionHistory.groupHistory.isVisible = page == Page.HISTORY
                binding.sectionHistory.groupReport.isVisible = page == Page.REPORT
                refreshHistory()
            }
            Page.RECEIPT -> {
                if (items.isEmpty()) receiptStep = 1
                applyReceiptStep()
                renderProductGrid()
            }
            Page.TELEGRAM -> updateTelegramUi()
            Page.STOCKCHECK -> openStockCheckPage()
            Page.LOSTITEMS -> openLostItemsPage()
            Page.LOWSTOCK -> renderLowStockPage()
            Page.RETURNS -> renderReturnsPage()
            Page.PENDING -> renderPendingPage()
            Page.LOYALTY -> renderLoyaltyPage()
            Page.CASH -> renderCashPage()
            Page.CUSTOMERS -> refreshCustomers()
            Page.DEBTS -> refreshDebts()
            else -> {}
        }

        // Menu bawah mengikuti halaman utama yang sedang dibuka.
        val navId = navIdFor(pageStack.firstOrNull() ?: Page.HOME)
        if (binding.bottomNav.selectedItemId != navId) {
            syncingNav = true
            binding.bottomNav.selectedItemId = navId
            syncingNav = false
        }
    }

    /** Efek tombol mengecil saat disentuh berlaku di seluruh layar (lihat Motion.PressScale). */
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        pressScale.onTouch(ev)
        return super.dispatchTouchEvent(ev)
    }

    /** Urutan menu bawah, dipakai untuk menentukan arah geser saat pindah tab. */
    private fun rootIndex(root: Page): Int {
        val id = navIdFor(root)
        val menu = binding.bottomNav.menu
        for (i in 0 until menu.size()) if (menu.getItem(i).itemId == id) return i
        return 0
    }

    /** Kartu-kartu di Beranda (baris header, status, penjualan, menu, transaksi terakhir). */
    private fun homeCards(): List<View> {
        val root = binding.sectionHome.root as? ViewGroup ?: return emptyList()
        for (i in 0 until root.childCount) {
            val column = root.getChildAt(i) as? LinearLayout ?: continue
            return (0 until column.childCount).map { column.getChildAt(it) }
                .filter { it.visibility == View.VISIBLE }
        }
        return emptyList()
    }

    private fun animatePageChange(page: Page, previous: Page?) {
        if (skipFirstPageAnim) { skipFirstPageAnim = false; return }
        if (page == Page.HOME) {
            Motion.reset(binding.scrollView)
            Motion.staggerIn(homeCards())          // kartu dashboard: fade-in bertahap
        } else if (previous != null) {
            Motion.pageIn(binding.scrollView, navForward) // perpindahan halaman: slide halus
        }
    }

    private fun hideKeyboard() {
        val view = currentFocus ?: return
        view.clearFocus()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
            ?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    /** Memilih periode rekap (dipakai saat kartu "Penjualan Hari Ini" ditekan). */
    private fun setHistoryPeriod(kind: PeriodKind) {
        if (kind == PeriodKind.CUSTOM) return
        historyKind = kind
        binding.sectionHistory.chipGroupPeriod.check(chipIdFor(kind))
    }

    // ---------- Beranda ----------

    private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 4..10 -> "Selamat pagi!"
        in 11..14 -> "Selamat siang!"
        in 15..17 -> "Selamat sore!"
        else -> "Selamat malam!"
    }

    private fun refreshHome() {
        val h = binding.sectionHome
        saveReceiptSettings()
        h.txtGreeting.text = greeting()
        h.txtHomeStore.text = StoreNameStyle.applyWithBadge(prefs.storeName.trim().ifBlank { "Toko Saya" }, StoreType.displayName, StoreType.isGrosir)
        refreshHomeLogo()
        updatePrinterBadges()
        refreshHomeCash()
        refreshHomeChecklist()

        homeJob?.cancel()
        // Loading pertama kali: kerangka baris berkilau bila data belum tiba dalam sekejap.
        val skeleton = if (h.recentContainer.childCount == 0) {
            Motion.skeleton(h.recentContainer, RECENT_ROWS) { h.txtRecentEmpty.isVisible = false }
        } else null
        homeJob = lifecycleScope.launch {
            val all = withContext(Dispatchers.IO) { runCatching { salesLedger() }.getOrNull() }
                ?: return@launch
            val today = SalesRecap.filter(
                all, Periods.of(PeriodKind.TODAY, System.currentTimeMillis(), TimeZone.getDefault())
            )
            val recap = SalesRecap.summarize(today)
            // Kartu Penjualan Hari Ini mengikuti omzet reguler pada Laporan & Rekap:
            // hanya Cash + Transfer/QRIS. Transaksi cicilan dan angsuran tidak ditambahkan ke omzet ini.
            val homeRegularRevenue = today
                .filter { !it.isCredit && !it.isInstallment }
                .sumOf { it.salesRevenue }
            Motion.countUp(h.txtHomeSales, homeRegularRevenue, 700L) { "Rp ${ReceiptFormatter.rupiah(it)}" }
            Motion.countUp(h.txtHomeTxCount, recap.transactions.toLong(), 500L) { "$it Transaksi" }
            homeTraffic = TrafficCalc.byHour(today, TimeZone.getDefault())
            homeYesterdaySoFar = TrafficCalc.yesterdaySoFar(all, System.currentTimeMillis(), TimeZone.getDefault())

            h.recentContainer.removeAllViews()
            val recent = today.sortedByDescending { it.time }.take(RECENT_ROWS)
            val timeFormat = SimpleDateFormat("d MMM yyyy, HH:mm", localeId)
            recent.forEachIndexed { index, sale ->
                if (index > 0) {
                    val divider = View(this@MainActivity)
                    divider.setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.divider))
                    val lp = android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
                    )
                    lp.marginStart = dp(72)
                    lp.marginEnd = dp(16)
                    h.recentContainer.addView(divider, lp)
                }
                val row = ItemRecentRowBinding.inflate(layoutInflater, h.recentContainer, false)
                val prefix = if (sale.isInstallment) "Angsuran · " else ""
                row.txtRecentTitle.text = if (sale.customerName.isBlank()) "${prefix}No. ${sale.receiptNo}"
                else "$prefix${sale.customerName} · No. ${sale.receiptNo}"
                row.txtRecentTime.text = when {
                    sale.isInstallment -> "${timeFormat.format(Date(sale.time))} · sisa Rp ${ReceiptFormatter.rupiah(sale.share?.remainingAfter ?: 0L)}"
                    sale.isCredit -> "${timeFormat.format(Date(sale.time))} · ${sale.qty} barang · cicilan"
                    else -> "${timeFormat.format(Date(sale.time))} · ${sale.qty} barang"
                }
                row.txtRecentTotal.text = if (sale.isNonCash) PayMethod.label(sale.method) else "Rp ${ReceiptFormatter.rupiah(sale.cashIn)}"
                row.root.setOnClickListener { showSaleDetail(sale) }
                h.recentContainer.addView(row.root)
            }
            h.txtRecentEmpty.isVisible = recent.isEmpty()
        }
        homeJob?.invokeOnCompletion { h.recentContainer.post { skeleton?.cancel() } }
        h.root.post { maybePromptCashFloat() }
    }

    /** Kartu "Penjualan Hari Ini" diketuk: tampilkan trafik toko (transaksi per jam). */
    private fun showTrafficDialog() {
        val traffic = homeTraffic ?: TrafficCalc.byHour(emptyList(), TimeZone.getDefault())
        val tb = DialogTrafficBinding.inflate(layoutInflater)
        renderTraffic(traffic, homeYesterdaySoFar, tb)
        MaterialAlertDialogBuilder(this)
            .setTitle("Trafik Hari Ini")
            .setView(tb.root)
            .setPositiveButton("Buka laporan") { _, _ ->
                setHistoryPeriod(PeriodKind.TODAY)
                openPage(Page.REPORT)
            }
            .setNegativeButton("Tutup", null)
            .showWithTopClose()
    }

    /** Grafik batang trafik toko: banyak transaksi pada tiap jam hari ini, jam paling ramai disorot. */
    private fun renderTraffic(traffic: Traffic, yesterdaySoFar: Int, tb: DialogTrafficBinding) {
        val bars = tb.trafficBars
        bars.removeAllViews()
        val nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        // Jam yang ditampilkan: 06-22 sebagai dasar, diperlebar bila ada transaksi di luar jam itu.
        val active = traffic.perHour.indices.filter { traffic.perHour[it] > 0 }
        val from = minOf(6, active.minOrNull() ?: 6)
        val to = maxOf(22, active.maxOrNull() ?: 22)
        val max = (traffic.perHour.maxOrNull() ?: 0).coerceAtLeast(1)
        val barArea = dp(110) - dp(16)
        val brand = ContextCompat.getColor(this, R.color.brand)
        val empty = ContextCompat.getColor(this, R.color.divider)
        val peakColor = ContextCompat.getColor(this, R.color.status_warn)
        for (hour in from..to) {
            val count = traffic.perHour[hour]
            val column = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                contentDescription = "Jam $hour: $count transaksi"
            }
            if (count > 0) {
                column.addView(TextView(this).apply {
                    text = count.toString()
                    textSize = 9f
                    gravity = Gravity.CENTER
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                })
            }
            val barHeight = if (count == 0) dp(2) else ((barArea - dp(12)) * count / max).coerceAtLeast(dp(5))
            column.addView(View(this).apply {
                background = GradientDrawable().apply {
                    setColor(when {
                        count == 0 -> empty
                        hour == traffic.peakHour -> peakColor
                        else -> brand
                    })
                    cornerRadius = dp(2).toFloat()
                }
                layoutParams = LinearLayout.LayoutParams(dp(8), barHeight)
            })
            column.addView(TextView(this).apply {
                text = if ((hour - from) % 3 == 0) hour.toString() else ""
                textSize = 9f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(this@MainActivity, if (hour == nowHour) R.color.text_primary else R.color.text_secondary))
                if (hour == nowHour) setTypeface(typeface, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(14))
            })
            bars.addView(column)
        }

        fun hourRange(hour: Int) = "%02d.00–%02d.00".format(hour, (hour + 1) % 24)
        val peak = traffic.peakHour
        if (peak == null || traffic.total == 0) {
            tb.txtTrafficSummary.text = "Belum ada pembeli hari ini"
            tb.txtTrafficCompare.text = if (yesterdaySoFar > 0) "Kemarin sampai jam ini: $yesterdaySoFar transaksi" else ""
            tb.txtTrafficCompare.isVisible = tb.txtTrafficCompare.text.isNotEmpty()
            return
        }
        tb.txtTrafficSummary.text = "Paling ramai ${hourRange(peak)} · ${traffic.perHour[peak]} transaksi"
        val openHours = (nowHour - (traffic.firstHour ?: nowHour) + 1).coerceAtLeast(1)
        val perHour = traffic.total.toDouble() / openHours
        val change = TrafficCalc.changePercent(traffic.total, yesterdaySoFar)
        val compare = when {
            change == null -> "kemarin jam yang sama belum ada transaksi"
            change > 0 -> "naik $change% dari kemarin jam yang sama ($yesterdaySoFar)"
            change < 0 -> "turun ${-change}% dari kemarin jam yang sama ($yesterdaySoFar)"
            else -> "sama dengan kemarin jam yang sama ($yesterdaySoFar)"
        }
        tb.txtTrafficCompare.text = "Total ${traffic.total} transaksi · rata-rata ${"%.1f".format(Locale.US, perHour).replace('.', ',')}/jam · $compare"
        tb.txtTrafficCompare.isVisible = true
    }

    /** Status printer di Beranda, bilah judul, dan halaman Lainnya. */
    private fun updatePrinterBadges() {
        val h = binding.sectionHome
        val connected = PrinterConnection.isConnected
        val problem: String? = when {
            connected -> null
            bluetoothAdapter == null -> "Tidak ada Bluetooth"
            !hasBluetoothPermission() -> "Perlu izin Bluetooth"
            bluetoothAdapter?.isEnabled != true -> "Bluetooth mati"
            pairedDevices.isEmpty() -> "Belum ada printer"
            else -> null
        }
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val errorColor = ContextCompat.getColor(this, R.color.status_error)
        val chosen = if (connected) PrinterConnection.deviceName else selectedDeviceName()

        // Beranda dibuat sederhana: hijau = "Tersambung" / "Bluetooth aktif",
        // merah = Bluetooth perlu diperbaiki (mati, belum diizinkan, atau tidak ada).
        val homeProblem: String? = when {
            connected -> null
            bluetoothAdapter == null -> "Tidak ada"
            !hasBluetoothPermission() -> "Izin"
            bluetoothAdapter?.isEnabled != true -> "Mati"
            else -> null
        }
        val homeOk = homeProblem == null
        val statusText: String = when {
            connected -> "Tersambung"
            homeProblem != null -> homeProblem
            else -> "Aktif"
        }
        h.pillHomePrinter.setBackgroundResource(if (homeOk) R.drawable.bg_pill_ok else R.drawable.bg_pill_error)
        h.imgHomePrinterStatus.setImageResource(if (homeOk) R.drawable.ic_status_ok else R.drawable.ic_status_off)
        if (homeOk) h.imgHomePrinterStatus.clearColorFilter() else h.imgHomePrinterStatus.setColorFilter(errorColor)
        h.txtHomePrinterStatus.text = statusText
        h.txtHomePrinterStatus.setTextColor(if (homeOk) okColor else errorColor)
        h.txtHomePrinterName.text = when {
            connected -> chosen.orEmpty()
            bluetoothAdapter == null -> "HP ini tidak mendukung Bluetooth"
            homeProblem != null -> "Ketuk untuk mengatur Bluetooth"
            chosen != null -> "Printer: $chosen"
            else -> "Ketuk untuk memasangkan printer"
        }

        binding.txtTopPrinter.text = if (connected) "Terhubung" else "Printer"
        binding.imgTopPrinterDot.setColorFilter(if (connected) okColor else if (problem != null) errorColor else 0xFFB9C3DA.toInt())
        binding.sectionMore.txtMorePrinter.text = when {
            connected -> "Terhubung: $chosen"
            problem != null -> problem
            chosen != null -> "Dipilih: $chosen"
            else -> "Belum dipilih"
        }
    }

    // ---------- Halaman Struk (Transaksi) ----------

    private fun setupReceipt() {
        val r = binding.sectionReceipt
        r.inputStoreName.setText(prefs.storeName)
        r.inputStoreInfo.setText(prefs.storeInfo)
        r.inputCashier.setText(prefs.cashier)
        r.inputFooter.setText(prefs.footer)
        r.inputReceiptQr.setText(prefs.receiptQr)
        r.checkPrintLogo.isChecked = prefs.printLogo
        r.checkPrintQr.isChecked = prefs.printQr
        r.layoutReceiptQr.isVisible = prefs.printQr
        formatRupiahInput(r.inputItemPrice)
        formatRupiahInput(r.inputPaid)

        r.btnPickCustomer.setOnClickListener { showCustomerPicker() }
        r.btnClearCustomer.setOnClickListener { setCurrentCustomer(null) }
        r.btnPickProduct.setOnClickListener { showProductPicker() }
        r.inputGridSearch.doAfterTextChanged { renderProductGrid() }
        r.btnBackToCart.setOnClickListener {
            receiptStep = 1
            applyReceiptStep()
        }
        binding.cartBar.setOnClickListener {
            if (items.isEmpty()) {
                toast("Keranjang masih kosong. Ketuk produk untuk menambah.")
            } else {
                hideKeyboard()
                receiptStep = 2
                applyReceiptStep()
            }
        }
        r.btnScanToCart.setOnClickListener { scanToCart() }
        r.btnVoiceToCart.setOnClickListener { startVoiceProductInput() }
        r.btnDiscount.setOnClickListener { showDiscountPicker() }
        r.btnUsePoints.setOnClickListener { showUsePointsDialog() }
        r.btnAddItem.setOnClickListener { addItemFromInputs() }
        r.inputItemPrice.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addItemFromInputs()
                true
            } else {
                false
            }
        }
        r.inputPaid.doAfterTextChanged {
            updateTotals()
            updateSaleStatus()
        }
        r.groupPayMethod.setOnCheckedChangeListener { _, checkedId ->
            payMethod = when (checkedId) {
                R.id.radioPayTransfer -> PayMethod.TRANSFER
                R.id.radioPayQris -> PayMethod.QRIS
                else -> PayMethod.CASH
            }
            // Transfer/QRIS: tidak ada uang bayar & kembalian, uang tidak masuk laci.
            val cash = PayMethod.isCash(payMethod)
            r.layoutPaid.isVisible = cash
            r.txtChange.isVisible = cash
            updateTotals()
            updateSaleStatus()
        }
        r.checkPrintQr.setOnCheckedChangeListener { _, checked -> r.layoutReceiptQr.isVisible = checked }

        r.btnPrintReceipt.setOnClickListener { showReceiptPreview() }
        r.btnInstallmentSale.setOnClickListener { showInstallmentSaleDialog() }
        r.btnSaveSale.setOnClickListener {
            val data = buildReceiptData()
            if (validateReceipt(data)) {
                guardSavedSaleChange {
                    val pdf = createReceiptPdf(data)
                    pendingReceiptPdf = pdf
                    pendingReceiptData = data
                    pendingReceiptPdfName = "Struk-${data.receiptNo}.pdf"
                    saveReceiptPdfLauncher.launch(pendingReceiptPdfName)
                }
            }
        }
        r.btnRemoveLogo.setOnClickListener {
            ImageUtils.deleteLogo(this)
            logo = null
            updateLogoInfo()
            toast("Logo dihapus")
        }

        logo = try {
            ImageUtils.loadLogo(this)
        } catch (e: Exception) {
            null
        }
        updateLogoInfo()
        updateCustomerUi()
        renderItems()
    }

    /** Membacakan produk yang baru masuk dan total keranjang setelah penambahan. */
    private fun announceCartAddition(name: String, qty: Int, unitPrice: Long) {
        if (!::cashierVoice.isInitialized || !::prefs.isInitialized) return
        val lineTotal = (unitPrice.coerceAtLeast(0L) * qty.coerceAtLeast(0)).coerceAtLeast(0L)
        val cartTotal = items.sumOf { it.subtotal.coerceAtLeast(0L) }
        cashierVoice.announce(prefs.voiceAssistantEnabled, name, qty, lineTotal, cartTotal)
    }

    private fun addItemFromInputs() {
        val r = binding.sectionReceipt
        val name = r.inputItemName.text?.toString()?.trim().orEmpty()
        val qty = r.inputItemQty.text?.toString()?.trim()?.toIntOrNull() ?: 1
        val price = parseNumber(r.inputItemPrice.text?.toString())

        if (name.isEmpty()) {
            r.inputItemName.error = "Isi nama barang"
            r.inputItemName.requestFocus()
            return
        }
        if (qty <= 0) {
            r.inputItemQty.error = "Minimal 1"
            return
        }
        if (price == null) {
            r.inputItemPrice.error = "Isi harga"
            r.inputItemPrice.requestFocus()
            return
        }

        CartOps.add(items, name, price, qty)
        announceCartAddition(name, qty, price)
        r.inputItemName.setText("")
        r.inputItemQty.setText("1")
        r.inputItemPrice.setText("")
        r.inputItemName.requestFocus()
        renderItems()
    }

    /**
     * Menandai barang di keranjang yang harganya sudah terpotong diskon produk: menyimpan harga normal
     * (sebelum diskon) agar tampil di keranjang, struk, dan laporan Telegram.
     */
    private fun markProductDiscounts() {
        for (i in items.indices) {
            val item = items[i]
            if (item.normalPrice > 0L || item.productId <= 0L) continue
            val product = products.firstOrNull { it.id == item.productId } ?: continue
            val base = product.sellUnits().firstOrNull { it.unitQty == item.unitQty }?.price ?: continue
            if (item.price < base && item.price == product.priceForUnit(item.unitQty, base)) {
                items[i] = item.copy(normalPrice = base)
            }
        }
    }

    private fun renderItems() {
        markProductDiscounts()
        applyBanding()
        val r = binding.sectionReceipt
        r.itemsContainer.removeAllViews()
        items.forEachIndexed { index, item ->
            val row = ItemReceiptRowBinding.inflate(layoutInflater, r.itemsContainer, false)
            row.txtItemName.text = item.name
            val stockProduct = productOf(item)
            row.imgItemIcon.setImageResource(unitTextRes(stockProduct?.unitLabelOf(item.unitQty) ?: SellUnit.BASE))
            val stockNote = if (stockProduct != null && stockProduct.trackStock && item.qty > availableStock(stockProduct)) {
                " • ⚠ stok ${availableStock(stockProduct).coerceAtLeast(0)}"
            } else {
                ""
            }
            val bandingNote = if (item.bundleDiscount > 0L) " • banding ${item.bundleQty} = Rp ${ReceiptFormatter.rupiah(item.bundlePrice)}" else ""
            val discountNote = if (item.hasProductDiscount)
                " • 🏷 DISKON ${item.productDiscountLabel} (normal Rp ${ReceiptFormatter.rupiah(item.normalPrice)})" else ""
            val perUnitWord = stockProduct?.unitLabelOf(item.unitQty)
                ?.takeIf { it == SellUnit.DUS || it == SellUnit.PACK }?.lowercase() ?: "pcs"
            row.txtItemDetail.text = "Rp ${ReceiptFormatter.rupiah(item.price)} / $perUnitWord$discountNote$bandingNote$stockNote"
            row.txtItemSubtotal.text = "Rp ${ReceiptFormatter.rupiah(item.subtotal)}"
            row.txtItemQty.text = item.qty.toString()
            row.btnItemMinus.setOnClickListener {
                CartOps.changeQty(items, index, -1)
                renderItems()
            }
            row.btnItemPlus.setOnClickListener {
                withStockCheck(item, item.qty + 1) {
                    CartOps.changeQty(items, index, 1)
                    renderItems()
                }
            }
            row.txtItemQty.setOnClickListener { askQuantity(index) }
            row.btnRemoveItem.setOnClickListener {
                if (index < items.size) items.removeAt(index)
                renderItems()
            }
            r.itemsContainer.addView(row.root)
        }
        r.txtCartTitle.text = if (items.isEmpty()) "Keranjang" else "Keranjang · ${CartOps.totalQty(items)} barang"
        r.txtEmptyItems.isVisible = items.isEmpty()
        if (items.isEmpty()) {
            currentSale = null
            currentSaleKey = null
        }
        refreshGridBadges()
        updateTotals()
        updateSaleStatus()
    }

    // ---------- Transaksi 2 langkah: (1) pilih produk, (2) pembayaran ----------

    /** 1 = pilih produk (grid + keranjang), 2 = pembayaran. */
    private var receiptStep = 1
    private val gridBadges = mutableMapOf<Long, TextView>()
    private val gridStocks = mutableMapOf<Long, TextView>()

    /** Pindahkan baris pencarian Transaksi ke wadah tetap (di luar ScrollView) sekali saja. */
    private fun ensureStickySearch() {
        val row = binding.sectionReceipt.rowGridSearch
        if (row.parent !== binding.stickySearchHost) {
            (row.parent as? ViewGroup)?.removeView(row)
            binding.stickySearchHost.addView(row, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
    }

    /** Baris pencarian hanya tampil di Transaksi langkah 1 dan tetap terlihat saat daftar digeser. */
    private fun updateStickySearch(page: Page?) {
        ensureStickySearch()
        binding.stickySearchHost.isVisible = page == Page.RECEIPT && receiptStep == 1
    }

    private fun applyReceiptStep() {
        val r = binding.sectionReceipt
        r.stepProducts.isVisible = receiptStep == 1
        r.stepPayment.isVisible = receiptStep == 2
        updateStickySearch(shownPage)
        updateCartBar()
        if (shownPage == Page.RECEIPT) {
            val canGoBack = pageStack.size > 1 || receiptStep == 2
            binding.btnBack.isVisible = canGoBack
            binding.spaceTitleStart.isVisible = !canGoBack
            binding.scrollView.scrollTo(0, 0)
        }
    }

    /** Bar biru di bawah layar: jumlah barang, total, dan tombol Lanjut Bayar (hanya di langkah 1). */
    private fun updateCartBar(count: Int = CartOps.totalQty(items), total: Long? = null) {
        val show = shownPage == Page.RECEIPT && receiptStep == 1
        binding.cartBar.isVisible = show
        if (!show) return
        binding.txtCartBarCount.text = if (count > 0) "$count barang" else "Keranjang kosong"
        binding.txtCartBarTotal.text = "Rp ${ReceiptFormatter.rupiah(total ?: currentPricing().total)}"
    }

    private fun renderProductGrid() {
        val r = binding.sectionReceipt
        val query = r.inputGridSearch.text?.toString().orEmpty()
        // Produk tidak ditampilkan di Transaksi sampai dicari; daftar lengkap ada di tombol "Lihat daftar lengkap produk".
        val found = if (query.isBlank()) emptyList() else ProductSearch.filter(products, query).take(MAX_PRODUCT_ROWS)
        r.gridProducts.removeAllViews()
        gridBadges.clear()
        gridStocks.clear()
        // Tanpa pencarian tidak ada teks apa pun; pesan hanya muncul bila memang kosong / tidak ditemukan.
        r.txtGridEmpty.isVisible = found.isEmpty() && (products.isEmpty() || query.isNotBlank())
        r.txtGridEmpty.text = if (products.isEmpty()) "Belum ada produk. Tambah dulu di menu Produk." else "Produk tidak ditemukan."
        found.chunked(2).forEach { pair ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 2f
                isBaselineAligned = false
            }
            pair.forEachIndexed { index, p ->
                line.addView(buildProductTile(p, r.gridProducts), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    topMargin = dp(8)
                    if (index == 0) marginEnd = dp(4) else marginStart = dp(4)
                })
            }
            if (pair.size == 1) {
                line.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(4) })
            }
            r.gridProducts.addView(line, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        refreshGridBadges()
    }

    private fun buildProductTile(p: Product, parent: ViewGroup): View {
        val t = ItemProductTileBinding.inflate(layoutInflater, parent, false)
        val errorColor = ContextCompat.getColor(this, R.color.status_error)
        t.txtTileName.text = p.name
        val unit = p.sellUnits().first()
        t.txtTilePrice.text = "Rp ${ReceiptFormatter.rupiah(p.priceForUnit(unit.unitQty, unit.price))}"
        val outOfStock = p.trackStock && p.stock <= 0
        t.txtTileStock.text = if (p.trackStock) "Stok ${(availableStock(p) - cartRencengOf(p.id)).coerceAtLeast(0)}" else ""
        gridStocks[p.id] = t.txtTileStock
        if (StockOps.isLow(p) || ExpiryOps.isExpired(p)) t.txtTileStock.setTextColor(errorColor)
        if (outOfStock) t.root.alpha = 0.5f
        bindProductPhoto(t.imgTilePhoto, p.id, 72)
        gridBadges[p.id] = t.txtTileBadge
        t.root.setOnClickListener {
            chooseSellUnit(p) { unitChosen -> addUnitToCart(p, unitChosen) }
        }
        t.root.setOnLongClickListener {
            val index = items.indexOfLast { it.productId == p.id }
            if (index >= 0) {
                CartOps.changeQty(items, index, -1)
                renderItems()
            } else {
                toast("${p.name} belum ada di keranjang")
            }
            true
        }
        return t.root
    }

    private fun refreshGridBadges() {
        gridStocks.forEach { (id, view) ->
            val gp = products.firstOrNull { it.id == id } ?: return@forEach
            if (gp.trackStock) view.text = "Stok ${(availableStock(gp) - cartRencengOf(id)).coerceAtLeast(0)}"
        }
        gridBadges.forEach { (id, badge) ->
            val qty = items.filter { it.productId == id }.sumOf { it.qty }
            badge.isVisible = qty > 0
            badge.text = qty.toString()
        }
    }

    /** Tombol uang cepat: Uang pas dan pembulatan ke atas (hanya untuk pembayaran tunai). */
    private fun updateQuickCash(remaining: Long) {
        val r = binding.sectionReceipt
        val show = PayMethod.isCash(payMethod) && remaining > 0L
        r.scrollQuickCash.isVisible = show
        if (!show) {
            r.layoutQuickCash.removeAllViews()
            r.layoutQuickCash.tag = null
            return
        }
        val options = sortedSetOf(remaining)
        listOf(1_000L, 5_000L, 10_000L, 50_000L, 100_000L).forEach { d ->
            options.add(((remaining + d - 1) / d) * d)
        }
        val shown = options.take(5)
        val key = shown.joinToString(",")
        if (r.layoutQuickCash.tag == key) return
        r.layoutQuickCash.tag = key
        r.layoutQuickCash.removeAllViews()
        shown.forEach { amount ->
            val chip = com.google.android.material.button.MaterialButton(
                this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = if (amount == remaining) "Uang pas" else ReceiptFormatter.rupiah(amount)
                setAllCaps(false)
                textSize = 13f
                insetTop = 0
                insetBottom = 0
                minWidth = 0
                setOnClickListener { r.inputPaid.setText(amount.toString()) }
            }
            r.layoutQuickCash.addView(chip, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(44)).apply { marginEnd = dp(8) })
        }
    }

    private fun updateTotals() {
        val r = binding.sectionReceipt
        val count = CartOps.totalQty(items)
        val pricing = currentPricing()
        val total = pricing.total
        r.txtTotalLabel.text = if (count > 0) "Total bayar · $count barang" else "Total bayar"
        val remaining = (total - pendingSalePrepaid).coerceAtLeast(0L)
        r.txtTotal.text = if (pendingSalePrepaid > 0L)
            "Rp ${ReceiptFormatter.rupiah(total)}\nDP: Rp ${ReceiptFormatter.rupiah(pendingSalePrepaid)} · Sisa: Rp ${ReceiptFormatter.rupiah(remaining)}"
        else "Rp ${ReceiptFormatter.rupiah(total)}"
        updateLoyaltyUi(pricing)
        val paid = parseNumber(r.inputPaid.text?.toString())
        r.txtChange.text = when {
            paid == null -> "Sisa bayar: Rp ${ReceiptFormatter.rupiah(remaining)}"
            paid < remaining -> "Uang bayar kurang Rp ${ReceiptFormatter.rupiah(remaining - paid)}"
            else -> "Kembalian: Rp ${ReceiptFormatter.rupiah(paid - remaining)}"
        }
        r.txtChange.setTextColor(
            ContextCompat.getColor(
                this,
                when {
                    paid == null -> R.color.text_primary
                    paid < remaining -> R.color.status_error
                    else -> R.color.status_ok
                }
            )
        )
        updateQuickCash(remaining)
        updateCartBar(count, total)
    }

    /**
     * Menerapkan aturan banding produk ke baris keranjang satuan dasar: tiap kelipatan
     * jumlah banding (mis. 3, 6, 9) harganya menjadi harga banding, sisanya harga biasa.
     */
    private fun applyBanding() {
        for (i in items.indices) {
            val item = items[i]
            val product = if (item.productId > 0L && item.unitQty <= 1) products.firstOrNull { it.id == item.productId } else null
            val rule = product?.takeIf { it.hasBanding }
            val bq = rule?.bandingQty ?: 0
            val bp = rule?.bandingPrice ?: 0L
            if (item.bundleQty != bq || item.bundlePrice != bp) items[i] = item.copy(bundleQty = bq, bundlePrice = bp)
        }
    }

    /** Mengatur jumlah barang di keranjang (0 = dihapus). Barang baru ditambahkan bila belum ada. */
    private fun setCartQty(name: String, price: Long, qty: Int, cost: Long, productId: Long = 0L, unitQty: Int = 1) {
        val index = items.indexOfFirst { it.name == name && it.price == price && it.productId == productId && it.unitQty == unitQty }
        if (index >= 0) {
            val product = products.firstOrNull { it.id == productId }
            val baseUnitPrice = product?.sellUnits()?.firstOrNull { it.unitQty == unitQty }?.price ?: price
            val tierPrice = if (product != null) product.priceForUnit(unitQty, baseUnitPrice) else price
            if (qty <= 0) items.removeAt(index)
            else items[index] = items[index].copy(qty = qty.coerceAtMost(CartOps.MAX_QTY), price = tierPrice)
        } else if (qty > 0) {
            val product = products.firstOrNull { it.id == productId }
            val baseUnitPrice = product?.sellUnits()?.firstOrNull { it.unitQty == unitQty }?.price ?: price
            val tierPrice = if (product != null) product.priceForUnit(unitQty, baseUnitPrice) else price
            CartOps.add(items, name, tierPrice, qty, cost, productId, unitQty)
        }
    }

    /** Total renceng produk [productId] di keranjang (semua baris: renceng, pack, dus). */
    private fun cartRencengOf(productId: Long): Int =
        items.filter { it.productId == productId }
            .sumOf { it.qty.toLong() * it.unitQty.coerceAtLeast(1) }
            .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    /** Ringkasan isi keranjang untuk satu produk, mis. "2 renceng, 1 pack". */
    private fun cartSummaryOf(p: Product): String =
        items.filter { it.productId == p.id }
            .joinToString(", ") { "${it.qty} ${p.unitLabelOf(it.unitQty).lowercase()}" }

    /** Menambah [qty] ke keranjang dalam renceng jual [unit], dengan pengecekan stok & kedaluwarsa. */
    private fun addUnitToCart(p: Product, unit: SellUnit, qty: Int = 1, after: (Int) -> Unit = {}) {
        val name = unit.cartName(p)
        val existingItem = items.firstOrNull { it.name == name && it.productId == p.id && it.unitQty == unit.unitQty }
        val current = existingItem?.qty ?: 0
        withStockCheck(p, current, current + qty, unit.unitQty) {
            val combined = (current + qty).coerceAtMost(CartOps.MAX_QTY)
            val finalPrice = p.priceForUnit(unit.unitQty, unit.price)
            if (existingItem != null && existingItem.price != finalPrice) {
                items.remove(existingItem)
                CartOps.add(items, name, finalPrice, combined, unit.cost, p.id, unit.unitQty)
            } else {
                CartOps.add(items, name, finalPrice, qty, unit.cost, p.id, unit.unitQty)
            }
            renderItems()
            announceCartAddition(name, qty, finalPrice)
            after(combined)
        }
    }

    /** Ikon kubus 3D sesuai jual: Renceng biru, Pack hijau, Dus oranye. */
    /** Gambar teks 3D sesuai satuan jual: RENCENG / SATUAN (biru), PACK (hijau), DUS (oranye). */
    private fun unitTextRes(label: String): Int = when (label) {
        SellUnit.PACK -> R.drawable.unit3d_pack
        SellUnit.DUS -> R.drawable.unit3d_dus
        else -> if (StoreType.isGrosir) R.drawable.unit3d_pcs else R.drawable.unit3d_satuan
    }

    /** Produk dengan pack/dus: tanya dulu dijual dalam renceng apa. Produk biasa langsung renceng. */
    private fun chooseSellUnit(p: Product, onChosen: (SellUnit) -> Unit) {
        val units = p.sellUnits()
        if (units.size == 1) { onChosen(units[0]); return }
        val labels = units.map { u ->
            val salePrice = p.priceForUnit(u.unitQty, u.price)
            val inCart = CartOps.qtyOf(items, u.cartName(p), salePrice, p.id, u.unitQty)
            "${u.label}  •  Rp ${ReceiptFormatter.rupiah(salePrice)}" + if (inCart > 0) "  •  di keranjang ×$inCart" else ""
        }
        // Baris biasa (bukan ListView) agar semua pilihan renceng terlihat tanpa perlu digulir.
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(8))
        }
        val ripple = TypedValue().also { theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true) }
        val dialog = MaterialAlertDialogBuilder(this).setView(column).setNegativeButton("Batal", null).create()
        units.forEachIndexed { index, unit ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(20), dp(10), dp(20), dp(10))
                setBackgroundResource(ripple.resourceId)
                isClickable = true
                isFocusable = true
                setOnClickListener { dialog.dismiss(); onChosen(unit) }
            }
            // Teks 3D (RENCENG / PACK / DUS) dalam kotak lebar tetap supaya rincian harga lurus.
            row.addView(ImageView(this).apply {
                setImageResource(unitTextRes(unit.label))
                scaleType = ImageView.ScaleType.FIT_START
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(92), dp(30)))
            val textColumn = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            textColumn.addView(TextView(this).apply {
                text = labels[index].removePrefix(unit.label).trimStart(' ', '•')
                    .let { if (it.isBlank()) labels[index] else it.trim() }
                textSize = 15f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            })
            // Stok tersedia dalam satuan ini (stok disimpan dalam satuan dasar, dibagi isi satuan).
            if (p.trackStock) {
                // Stok sisa = stok tersedia dikurangi isi keranjang (semua satuan produk ini), lalu dibagi isi satuan.
                // Barang dihapus dari keranjang -> otomatis kembali ke stok awal.
                val remainingBase = (availableStock(p) - cartRencengOf(p.id)).coerceAtLeast(0)
                val unitStock = remainingBase / unit.unitQty.coerceAtLeast(1)
                val low = unitStock <= StockOps.LOW_STOCK
                textColumn.addView(TextView(this).apply {
                    text = "Stok $unitStock ${unit.label}"
                    textSize = 13f
                    setTextColor(ContextCompat.getColor(this@MainActivity, if (low) R.color.status_error else R.color.status_ok))
                })
            }
            row.addView(textColumn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) })
            column.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        // Judul cukup nama produk.
        dialog.showWithTopClose(p.name)
    }

    /** Ketuk angka jumlah di daftar barang → ketik jumlah langsung. */
    private fun askQuantity(index: Int) {
        val item = items.getOrNull(index) ?: return
        askNumber("Jumlah ${item.name}", item.qty) { qty ->
            withStockCheck(item, qty) {
                setCartQty(item.name, item.price, qty, item.cost, item.productId, item.unitQty)
                renderItems()
            }
        }
    }

    private fun askNumber(
        title: String,
        initial: Int,
        message: String = "Isi 0 untuk menghapus barang dari daftar.",
        onResult: (Int) -> Unit
    ) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            imeOptions = EditorInfo.IME_ACTION_DONE
            filters = arrayOf<InputFilter>(InputFilter.LengthFilter(5))
            setText(initial.toString())
            selectAll()
        }
        val pad = dp(24)
        val container = FrameLayout(this).apply {
            setPadding(pad, dp(8), pad, 0)
            addView(input)
        }
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setView(container)
            .setPositiveButton("OK") { _, _ ->
                val value = input.text?.toString()?.trim()?.toIntOrNull()
                if (value != null) onResult(value)
            }
            .setNegativeButton("Batal", null)
            .create()
        input.setOnEditorActionListener { _, _, _ ->
            dialog.getButton(DialogInterface.BUTTON_POSITIVE)?.performClick()
            true
        }
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        dialog.showWithTopClose()
        input.requestFocus()
    }

    /** Pilih produk dari daftar: ketuk = tambah 1, tekan lama = ketik jumlah. */
    private fun showProductPicker() {
        if (products.isEmpty()) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Belum ada produk")
                .setMessage(
                    "Masukkan dulu produk toko di menu Produk. Setelah itu, saat ada pembeli " +
                        "cukup pilih produknya di sini tanpa mengetik lagi."
                )
                .setPositiveButton("Buka Produk") { _, _ -> openPage(Page.PRODUCTS) }
                .setNegativeButton("Nanti", null)
                .show()
            return
        }

        val pkb = DialogProductPickerBinding.inflate(layoutInflater)
        var shown: List<Product> = emptyList()
        val adapter = object : ArrayAdapter<Product>(this, R.layout.row_product_picker, mutableListOf()) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                val view = convertView ?: layoutInflater.inflate(R.layout.row_product_picker, parent, false)
                val p = getItem(position)
                if (p != null) {
                    val inCart = cartRencengOf(p.id)
                    val remaining = (availableStock(p) - inCart).coerceAtLeast(0)
                    val name = view.findViewById<TextView>(R.id.txtPickerProductName)
                    val price = view.findViewById<TextView>(R.id.txtPickerProductPrice)
                    val stock = view.findViewById<TextView>(R.id.txtPickerProductStock)
                    val cart = view.findViewById<TextView>(R.id.txtPickerProductCart)
                    val photo = view.findViewById<ImageView>(R.id.imgPickerProduct)
                    if (!bindProductPhoto(photo, p.id, 52)) {
                        // Baris dipakai ulang oleh daftar: kembalikan ke ikon bawaan bila produk tanpa gambar.
                        photo.setImageResource(R.drawable.ic_row_box)
                        photo.scaleType = ImageView.ScaleType.FIT_CENTER
                        photo.clipToOutline = false
                    }
                    name.text = p.name
                    // Harga tiap renceng ditampilkan per baris agar daftar pilih produk tidak melebar.
                    price.text = p.sellUnits().joinToString("\n") { unit ->
                        val sale = p.priceForUnit(unit.unitQty, unit.price)
                        "${unit.label} Rp. ${ReceiptFormatter.rupiah(sale)}"
                    }
                    stock.text = if (p.trackStock) "Stok: ${StockOps.formatQuantity(p, remaining)}" else "Stok tidak dibatasi"
                    stock.visibility = View.VISIBLE
                    cart.text = if (inCart > 0) "Di keranjang: ${cartSummaryOf(p)}" else ""
                    cart.visibility = if (inCart > 0) View.VISIBLE else View.GONE
                    val low = p.trackStock && remaining <= StockOps.LOW_STOCK
                    stock.setTextColor(ContextCompat.getColor(this@MainActivity,
                        if (low) R.color.status_error else R.color.text_secondary))
                    view.alpha = 1f
                }
                return view
            }
        }
        pkb.listPicker.adapter = adapter

        fun refresh() {
            shown = ProductSearch.filter(products, pkb.inputPickerSearch.text?.toString().orEmpty())
            adapter.clear()
            adapter.addAll(shown)
            pkb.txtPickerEmpty.isVisible = shown.isEmpty()
            val count = CartOps.totalQty(items)
            pkb.txtPickerInfo.text = if (count == 0) {
                "Ketuk = tambah 1  •  Tekan lama = ketik jumlah" + if (StoreType.isGrosir) "  •  Produk grosir: pilih Pcs/Pack/Dus" else ""
            } else {
                "Keranjang: $count barang  •  Total Rp ${ReceiptFormatter.rupiah(items.sumOf { it.subtotal })}"
            }
        }

        pkb.listPicker.setOnItemClickListener { _, _, position, _ ->
            val p = shown.getOrNull(position) ?: return@setOnItemClickListener
            chooseSellUnit(p) { unit ->
                addUnitToCart(p, unit) { refresh() }
            }
        }
        pkb.listPicker.setOnItemLongClickListener { _, _, position, _ ->
            val p = shown.getOrNull(position) ?: return@setOnItemLongClickListener false
            chooseSellUnit(p) { unit ->
                val name = unit.cartName(p)
                val salePrice = p.priceForUnit(unit.unitQty, unit.price)
                val current = CartOps.qtyOf(items, name, salePrice, p.id, unit.unitQty)
                askNumber("Jumlah ${unit.cartName(p)}", if (current > 0) current else 1) { qty ->
                    withStockCheck(p, current, qty, unit.unitQty) {
                        setCartQty(name, salePrice, qty, unit.cost, p.id, unit.unitQty)
                        renderItems()
                        refresh()
                    }
                }
            }
            true
        }
        pkb.inputPickerSearch.doAfterTextChanged { refresh() }
        refresh()

        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih produk")
            .setView(pkb.root)
            .setPositiveButton("Selesai", null)
            .show()
    }

    /** Membuka pengenalan suara Android berbahasa Indonesia untuk input produk transaksi. */
    private fun startVoiceProductInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Sebutkan jumlah, nama produk, dan satuan. Contoh: satu pack jambu biji")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        try {
            voiceProductLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            toast("Pengenalan suara tidak tersedia di perangkat ini.")
        }
    }

    /** Mencocokkan ucapan kasir dengan produk tersimpan dan langsung menambahkannya ke keranjang. */
    private fun addVoiceProductToCart(rawSpeech: String) {
        val speech = rawSpeech.lowercase(Locale("id", "ID"))
        val qtyMatch = Regex("\\b(\\d+)\\b").find(speech)
        val qtyWord = listOf("satu" to 1, "dua" to 2, "tiga" to 3, "empat" to 4, "lima" to 5,
            "enam" to 6, "tujuh" to 7, "delapan" to 8, "sembilan" to 9, "sepuluh" to 10)
        val qty = qtyMatch?.groupValues?.get(1)?.toIntOrNull()
            ?: qtyWord.firstOrNull { Regex("\\b${it.first}\\b").containsMatchIn(speech) }?.second ?: 1
        val unitWord = when {
            Regex("\\b(dus|kardus)\\b").containsMatchIn(speech) -> SellUnit.DUS
            Regex("\\b(pack|pak)\\b").containsMatchIn(speech) -> SellUnit.PACK
            else -> ""
        }
        val cleaned = speech
            .replace(Regex("\\b\\d+\\b"), " ")
            .replace(Regex("\\b(satu|dua|tiga|empat|lima|enam|tujuh|delapan|sembilan|sepuluh|pcs|buah|pack|pak|dus|kardus|marimas)\\b"), " ")
            .replace(Regex("[^a-z0-9 ]"), " ").replace(Regex("\\s+"), " ").trim()
        val tokens = cleaned.split(" ").filter { it.length >= 2 }.toSet()
        val ranked = products.map { product ->
            val nameTokens = product.name.lowercase(Locale("id", "ID")).split(Regex("[^a-z0-9]+"))
                .filter { it.length >= 2 }.toSet()
            product to nameTokens.intersect(tokens).size
        }.filter { it.second > 0 }.sortedByDescending { it.second }
        val product = ranked.firstOrNull()?.first
        if (product == null || (ranked.size > 1 && ranked[0].second == ranked[1].second)) {
            toast("Produk belum cocok: \"$rawSpeech\". Silakan cari manual.")
            binding.sectionReceipt.inputGridSearch.setText(cleaned)
            return
        }
        val matchingUnit = product.sellUnits().firstOrNull { unit ->
            when (unitWord) {
                SellUnit.PACK -> unit.label.equals(SellUnit.PACK, true)
                SellUnit.DUS -> unit.label.equals(SellUnit.DUS, true)
                else -> unit.unitQty == 1
            }
        }
        if (matchingUnit == null) {
            toast("Satuan $unitWord tidak tersedia untuk ${product.name}.")
            chooseSellUnit(product) { addUnitToCart(product, it, qty) }
        } else {
            addUnitToCart(product, matchingUnit, qty) {
                toast("$qty ${matchingUnit.label} ${product.name} masuk keranjang")
            }
        }
    }

    /** Scan barcode barang dengan kamera HP lalu masukkan ke daftar belanja. */
    private fun scanToCart() {
        startScan("Arahkan kamera ke barcode barang") { code ->
            val product = ProductSearch.findByBarcode(products, code)
            if (product != null) {
                addScannedToCart(product)
            } else {
                MaterialAlertDialogBuilder(this)
                    .setTitle("Barcode belum terdaftar")
                    .setMessage("Barcode $code belum ada di daftar produk.\nDaftarkan sebagai produk baru sekarang?")
                    .setPositiveButton("Daftarkan") { _, _ ->
                        showProductDialog(null, code) { saved -> addScannedToCart(saved) }
                    }
                    .setNegativeButton("Batal", null)
                    .showWithTopClose()
            }
        }
    }

    private fun addScannedToCart(product: Product) {
        // Barcode/QR yang sama dipakai semua renceng, jadi produk grosir ditanya dulu pilihannya.
        chooseSellUnit(product) { unit ->
            addUnitToCart(product, unit) { qty ->
                Snackbar.make(binding.root, "${unit.cartName(product)} ditambahkan (jumlah: $qty)", Snackbar.LENGTH_LONG)
                    .setAction("Scan lagi") { scanToCart() }
                    .show()
            }
        }
    }

    // ---------- Scan barcode (kamera HP) ----------

    private fun startScan(prompt: String, onResult: (String) -> Unit) {
        val options = ScanOptions()
            .setPrompt("$prompt\nTombol volume atas = senter nyala, bawah = mati")
            .setBeepEnabled(true)
            .setOrientationLocked(false)
        scanCallback = onResult
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            launchScanner(options)
        } else {
            pendingScanOptions = options
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchScanner(options: ScanOptions) {
        try {
            scanLauncher.launch(options)
        } catch (e: Exception) {
            scanCallback = null
            showError("Kamera tidak bisa dibuka: ${e.message}")
        }
    }

    // ---------- Halaman Produk ----------

    private fun setupProducts() {
        val pr = binding.sectionProducts
        pr.btnAddProduct.setOnClickListener { showProductDialog(null) }
        pr.btnBatchCode.setOnClickListener { showBatchCodeDialog() }
        pr.btnDuplicateProduct.setOnClickListener { showDuplicateProductPicker() }
        pr.btnScanProduct.setOnClickListener {
            startScan("Scan barcode produk yang mau didaftarkan") { code ->
                val existing = ProductSearch.findByBarcode(products, code)
                if (existing != null) {
                    toast("Produk ini sudah terdaftar: ${existing.name}")
                    showProductDialog(existing)
                } else {
                    showProductDialog(null, code)
                }
            }
        }
        pr.inputProductSearch.doAfterTextChanged { renderProducts() }
        pr.btnCategory.setOnClickListener { showCategoryDialog() }
        pr.btnToggleProducts.setOnClickListener {
            if (prefs.showProductList || prefs.productNameStockOnly) {
                prefs.showProductList = false
                prefs.productNameStockOnly = false
            } else {
                prefs.showProductList = true
            }
            renderProducts()
        }
        pr.btnToggleProductNameStock.setOnClickListener {
            if (prefs.productNameStockOnly) {
                // Kembali ke kartu lengkap.
                prefs.productNameStockOnly = false
                prefs.showProductList = true
            } else {
                prefs.productNameStockOnly = true
                prefs.showProductList = false
            }
            renderProducts()
        }
        pr.btnToggleProductLayout.setOnClickListener {
            prefs.productListMode = !prefs.productListMode
            renderProducts()
        }
        pr.btnToggleProductSelection.setOnClickListener {
            productSelectionMode = !productSelectionMode
            selectedProductIds.clear()
            renderProducts()
        }
        pr.btnSelectAllProducts.setOnClickListener {
            selectedProductIds.clear()
            selectedProductIds.addAll(visibleProducts().map { it.id })
            renderProducts()
        }
        pr.btnDeleteSelectedProducts.setOnClickListener {
            deleteProductsInBulk(selectedProductIds.toSet(), "produk yang dipilih")
        }
        pr.btnDeleteAllProducts.setOnClickListener {
            if (products.isEmpty()) { toast("Belum ada produk untuk dihapus"); return@setOnClickListener }
            deleteProductsInBulk(products.map { it.id }.toSet(), "SEMUA ${products.size} produk")
        }
        renderProducts()
    }

    /** Hapus produk terpilih sekaligus; hanya daftar produk aktif yang berubah, bukan riwayat transaksi. */
    private fun deleteProductsInBulk(ids: Set<Long>, description: String) {
        val targets = products.filter { it.id in ids }
        if (targets.isEmpty()) { toast("Belum ada produk yang dipilih"); return }
        MaterialAlertDialogBuilder(this)
            .setTitle("Konfirmasi hapus produk")
            .setMessage("Yakin menghapus $description (${targets.size} produk)?\n\nRiwayat transaksi dan laporan penjualan tidak akan dihapus. Produk yang dihapus tidak bisa dikembalikan kecuali dari backup.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus ${targets.size} produk") { _, _ ->
                requireOwnerPin("Verifikasi pemilik untuk menghapus ${targets.size} produk.", "delete_product") {
                    try {
                        val removed = productStore.deleteMany(targets.map { it.id }.toSet())
                        targets.forEach { productImageStore.delete(it.id) }
                        selectedProductIds.removeAll(targets.map { it.id }.toSet())
                        productSelectionMode = false
                        products = productStore.all()
                        expandedProductIds.removeAll(targets.map { it.id }.toSet())
                        renderProducts()
                        LocalBackup.autoBackup(this)
                        toast("$removed produk berhasil dihapus")
                    } catch (e: Exception) {
                        showError("Gagal menghapus produk: ${e.message}")
                    }
                }
            }
            .showWithTopClose()
    }

    /** Pilih produk yang mau diduplikat: cari dulu, produk baru tampil setelah dicari. */
    private fun showDuplicateProductPicker() {
        if (products.isEmpty()) { toast("Belum ada produk untuk diduplikat."); return }
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(8), dp(22), dp(4)) }
        val search = EditText(this).apply {
            hint = "Cari produk yang mau diduplikat"
            setSingleLine(true)
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
        }
        val info = TextView(this).apply {
            textSize = 13f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, dp(10), 0, dp(6))
        }
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        column.addView(search)
        column.addView(info)
        column.addView(results)
        val dialog = MaterialAlertDialogBuilder(this)
            .setView(ScrollView(this).apply { addView(column) })
            .setNegativeButton("Batal", null)
            .create()
        fun render() {
            val q = search.text?.toString().orEmpty()
            results.removeAllViews()
            if (q.isBlank()) {
                info.text = "Ketik nama atau barcode produk. Produk tampil setelah dicari."
                return
            }
            val found = ProductSearch.filter(products, q)
            info.text = if (found.isEmpty()) "Produk tidak ditemukan." else "Ketuk produk yang mau diduplikat:"
            val ripple = TypedValue().also { theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true) }
            found.take(20).forEach { p ->
                results.addView(TextView(this).apply {
                    text = buildString {
                        append(p.name).append("\nRp. ").append(ReceiptFormatter.rupiah(p.listPrice))
                        if (p.barcode.isNotEmpty()) append("  •  ").append(p.barcode)
                    }
                    textSize = 14f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                    setPadding(dp(8), dp(10), dp(8), dp(10))
                    setBackgroundResource(ripple.resourceId)
                    isClickable = true
                    setOnClickListener {
                        dialog.dismiss()
                        showProductDialog(null, duplicateFrom = p) { saved ->
                            // Kosongkan pencarian (jangan diisi nama produk) dan tampilkan seluruh daftar,
                            // supaya produk baru terlihat bersama produk lain.
                            binding.sectionProducts.inputProductSearch.setText("")
                            prefs.showProductList = true
                            renderProducts()
                        }
                    }
                })
            }
        }
        search.doAfterTextChanged { render() }
        render()
        dialog.showWithTopClose("Duplikat produk", R.drawable.btn3d_box_add)
    }

    /** Potong gambar produk menjadi persegi: geser & cubit untuk mengatur, lalu "Pakai". */
    private fun showProductCropDialog(source: Bitmap, onDone: (File) -> Unit) {
        val cropView = SquareCropView(this).apply { setBitmap(source) }
        val hint = TextView(this).apply {
            text = "Geser dan cubit untuk mengatur area gambar"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, dp(8), 0, 0)
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(4))
            addView(cropView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(340)))
            addView(hint, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        val dialog = MaterialAlertDialogBuilder(this)
            .setView(column)
            .setPositiveButton("Pakai", null)
            .setNegativeButton("Batal", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val cropped = cropView.getCropped(ProductImageStore.MAX_SIDE)
                if (cropped == null) {
                    toast("Gagal memotong gambar")
                    return@setOnClickListener
                }
                runCatching { productImageStore.saveCropped(cropped) }
                    .onSuccess { file ->
                        dialog.dismiss()
                        onDone(file)
                    }
                    .onFailure { toast("Gagal menyimpan gambar: ${it.message}") }
            }
        }
        dialog.setOnDismissListener { if (!source.isRecycled) source.recycle() }
        dialog.showWithTopClose("Potong gambar", R.drawable.btn3d_photo)
    }

    private fun launchProductPhotoCamera() {
        try {
            val file = File(cacheDir, "product_capture_${System.currentTimeMillis()}.jpg")
            pendingProductPhotoCameraFile = file
            productPhotoCameraLauncher.launch(FileProvider.getUriForFile(this, "$packageName.fileprovider", file))
        } catch (e: Exception) {
            pendingProductPhotoCameraFile = null
            pendingProductPhotoCallback = null
            showError("Kamera tidak bisa dibuka: ${e.message}")
        }
    }

    /** Pilih sumber gambar produk (kamera / galeri). Hasilnya sudah dikompres: [onReady] menerima file sementara. */
    private fun chooseProductPhoto(onReady: (File) -> Unit) {
        showIconChoiceDialog(
            "Gambar produk", R.drawable.btn3d_photo,
            listOf(
                "Ambil foto dengan kamera" to R.drawable.btn3d_camera,
                "Pilih dari galeri" to R.drawable.btn3d_photo
            )
        ) { which ->
            pendingProductPhotoCallback = onReady
            if (which == 0) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    launchProductPhotoCamera()
                } else {
                    productPhotoPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            } else {
                productPhotoGalleryLauncher.launch("image/*")
            }
        }
    }

    /** Dialog pilihan dengan ikon 3D di tiap baris (mis. Ambil foto, Pilih dari galeri, Hapus foto). */
    private fun showIconChoiceDialog(
        title: String,
        titleIcon: Int,
        options: List<Pair<String, Int>>,
        onPick: (Int) -> Unit
    ) {
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(8))
        }
        val ripple = TypedValue().also { theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true) }
        val dialog = MaterialAlertDialogBuilder(this).setView(column).setNegativeButton("Batal", null).create()
        options.forEachIndexed { index, option ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(8), dp(8), dp(8), dp(8))
                setBackgroundResource(ripple.resourceId)
                isClickable = true
                isFocusable = true
            }
            row.addView(ImageView(this).apply {
                setImageResource(option.second)
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(40)).apply { marginEnd = dp(14) })
            row.addView(TextView(this).apply {
                text = option.first
                textSize = 16f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.setOnClickListener { dialog.dismiss(); onPick(index) }
            column.addView(row)
        }
        dialog.showWithTopClose(title, titleIcon)
    }

    /** Menampilkan gambar produk (bila ada) pada [view] dengan sudut membulat; bila tidak ada, ikon bawaan dibiarkan. */
    private fun bindProductPhoto(view: ImageView, productId: Long, thumbDp: Int, radiusDp: Int = 10): Boolean {
        val bmp = productImageStore.thumbnail(productId, dp(thumbDp)) ?: return false
        view.clearColorFilter()
        view.setImageBitmap(bmp)
        view.scaleType = ImageView.ScaleType.CENTER_CROP
        val radius = dp(radiusDp).toFloat()
        view.outlineProvider = object : android.view.ViewOutlineProvider() {
            override fun getOutline(v: View, outline: android.graphics.Outline) {
                outline.setRoundRect(0, 0, v.width, v.height, radius)
            }
        }
        view.clipToOutline = true
        return true
    }

    private fun showProductPhoto(p: Product) {
        val file = productImageStore.fileOf(p.id)
        val bmp = if (file.exists()) android.graphics.BitmapFactory.decodeFile(file.absolutePath) else null
        if (bmp == null) { toast("Produk ini belum punya gambar"); return }
        val image = ImageView(this).apply {
            setImageBitmap(bmp)
            adjustViewBounds = true
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        MaterialAlertDialogBuilder(this).setTitle(p.name).setView(image)
            .setPositiveButton("Tutup", null).show()
    }

    /** Membuat satu kartu produk (foto, nama, stok, harga per renceng jual, barcode, kedaluwarsa). */
    /** Produk yang kartunya sedang terbuka; disimpan agar tetap terbuka saat daftar digambar ulang. */
    private val expandedProductIds = mutableSetOf<Long>()

    /** Buka/tutup rincian kartu produk dengan geser ke bawah / ke atas. */
    private fun setProductCardExpanded(details: View, chevron: View, expand: Boolean, animate: Boolean) {
        val targetRotation = if (expand) -90f else 90f
        details.animate().cancel()
        (details.tag as? android.animation.ValueAnimator)?.cancel()
        if (!animate) {
            details.isVisible = expand
            details.layoutParams = details.layoutParams.apply { height = ViewGroup.LayoutParams.WRAP_CONTENT }
            chevron.rotation = targetRotation
            return
        }
        chevron.animate().rotation(targetRotation).setDuration(220L).start()
        val host = details.parent as View
        val width = (host.width - host.paddingLeft - host.paddingRight).coerceAtLeast(1)
        val full = run {
            details.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            details.measuredHeight
        }
        val from = if (expand) 0 else details.height.takeIf { details.isVisible } ?: full
        val to = if (expand) full else 0
        if (expand) {
            details.layoutParams = details.layoutParams.apply { height = 0 }
            details.isVisible = true
        }
        val animator = android.animation.ValueAnimator.ofInt(from, to).apply {
            duration = 240L
            interpolator = android.view.animation.DecelerateInterpolator()
            addUpdateListener { a ->
                details.layoutParams = details.layoutParams.apply { height = a.animatedValue as Int }
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                private var cancelled = false
                override fun onAnimationCancel(animation: android.animation.Animator) { cancelled = true }
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (cancelled) return
                    details.layoutParams = details.layoutParams.apply { height = ViewGroup.LayoutParams.WRAP_CONTENT }
                    if (!expand) details.isVisible = false
                }
            })
        }
        details.tag = animator
        animator.start()
    }

    /** Baris ringkas produk: hanya nama dan stok. Ketuk = ubah produk, tahan = tambah stok. */
    private fun buildProductNameStockRow(p: Product): View {
        val alertRed = ContextCompat.getColor(this, R.color.status_error)
        val okGreen = ContextCompat.getColor(this, R.color.status_ok)
        val low = StockOps.isLow(p) || ExpiryOps.isExpired(p)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setBackgroundResource(R.drawable.bg_product_card)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            isClickable = true
            isFocusable = true
        }
        row.addView(TextView(this).apply {
            text = p.name
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(if (low) alertRed else ContextCompat.getColor(this@MainActivity, R.color.text_primary))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) })
        row.addView(TextView(this).apply {
            if (p.trackStock) {
                text = StockOps.formatQuantityLines(p, p.stock).replace("\n", " + ")
                setTextColor(if (StockOps.isLow(p)) alertRed else okGreen)
            } else {
                text = "Tidak dihitung"
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.status_off))
            }
            textSize = 13f
            gravity = android.view.Gravity.END
            setTypeface(typeface, Typeface.BOLD)
            // Stok secukupnya saja (maks. separuh lebar layar) agar nama produk mendapat ruang selebar mungkin.
            maxWidth = (resources.displayMetrics.widthPixels * 0.5f).toInt()
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        row.setOnClickListener { showProductDialog(p) }
        row.setOnLongClickListener { showRestockDialog(p); true }
        return row
    }

    /** Akses cepat ke isi kartu produk; id sama di tampilan grid maupun daftar. */
    private class ProductCardViews(val root: View) {
        val imgCardPhoto: ImageView = root.findViewById(R.id.imgCardPhoto)
        val txtCardName: TextView = root.findViewById(R.id.txtCardName)
        val txtCardPrice: TextView = root.findViewById(R.id.txtCardPrice)
        val imgCardBarcode: ImageView = root.findViewById(R.id.imgCardBarcode)
        val txtCardStock: TextView = root.findViewById(R.id.txtCardStock)
        val txtCardExpiryChip: TextView = root.findViewById(R.id.txtCardExpiryChip)
        val imgCardChevron: ImageView = root.findViewById(R.id.imgCardChevron)
        val cardDetails: View = root.findViewById(R.id.cardDetails)
        val cardUnitsContainer: LinearLayout = root.findViewById(R.id.cardUnitsContainer)
        val txtCardBarcode: TextView = root.findViewById(R.id.txtCardBarcode)
        val cardExpiryBlock: View = root.findViewById(R.id.cardExpiryBlock)
        val txtCardExpiryPill: TextView = root.findViewById(R.id.txtCardExpiryPill)
        val txtCardCostChip: TextView = root.findViewById(R.id.txtCardCostChip)
        val checkCardSelect: CheckBox = root.findViewById(R.id.checkCardSelect)
        val btnCardEdit: View = root.findViewById(R.id.btnCardEdit)
    }

    private val barcodeStripCache = android.util.LruCache<String, Bitmap>(80)

    /** Gambar garis barcode kecil untuk hiasan kartu produk; null bila isinya kosong/tidak bisa digambar. */
    private fun barcodeStrip(code: String): Bitmap? {
        val text = code.trim()
        if (text.isEmpty()) return null
        val color = ContextCompat.getColor(this, R.color.text_primary)
        val key = "$text|$color"
        barcodeStripCache.get(key)?.let { return it }
        return try {
            val writer = com.google.zxing.MultiFormatWriter()
            val format = if (text.length == 13 && text.all { it.isDigit() }) com.google.zxing.BarcodeFormat.EAN_13
            else com.google.zxing.BarcodeFormat.CODE_128
            val matrix = try {
                writer.encode(text, format, 300, 1)
            } catch (e: Exception) {
                writer.encode(text, com.google.zxing.BarcodeFormat.CODE_128, 300, 1)
            }
            val w = matrix.width
            val h = 24
            val row = IntArray(w) { x -> if (matrix.get(x, 0)) color else android.graphics.Color.TRANSPARENT }
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            for (y in 0 until h) bmp.setPixels(row, 0, w, 0, y, w, 1)
            barcodeStripCache.put(key, bmp)
            bmp
        } catch (e: Exception) {
            null
        }
    }

    /** Risiko harga jual setelah modal naik: 0 = aman, 1 = untung tipis (< 3% dari modal), 2 = rugi / impas. */
    private fun costAlertRisk(p: Product): Int {
        var risk = 0
        p.sellUnits().forEach { u ->
            if (u.cost <= 0L) return@forEach
            val profit = p.priceForUnit(u.unitQty, u.price) - u.cost
            risk = maxOf(risk, when {
                profit <= 0L -> 2
                profit * 100L < u.cost * 3L -> 1
                else -> 0
            })
        }
        return risk
    }

    /** Rincian per satuan untuk produk bertanda "harga beli naik": modal lama → baru, harga jual, untung/rugi. */
    private fun costAlertLines(p: Product): List<String> {
        val units = p.raisedCostUnits().ifEmpty { p.sellUnits().filter { it.cost > 0L } }
        return units.map { u ->
            val sale = p.priceForUnit(u.unitQty, u.price)
            val profit = sale - u.cost
            val prev = p.prevCostOf(u)
            val modal = if (prev > 0L && prev != u.cost) "modal Rp ${ReceiptFormatter.rupiah(prev)} → Rp ${ReceiptFormatter.rupiah(u.cost)}"
            else "modal Rp ${ReceiptFormatter.rupiah(u.cost)}"
            val result = when {
                profit < 0L -> "RUGI Rp ${ReceiptFormatter.rupiah(-profit)}"
                profit == 0L -> "tanpa untung"
                else -> "untung Rp ${ReceiptFormatter.rupiah(profit)} (${"%.1f".format(Locale.US, profit * 100.0 / u.cost).replace('.', ',')}%)"
            }
            "${u.label}: $modal\nHarga jual Rp ${ReceiptFormatter.rupiah(sale)} · $result"
        }
    }

    private fun buildProductCard(p: Product, parent: ViewGroup, listMode: Boolean = false): View {
        val c = ProductCardViews(
            layoutInflater.inflate(if (listMode) R.layout.item_product_card_list else R.layout.item_product_card, parent, false)
        )
        val alertRed = ContextCompat.getColor(this, R.color.status_error)
        val okGreen = ContextCompat.getColor(this, R.color.status_ok)
        val warnColor = ContextCompat.getColor(this, R.color.status_warn)
        val lowOrExpired = StockOps.isLow(p) || ExpiryOps.isExpired(p)

        c.txtCardName.text = p.name
        if (lowOrExpired) c.txtCardName.setTextColor(alertRed)

        // Harga: satuan jual pertama (Pcs; atau Pack/Dus bila itu yang dijual). Bila ada beberapa satuan, nama satuan ikut tampil kecil.
        val units = p.sellUnits()
        val firstUnit = units.firstOrNull()
        val shownPrice = firstUnit?.let { p.priceForUnit(it.unitQty, it.price) } ?: p.price
        val priceText = "Rp ${ReceiptFormatter.rupiah(shownPrice)}"
        c.txtCardPrice.text = if (firstUnit != null && units.size > 1) {
            android.text.SpannableString("$priceText / ${firstUnit.label}").apply {
                setSpan(android.text.style.RelativeSizeSpan(0.7f), priceText.length, length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(
                    android.text.style.ForegroundColorSpan(ContextCompat.getColor(this@MainActivity, R.color.text_secondary)),
                    priceText.length, length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        } else priceText

        // Stok gabungan ditampilkan sebagai Dus + Pack + sisa satuan dasar.
        if (!p.trackStock) {
            c.txtCardStock.text = "Stok tidak dihitung"
            c.txtCardStock.setTextColor(ContextCompat.getColor(this, R.color.status_off))
        } else {
            c.txtCardStock.text = StockOps.formatQuantityLines(p, p.stock).replace("\n", " + ")
            c.txtCardStock.setTextColor(if (StockOps.isLow(p)) alertRed else okGreen)
        }

        // Harga per renceng jual
        c.cardUnitsContainer.removeAllViews()
        units.forEach { unit ->
            val u = ItemProductUnitBinding.inflate(layoutInflater, c.cardUnitsContainer, false)
            u.imgUnitIcon.setImageResource(unitTextRes(unit.label))
            val salePrice = p.priceForUnit(unit.unitQty, unit.price)
            u.txtUnitLabel.text = unit.label
            u.txtUnitPrice.text = "Rp. ${ReceiptFormatter.rupiah(salePrice)}"
            if (unit.cost > 0L) {
                val profit = salePrice - unit.cost
                val color = if (profit >= 0L) okGreen else alertRed
                u.txtUnitProfit.text = if (profit >= 0L) "Untung Rp. ${ReceiptFormatter.rupiah(profit)}"
                else "Rugi Rp. ${ReceiptFormatter.rupiah(-profit)}"
                u.txtUnitProfit.setTextColor(color)
                ContextCompat.getDrawable(this, R.drawable.ic_trend_up)?.mutate()?.let { arrow ->
                    arrow.setTint(color)
                    val size = dp(14)
                    arrow.setBounds(0, 0, size, size)
                    u.txtUnitProfit.setCompoundDrawablesRelative(arrow, null, null, null)
                }
            } else {
                u.txtUnitProfit.isVisible = false
            }
            c.cardUnitsContainer.addView(u.root)
        }
        if (p.hasBanding) {
            c.cardUnitsContainer.addView(TextView(this).apply {
                text = "Banding ${p.bandingQty} = Rp. ${ReceiptFormatter.rupiah(p.bandingPrice)}"
                textSize = 11f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.status_ok))
                setPadding(0, dp(2), 0, dp(2))
            })
        }

        // Barcode: garis di kartu + nomornya di rincian
        c.txtCardBarcode.text = if (p.barcode.isEmpty()) "Tanpa Barcode" else p.barcode
        val strip = barcodeStrip(p.barcode)
        c.imgCardBarcode.isVisible = strip != null
        if (strip != null) c.imgCardBarcode.setImageBitmap(strip)

        // Kedaluwarsa: lencana tanggal di kartu, sisa hari di rincian
        val days = ExpiryOps.daysLeft(p)
        if (days == null) {
            c.txtCardExpiryChip.isVisible = false
            c.cardExpiryBlock.isVisible = false
        } else {
            val (pillText, pillBg, pillColor) = when {
                days < 0 -> Triple("Lewat ${-days} hari", R.drawable.bg_pill_error, alertRed)
                days == 0 -> Triple("Hari ini", R.drawable.bg_pill_error, alertRed)
                days <= 7 -> Triple("$days Hari lagi", R.drawable.bg_pill_error, alertRed)
                days <= ExpiryOps.WARN_DAYS -> Triple("$days Hari lagi", R.drawable.bg_pill_warn, warnColor)
                else -> Triple("$days Hari lagi", R.drawable.bg_pill_ok, okGreen)
            }
            c.txtCardExpiryChip.isVisible = true
            c.txtCardExpiryChip.text = "Exp: ${ExpiryOps.display(p.expiry).replace('/', '-')}"
            c.txtCardExpiryChip.setBackgroundResource(pillBg)
            c.txtCardExpiryChip.setTextColor(pillColor)
            ButtonIcons.setIcon(c.txtCardExpiryChip, R.drawable.btn3d_calendar, 14, 4)
            c.cardExpiryBlock.isVisible = true
            c.txtCardExpiryPill.text = pillText
            c.txtCardExpiryPill.setBackgroundResource(pillBg)
            c.txtCardExpiryPill.setTextColor(pillColor)
        }

        // Penanda harga beli naik (dari Scan Struk): ingatkan untuk mengecek harga jual.
        if (p.costAlert) {
            val risk = costAlertRisk(p)
            c.txtCardCostChip.isVisible = true
            c.txtCardCostChip.text = when (risk) {
                2 -> "⚠ Naik · RUGI"
                1 -> "⚠ Naik · untung tipis"
                else -> "⚠ Harga beli naik"
            }
            c.txtCardCostChip.setBackgroundResource(if (risk == 2) R.drawable.bg_pill_error else R.drawable.bg_pill_warn)
            c.txtCardCostChip.setTextColor(if (risk == 2) alertRed else warnColor)
        } else {
            c.txtCardCostChip.isVisible = false
        }

        // Foto produk (tanpa foto: ikon kotak bawaan)
        if (lowOrExpired) c.imgCardPhoto.setColorFilter(alertRed)
        if (bindProductPhoto(c.imgCardPhoto, p.id, if (listMode) 100 else 170, 14)) {
            c.imgCardPhoto.setPadding(0, 0, 0, 0)
            c.imgCardPhoto.setOnClickListener { showProductPhoto(p) }
        }

        // Mode pilihan: checkbox menggantikan tombol edit agar beberapa produk bisa ditandai.
        c.checkCardSelect.isVisible = productSelectionMode
        // Tanpa pewarnaan tema: gambar tong sampah/kotak tampil sesuai aslinya.
        c.checkCardSelect.buttonTintList = null
        c.checkCardSelect.setOnCheckedChangeListener(null)
        c.checkCardSelect.isChecked = p.id in selectedProductIds
        c.checkCardSelect.setOnCheckedChangeListener { _, checked ->
            if (checked) selectedProductIds.add(p.id) else selectedProductIds.remove(p.id)
            updateBulkProductActionLabels()
        }
        c.btnCardEdit.isVisible = !productSelectionMode

        // Awalnya hanya ringkasan; ketuk kartu untuk membuka/menutup rincian.
        c.btnCardEdit.setOnClickListener { showProductDialog(p) }
        setProductCardExpanded(c.cardDetails, c.imgCardChevron, p.id in expandedProductIds, animate = false)
        c.root.setOnClickListener {
            if (productSelectionMode) {
                c.checkCardSelect.isChecked = !c.checkCardSelect.isChecked
            } else {
                val open = !c.cardDetails.isVisible
                if (open) expandedProductIds.add(p.id) else expandedProductIds.remove(p.id)
                setProductCardExpanded(c.cardDetails, c.imgCardChevron, open, animate = true)
            }
        }
        c.root.setOnLongClickListener {
            if (productSelectionMode) {
                c.checkCardSelect.isChecked = !c.checkCardSelect.isChecked
            } else {
                showRestockDialog(p)
            }
            true
        }
        return c.root
    }

    private fun updateBulkProductActionLabels() {
        if (!::binding.isInitialized) return
        val pr = binding.sectionProducts
        pr.btnDeleteSelectedProducts.text = "Hapus (${selectedProductIds.size})"
        pr.btnDeleteSelectedProducts.isEnabled = selectedProductIds.isNotEmpty()
        pr.btnSelectAllProducts.text = if (selectedProductIds.size == visibleProducts().size && selectedProductIds.isNotEmpty()) "Batalkan semua" else "Pilih semua"
        pr.btnSelectAllProducts.setOnClickListener {
            val matching = visibleProducts().map { it.id }
            if (matching.isNotEmpty() && matching.all { it in selectedProductIds }) selectedProductIds.removeAll(matching.toSet())
            else selectedProductIds.addAll(matching)
            renderProducts()
        }
    }

    // ---------- Kategori produk ----------

    /** Produk yang sedang tampil: sesuai kata pencarian dan kategori yang dipilih. */
    private fun visibleProducts(): List<Product> =
        ProductSearch.filter(products, binding.sectionProducts.inputProductSearch.text?.toString().orEmpty(), productCategoryFilter)

    private fun categoryLabel(value: String?): String = when (value) {
        null -> "Semua produk"
        ProductSearch.NO_CATEGORY -> "Tanpa kategori"
        else -> value
    }

    /** Semua nama kategori: yang tersimpan ditambah yang dipakai produk (mis. dari data lama), urut abjad. */
    private fun allCategoryNames(): List<String> =
        (productCategoryStore.all() + products.map { it.category.trim() })
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

    private fun categoryCount(name: String): Int = products.count { it.category.equals(name, ignoreCase = true) }

    /** Deretan chip kategori untuk memilih cepat; kategori terpilih berwarna penuh. */
    private fun renderCategoryChips() {
        val box = binding.sectionProducts.containerCategoryChips
        box.removeAllViews()
        // Daftar kategori tidak ditampilkan di halaman; chip hanya muncul saat satu kategori sedang dipilih.
        binding.sectionProducts.scrollCategoryChips.isVisible = productCategoryFilter != null
        fun chip(label: String, value: String?) {
            val selected = productCategoryFilter == value
            box.addView(com.google.android.material.button.MaterialButton(
                this, null,
                if (selected) com.google.android.material.R.attr.materialButtonStyle else com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = label
                textSize = 12f
                isAllCaps = false
                maxLines = 1
                minHeight = 0; minimumHeight = 0
                insetTop = 0; insetBottom = 0
                setPadding(dp(12), 0, dp(12), 0)
                setOnClickListener {
                    productCategoryFilter = if (selected) null else value
                    renderProducts()
                }
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(36)).apply { marginEnd = dp(6) })
        }
        // Saat sebuah kategori dipilih, hanya kategori itu yang tampil (ketuk untuk kembali ke semua).
        if (productCategoryFilter != null) chip(categoryLabel(productCategoryFilter) + "  ✕", productCategoryFilter)
    }

    /**
     * Dialog daftar kategori dengan kolom pencarian.
     * Mode lihat (onPick = null): mengetuk kategori menampilkan semua produknya; ada tombol ubah dan hapus.
     * Mode pilih (onPick diisi): dipakai di form produk untuk memilih kategori produk.
     */
    private fun showCategoryDialog(onPick: ((String) -> Unit)? = null) {
        val picking = onPick != null
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(8), dp(22), dp(4)) }
        val search = EditText(this).apply {
            hint = "Cari kategori"
            setSingleLine(true)
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
        }
        val addButton = com.google.android.material.button.MaterialButton(this, null, com.google.android.material.R.attr.materialButtonStyle).apply {
            text = "Tambah kategori"
            isAllCaps = false
        }
        ButtonIcons.setIcon(addButton, R.drawable.btn3d_plus, 20, 6)
        val info = TextView(this).apply {
            textSize = 13f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, dp(10), 0, dp(6))
        }
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        column.addView(search)
        column.addView(addButton, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        column.addView(info)
        column.addView(results)
        val dialog = MaterialAlertDialogBuilder(this)
            .setView(ScrollView(this).apply { addView(column) })
            .setNegativeButton("Batal", null)
            .create()
        val ripple = TypedValue().also { theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true) }

        fun row(label: String, sub: String, icon: Int, onClick: () -> Unit, actions: List<Triple<Int, String, () -> Unit>> = emptyList()) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(4), dp(8), dp(4), dp(8))
                setBackgroundResource(ripple.resourceId)
                isClickable = true
                isFocusable = true
                setOnClickListener { onClick() }
            }
            line.addView(ImageView(this).apply {
                setImageResource(icon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginEnd = dp(12) })
            val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            texts.addView(TextView(this).apply {
                text = label; textSize = 15f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            })
            texts.addView(TextView(this).apply {
                text = sub; textSize = 12f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            })
            line.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
            actions.forEach { (res, desc, action) ->
                line.addView(ImageView(this).apply {
                    setImageResource(res)
                    contentDescription = desc
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setPadding(dp(6), dp(6), dp(6), dp(6))
                    setBackgroundResource(ripple.resourceId)
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { action() }
                }, LinearLayout.LayoutParams(dp(42), dp(42)))
            }
            results.addView(line)
        }

        fun render() {
            val q = search.text?.toString().orEmpty().trim().lowercase()
            results.removeAllViews()
            val names = allCategoryNames().filter { q.isEmpty() || it.lowercase().contains(q) }
            if (q.isEmpty()) {
                if (picking) {
                    row("Tanpa kategori", "Produk tidak dimasukkan ke kategori", R.drawable.btn3d_tag, { dialog.dismiss(); onPick?.invoke("") })
                } else {
                    row("Semua produk", "${products.size} produk", R.drawable.btn3d_box, {
                        productCategoryFilter = null; dialog.dismiss(); renderProducts()
                    })
                    val none = products.count { it.category.isBlank() }
                    if (none > 0) row("Tanpa kategori", "$none produk", R.drawable.btn3d_tag, {
                        productCategoryFilter = ProductSearch.NO_CATEGORY; dialog.dismiss(); renderProducts()
                    })
                }
            }
            names.forEach { name ->
                val n = categoryCount(name)
                if (picking) {
                    row(name, "$n produk", R.drawable.btn3d_category, { dialog.dismiss(); onPick?.invoke(name) })
                } else {
                    row(name, "$n produk", R.drawable.btn3d_category, {
                        productCategoryFilter = name; dialog.dismiss(); renderProducts()
                    }, listOf(
                        Triple<Int, String, () -> Unit>(R.drawable.btn3d_edit, "Ubah nama kategori $name", { showCategoryNameDialog(name) { render() } }),
                        Triple<Int, String, () -> Unit>(R.drawable.btn3d_trash, "Hapus kategori $name", { confirmDeleteCategory(name) { render() } })
                    ))
                }
            }
            info.text = when {
                allCategoryNames().isEmpty() -> "Belum ada kategori. Tekan Tambah kategori untuk membuat, mis. Minuman atau Sembako."
                names.isEmpty() -> "Kategori tidak ditemukan."
                picking -> "Ketuk kategori untuk dipilih:"
                else -> "Ketuk kategori untuk menampilkan semua produknya."
            }
        }
        addButton.setOnClickListener {
            showCategoryNameDialog(null) { created ->
                if (picking) { dialog.dismiss(); onPick?.invoke(created) } else render()
            }
        }
        search.doAfterTextChanged { render() }
        render()
        dialog.showWithTopClose(if (picking) "Pilih kategori" else "Kategori produk", R.drawable.btn3d_category)
    }

    /** Dialog nama kategori: membuat kategori baru (old = null) atau mengubah namanya. */
    private fun showCategoryNameDialog(old: String?, onDone: (String) -> Unit) {
        val input = EditText(this).apply {
            hint = "Nama kategori, contoh: Minuman"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            filters = arrayOf(android.text.InputFilter.LengthFilter(40))
            setText(old.orEmpty())
            setSelection(text.length)
        }
        val box = FrameLayout(this).apply { setPadding(dp(22), dp(8), dp(22), 0); addView(input) }
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (old == null) "Tambah kategori" else "Ubah nama kategori")
            .setView(box)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()
        dialog.show()
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val name = input.text.toString().trim().replace(Regex("\\s+"), " ")
            if (name.isBlank()) { input.error = "Isi nama kategori"; return@setOnClickListener }
            if (old == null) {
                if (allCategoryNames().any { it.equals(name, true) }) { input.error = "Kategori sudah ada"; return@setOnClickListener }
                productCategoryStore.add(name)
            } else {
                if (!name.equals(old, true) && allCategoryNames().any { it.equals(name, true) }) { input.error = "Kategori sudah ada"; return@setOnClickListener }
                if (!productCategoryStore.rename(old, name)) productCategoryStore.add(name)
                productStore.renameCategory(old, name)
                products = productStore.all()
                if (productCategoryFilter.equals(old, true)) productCategoryFilter = name
                LocalBackup.autoBackup(this)
                renderProducts()
            }
            dialog.dismiss()
            onDone(name)
        }
    }

    private fun confirmDeleteCategory(name: String, onDone: () -> Unit) {
        val n = categoryCount(name)
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus kategori")
            .setMessage("Hapus kategori \"$name\"? " + if (n > 0) "$n produk di dalamnya TIDAK ikut terhapus, hanya menjadi Tanpa kategori." else "Belum ada produk di kategori ini.")
            .setPositiveButton("Hapus") { _, _ ->
                productCategoryStore.delete(name)
                productStore.clearCategory(name)
                products = productStore.all()
                if (productCategoryFilter.equals(name, true)) productCategoryFilter = null
                LocalBackup.autoBackup(this)
                renderProducts()
                toast("Kategori dihapus")
                onDone()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun renderProducts() {
        val pr = binding.sectionProducts
        val query = pr.inputProductSearch.text?.toString().orEmpty()
        val found = visibleProducts()
        pr.productsContainer.removeAllViews()
        renderCategoryChips()
        // Daftar bisa disembunyikan (pilihan pemilik); produk tetap tampil bila dicari.
        val compact = prefs.productNameStockOnly
        val listMode = prefs.productListMode
        pr.btnToggleProductLayout.setIconResource(if (listMode) R.drawable.ic_view_grid else R.drawable.ic_view_list)
        pr.btnToggleProductLayout.contentDescription = if (listMode) "Ganti ke tampilan grid" else "Ganti ke tampilan daftar"
        val showAll = prefs.showProductList || compact
        pr.btnToggleProducts.text = if (showAll) "Sembunyikan" else "Tampilkan semua"
        ButtonIcons.setIcon(
            pr.btnToggleProducts,
            if (showAll) R.drawable.btn3d_minus else R.drawable.btn3d_box,
            20, 4
        )
        pr.btnToggleProductNameStock.text = if (compact) "Kartu lengkap" else "Nama & stok"
        ButtonIcons.setIcon(pr.btnToggleProductNameStock, R.drawable.btn3d_box, 20, 4)
        // Memilih kategori langsung menampilkan semua produk di kategori itu, walau daftar sedang disembunyikan.
        val shown = if (productSelectionMode || productCategoryFilter != null) found else if (query.isBlank() && !showAll) emptyList() else found
        if (compact && !productSelectionMode) {
            // Tampilan ringkas: satu baris per produk, hanya nama dan stok.
            shown.take(MAX_PRODUCT_ROWS).forEach { p ->
                pr.productsContainer.addView(buildProductNameStockRow(p), LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            }
        } else if (listMode) {
            // Mode daftar: satu kartu per baris, foto di kiri.
            shown.take(MAX_PRODUCT_ROWS).forEach { p ->
                pr.productsContainer.addView(buildProductCard(p, pr.productsContainer, true), LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
            }
        } else
        // Kartu produk disusun 2 kolom: produk A di kiri, produk B di kanan, lalu ke bawah.
        shown.take(MAX_PRODUCT_ROWS).chunked(2).forEach { pair ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 2f
                isBaselineAligned = false
            }
            pair.forEachIndexed { index, p ->
                val card = buildProductCard(p, pr.productsContainer)
                line.addView(card, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    topMargin = dp(8)
                    if (index == 0) marginEnd = dp(4) else marginStart = dp(4)
                })
            }
            if (pair.size == 1) {
                // Jumlah ganjil: sisakan ruang kosong di kanan agar kartu tetap setengah lebar.
                line.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(4) })
            }
            pr.productsContainer.addView(line, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }

        var countText = if (productCategoryFilter != null) "${found.size} produk di kategori ${categoryLabel(productCategoryFilter)}"
        else if (query.isBlank()) "${products.size} produk terdaftar" else "${found.size} dari ${products.size} produk"
        val lowCount = products.count { StockOps.isLow(it) }
        if (lowCount > 0) countText += " • $lowCount stok menipis/habis"
        val expiredCount = products.count { ExpiryOps.isExpired(it) }
        if (expiredCount > 0) countText += " • $expiredCount kedaluwarsa"
        if (shown.size > MAX_PRODUCT_ROWS) countText += " (tampil $MAX_PRODUCT_ROWS, pakai pencarian)"
        pr.txtProductCount.text = countText
        // Tombol pilih-hapus hanya berupa ikon (tanpa teks).
        pr.btnToggleProductSelection.text = ""
        pr.btnToggleProductSelection.contentDescription =
            if (productSelectionMode) "Selesai memilih produk" else "Pilih produk untuk dihapus"
        ButtonIcons.setIcon(
            pr.btnToggleProductSelection,
            if (productSelectionMode) R.drawable.btn3d_check else R.drawable.btn3d_trash,
            24, 0
        )
        ButtonIcons.setIcon(pr.btnSelectAllProducts, R.drawable.btn3d_check, 18, 4)
        ButtonIcons.setIcon(pr.btnDeleteSelectedProducts, R.drawable.btn3d_trash, 18, 4)
        ButtonIcons.setIcon(pr.btnDeleteAllProducts, R.drawable.btn3d_trash, 18, 4)
        pr.layoutBulkProductActions.isVisible = productSelectionMode
        pr.btnSelectAllProducts.isEnabled = found.isNotEmpty()
        pr.btnDeleteAllProducts.isEnabled = products.isNotEmpty()
        updateBulkProductActionLabels()

        pr.txtEmptyProducts.isVisible = shown.isEmpty()
        pr.txtEmptyProducts.text = when {
            products.isEmpty() -> "Belum ada produk.\nTekan \"+ Tambah produk\" atau scan barcode barang untuk mulai."
            productCategoryFilter != null -> "Tidak ada produk di kategori ini."
            query.isBlank() -> "Produk disembunyikan. Ketik nama atau barcode di kolom pencarian, atau tekan Tampilkan semua produk."
            else -> "Produk tidak ditemukan."
        }
    }

    /** Dialog tambah / ubah produk. [onSaved] dipanggil setelah produk tersimpan. */
    private fun showProductDialog(
        existing: Product?,
        prefillBarcode: String? = null,
        /** Bila diisi: dialog "Tambah produk" yang sudah terisi harga dan isi pack/dus produk ini (nama & barcode tinggal diganti). */
        duplicateFrom: Product? = null,
        onSaved: ((Product) -> Unit)? = null
    ) {
        val pdb = DialogProductBinding.inflate(layoutInflater)
        // Sesuaikan kata renceng/satuan dan tampilan Pack/Dus dengan jenis toko (eceran / grosir).
        localizeUnitWords(pdb.root)
        val grosirStore = StoreType.isGrosir
        pdb.txtSellUnitHeading.isVisible = grosirStore
        pdb.checkSellPack.isVisible = grosirStore
        pdb.checkSellDus.isVisible = grosirStore
        pdb.checkSellBase.isVisible = grosirStore
        // Sumber isian awal: produk yang diubah, atau produk yang diduplikat.
        val src = existing ?: duplicateFrom
        // Catatan "harga beli naik" (dari Scan Struk). Hilang setelah produk disimpan atau ditandai sudah dicek.
        if (existing != null && existing.costAlert) {
            pdb.blockCostAlert.isVisible = true
            val risk = costAlertRisk(existing)
            pdb.txtCostAlertTitle.text = when (risk) {
                2 -> "⚠ Harga beli naik · harga jual rugi"
                1 -> "⚠ Harga beli naik · untung tipis"
                else -> "⚠ Harga beli naik"
            }
            pdb.txtCostAlertTitle.setTextColor(ContextCompat.getColor(this, if (risk == 2) R.color.status_error else R.color.status_warn))
            pdb.txtCostAlertBody.text = costAlertLines(existing).joinToString("\n\n") +
                "\n\nHarga jual tidak berubah otomatis. Ubah di kolom harga jual bila perlu, lalu Simpan."
            pdb.btnCostAlertChecked.setOnClickListener {
                try {
                    productStore.save(existing.withoutCostAlert())
                } catch (e: Exception) {
                    showError("Gagal menyimpan: ${e.message}")
                    return@setOnClickListener
                }
                products = productStore.all()
                renderProducts()
                if (shownPage == Page.LOWSTOCK) renderLowStockPage()
                pdb.blockCostAlert.isVisible = false
                toast("Ditandai sudah dicek")
            }
        }
        var selectedCategory = src?.category.orEmpty()
        pdb.inputProductCategory.setText(selectedCategory)
        val pickCategory = {
            showCategoryDialog { picked ->
                selectedCategory = picked
                pdb.inputProductCategory.setText(picked)
            }
        }
        pdb.inputProductCategory.setOnClickListener { pickCategory() }
        pdb.layoutProductCategory.setEndIconOnClickListener { pickCategory() }
        formatRupiahInput(pdb.inputProductPrice)
        formatRupiahInput(pdb.inputProductCost)
        formatRupiahInput(pdb.inputPackPrice); formatRupiahInput(pdb.inputPackCost)
        formatRupiahInput(pdb.inputDusPrice); formatRupiahInput(pdb.inputDusCost)
        val discountBlock = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(10), 0, dp(6)) }
        discountBlock.addView(TextView(this).apply {
            text = "Diskon khusus pembelian dus (opsional)"
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
        })
        val discountPercentInput = EditText(this).apply {
            hint = "Diskon dus — contoh 10"
            inputType = InputType.TYPE_CLASS_NUMBER
            setSingleLine(true)
            setText(src?.discountPercent?.takeIf { it > 0 }?.toString().orEmpty())
        }
        discountBlock.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            addView(discountPercentInput, LinearLayout.LayoutParams(0, dp(48), 1f))
            addView(TextView(this@MainActivity).apply {
                text = "%"
                textSize = 16f
                setTypeface(typeface, Typeface.BOLD)
                setPadding(dp(12), 0, dp(8), 0)
            }, LinearLayout.LayoutParams(-2, dp(48)))
        })
        val formColumn = (pdb.root as? ScrollView)?.getChildAt(0) as? LinearLayout
        discountBlock.isVisible = grosirStore
        formColumn?.addView(discountBlock)
        if (duplicateFrom != null && existing == null) {
            formColumn?.addView(TextView(this).apply {
                text = "Salinan dari \"${duplicateFrom.name}\". Harga dan isi pack/dus sudah terisi, tinggal ganti nama dan barcode."
                textSize = 12f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(0, 0, 0, dp(8))
            }, 0)
        }

        // Form produk kini satu halaman panjang (vertical scroll), tanpa mode slide.
        // Seluruh view tetap berada di dalam ScrollView yang sama agar stok, satuan,
        // banding, diskon, dan kedaluwarsa dapat diisi dalam satu alur.
        // discountBlock sudah ditambahkan di akhir formColumn di atas.
        // Jangan memindahkan view ke page/container lain: urutan mengikuti XML.

        if (src != null) {
            pdb.inputProductName.setText(src.name)
            pdb.inputProductPrice.setText(src.price.toString())
            if (src.hasCost) pdb.inputProductCost.setText(src.cost.toString())
            // Barcode tidak disalin ke duplikat: tiap produk harus punya barcode sendiri.
            if (existing != null) pdb.inputProductBarcode.setText(existing.barcode)
        }
        // Renceng grosir: Pack dan Dus (opsional). Stok tetap dihitung dalam renceng.
        pdb.checkSellBase.isChecked = src?.sellBase != false
        pdb.inputBaseUnitName.setText(src?.baseUnitName?.takeIf { it.isNotBlank() } ?: StoreType.baseLabel)
        pdb.layoutBaseUnitName.isVisible = grosirStore
        if (src != null) {
            if (src.hasPack) {
                pdb.checkSellPack.isChecked = true
                pdb.inputPackQty.setText(src.packQty.toString())
                pdb.inputPackPrice.setText(src.packPrice.toString())
                if (src.packCost > 0L) pdb.inputPackCost.setText(src.packCost.toString())
            }
            if (src.hasDus) {
                pdb.checkSellDus.isChecked = true
                pdb.inputDusQty.setText((src.dusPackQty.takeIf { it > 0 } ?: src.dusQty).toString())
                pdb.inputDusPrice.setText(src.dusPrice.toString())
                if (src.dusCost > 0L) pdb.inputDusCost.setText(src.dusCost.toString())
            }
        }
        // Banding: harga paket untuk tiap kelipatan jumlah (mis. 3 = Rp 10.000).
        formatRupiahInput(pdb.inputBandingPrice)
        if (src != null && src.hasBanding) {
            pdb.checkBanding.isChecked = true
            pdb.inputBandingQty.setText(src.bandingQty.toString())
            pdb.inputBandingPrice.setText(src.bandingPrice.toString())
        }
        pdb.checkBanding.setOnCheckedChangeListener { _, checked -> pdb.blockBanding.isVisible = checked && pdb.rowBasePrice.isVisible }
        pdb.blockBanding.isVisible = pdb.checkBanding.isChecked
        fun updateUnitBlocks() {
            pdb.blockPack.isVisible = grosirStore && pdb.checkSellPack.isChecked
            pdb.blockDus.isVisible = grosirStore && pdb.checkSellDus.isChecked
            // Renceng tidak dijual (hanya Pack/Dus): harga/modal renceng dan banding disembunyikan.
            val baseOn = !grosirStore || pdb.checkSellBase.isChecked
            pdb.rowBasePrice.isVisible = baseOn
            pdb.txtProductProfit.isVisible = baseOn && pdb.txtProductProfit.text.isNotBlank()
            pdb.checkBanding.isVisible = baseOn
            pdb.blockBanding.isVisible = baseOn && pdb.checkBanding.isChecked
        }
        fun updateDusUnitHint() {
            val dusInputLayout = pdb.inputDusQty.parent?.parent as? com.google.android.material.textfield.TextInputLayout
            val baseWord = pdb.inputBaseUnitName.text?.toString()?.trim()?.ifBlank { StoreType.baseLabel }?.lowercase() ?: StoreType.baseWord
            val packInputLayout = pdb.inputPackQty.parent?.parent as? com.google.android.material.textfield.TextInputLayout
            val baseOff = !pdb.checkSellBase.isChecked
            packInputLayout?.hint = if (baseOff) "Jumlah stok awal Pack" else "Isi 1 pack (jumlah $baseWord)"
            if (pdb.checkSellPack.isChecked) {
                dusInputLayout?.hint = if (baseOff) "Isi 1 Dus (jumlah Pack)" else "Isi 1 dus (jumlah pack)"
            } else {
                dusInputLayout?.hint = if (baseOff) "Jumlah stok awal Dus" else "Isi 1 dus (jumlah $baseWord)"
            }
        }
        fun updateStockUi() {
            val autoUnitStock = grosirStore && !pdb.checkSellBase.isChecked && (pdb.checkSellPack.isChecked || pdb.checkSellDus.isChecked)
            if (autoUnitStock) pdb.checkTrackStock.isChecked = true
            pdb.checkTrackStock.isEnabled = !autoUnitStock
            pdb.checkTrackStock.isVisible = !autoUnitStock
            val on = pdb.checkTrackStock.isChecked || autoUnitStock
            val baseOn = !grosirStore || pdb.checkSellBase.isChecked
            val mixedUnitStock = grosirStore && baseOn && (pdb.checkSellPack.isChecked || pdb.checkSellDus.isChecked)
            pdb.layoutInitialDusStock.isVisible = mixedUnitStock && pdb.checkSellDus.isChecked
            pdb.layoutInitialPackStock.isVisible = mixedUnitStock && pdb.checkSellPack.isChecked
            // Total Pack dihitung otomatis bila Dus aktif; bila hanya Pack, pengguna mengisi total Pack.
            pdb.inputInitialPackStock.isFocusable = !pdb.checkSellDus.isChecked
            pdb.inputInitialPackStock.isFocusableInTouchMode = !pdb.checkSellDus.isChecked
            pdb.inputInitialPackStock.isClickable = !pdb.checkSellDus.isChecked
            pdb.layoutProductStock.isVisible = on && !autoUnitStock
            val baseWord = if (autoUnitStock) if (pdb.checkSellPack.isChecked) "Pack" else "Dus" else pdb.inputBaseUnitName.text?.toString()?.trim()?.ifBlank { StoreType.baseLabel }?.lowercase() ?: StoreType.baseWord
            pdb.layoutProductStock.hint = if (mixedUnitStock) "Jumlah sisa ${baseWord} (di luar Dus/Pack)" else "Stok saat ini (dalam $baseWord)"
        }
        // Konversi stok berantai: jumlah Dus x isi Pack per Dus = total Pack,
        // lalu total Pack x isi Renceng per Pack = total satuan dasar.
        var updatingPackStockFromDus = false
        fun updateAutomaticStockPreview() {
            val dusCount = (parseNumber(pdb.inputInitialDusStock.text?.toString()) ?: 0L).coerceAtLeast(0L)
            val packsPerDus = (parseNumber(pdb.inputDusQty.text?.toString()) ?: 0L).coerceAtLeast(0L)
            val rencengPerPack = (parseNumber(pdb.inputPackQty.text?.toString()) ?: 0L).coerceAtLeast(0L)
            val hasDus = pdb.checkSellDus.isChecked
            val hasPack = pdb.checkSellPack.isChecked
            val totalPacksFromDus = if (hasDus && hasPack) dusCount * packsPerDus else 0L
            if (hasDus && hasPack && !updatingPackStockFromDus) {
                val current = parseNumber(pdb.inputInitialPackStock.text?.toString()) ?: 0L
                if (current != totalPacksFromDus) {
                    updatingPackStockFromDus = true
                    pdb.inputInitialPackStock.setText(totalPacksFromDus.toString())
                    updatingPackStockFromDus = false
                }
            }
            val totalPacks = when {
                hasDus && hasPack -> totalPacksFromDus
                hasPack -> (parseNumber(pdb.inputInitialPackStock.text?.toString()) ?: 0L).coerceAtLeast(0L)
                else -> 0L
            }
            val remainderBase = (parseNumber(pdb.inputProductStock.text?.toString()) ?: 0L).coerceAtLeast(0L)
            val totalBase = when {
                hasPack && pdb.checkSellBase.isChecked -> totalPacks * rencengPerPack + remainderBase
                hasDus && pdb.checkSellBase.isChecked -> dusCount * packsPerDus + remainderBase
                else -> totalPacks
            }
            val dusOnly = hasDus && !hasPack && !pdb.checkSellBase.isChecked
            pdb.txtDusPackCalculation.text = when {
                hasDus && hasPack -> "$dusCount Dus × $packsPerDus Pack = $totalPacks Pack"
                dusOnly -> "Stok awal: $packsPerDus Dus (dijual per Dus, tanpa Pack)"
                else -> "Isi 1 Dus = $packsPerDus Pack"
            }
            pdb.txtPackBaseCalculation.text = if (hasPack && pdb.checkSellBase.isChecked) "$totalPacks Pack × $rencengPerPack Pcs = ${totalPacks * rencengPerPack} Pcs" else "Total stok Pack: $totalPacks Pack"
            pdb.txtTotalBaseStock.text = "Total Pcs: $totalBase Pcs (otomatis)"
            pdb.txtTotalBaseStock.isVisible = pdb.checkSellBase.isChecked
        }
        pdb.inputInitialDusStock.doAfterTextChanged { updateAutomaticStockPreview() }
        pdb.inputInitialPackStock.doAfterTextChanged { if (!updatingPackStockFromDus) updateAutomaticStockPreview() }
        pdb.inputDusQty.doAfterTextChanged { updateAutomaticStockPreview() }
        pdb.inputPackQty.doAfterTextChanged { updateAutomaticStockPreview() }
        pdb.inputProductStock.doAfterTextChanged { updateAutomaticStockPreview() }
        pdb.checkSellDus.setOnCheckedChangeListener { _, _ -> updateUnitBlocks(); updateDusUnitHint(); updateStockUi(); updateAutomaticStockPreview() }
        pdb.checkSellPack.setOnCheckedChangeListener { _, _ -> updateUnitBlocks(); updateDusUnitHint(); updateStockUi(); updateAutomaticStockPreview() }
        pdb.checkSellBase.setOnCheckedChangeListener { _, _ -> updateUnitBlocks(); updateDusUnitHint(); updateStockUi(); updateAutomaticStockPreview() }

        updateUnitBlocks()
        updateDusUnitHint()
        fun updateProfit() {
            val price = parseNumber(pdb.inputProductPrice.text?.toString())
            val cost = parseNumber(pdb.inputProductCost.text?.toString())
            val validPrice = price
            val validCost = cost
            val hasProfitInfo = validPrice != null && validCost != null && validCost > 0L
            pdb.txtProductProfit.isVisible = hasProfitInfo && (!grosirStore || pdb.checkSellBase.isChecked)
            pdb.txtProductProfit.text = if (!hasProfitInfo) {
                ""
            } else if (validPrice!! >= validCost!!) {
                "Untung per ${pdb.inputBaseUnitName.text?.toString()?.trim()?.ifBlank { StoreType.baseLabel }?.lowercase() ?: StoreType.baseWord}: Rp ${ReceiptFormatter.rupiah(validPrice - validCost)}"
            } else {
                "Harga jual lebih kecil dari modal (rugi Rp ${ReceiptFormatter.rupiah(validCost - validPrice)})"
            }
        }
        pdb.inputProductPrice.doAfterTextChanged { updateProfit() }
        pdb.inputProductCost.doAfterTextChanged { updateProfit() }
        pdb.inputBaseUnitName.doAfterTextChanged { updateProfit() }
        updateProfit()
        if (!prefillBarcode.isNullOrEmpty()) pdb.inputProductBarcode.setText(prefillBarcode)
        // Gambar produk: dipilih dulu ke file sementara, baru disimpan permanen saat tombol Simpan ditekan.
        var pendingPhoto: File? = null
        var removePhoto = false
        fun showPhoto() {
            val temp = pendingPhoto
            when {
                temp != null -> pdb.imgProductPhoto.setImageBitmap(android.graphics.BitmapFactory.decodeFile(temp.absolutePath))
                !removePhoto && existing != null && productImageStore.has(existing.id) ->
                    pdb.imgProductPhoto.setImageBitmap(productImageStore.thumbnail(existing.id, dp(96)))
                else -> pdb.imgProductPhoto.setImageResource(R.drawable.ic_row_box)
            }
            val hasPhoto = temp != null || (!removePhoto && existing != null && productImageStore.has(existing.id))
            pdb.btnProductPhotoClear.isVisible = hasPhoto
            pdb.btnProductPhotoPick.text = if (hasPhoto) "Ganti gambar" else "Pilih gambar"
        }
        showPhoto()
        pdb.btnProductPhotoPick.setOnClickListener {
            chooseProductPhoto { temp ->
                pendingPhoto?.delete()
                pendingPhoto = temp
                removePhoto = false
                showPhoto()
            }
        }
        pdb.btnProductPhotoClear.setOnClickListener {
            pendingPhoto?.delete()
            pendingPhoto = null
            removePhoto = true
            showPhoto()
        }
        var expiryValue = existing?.expiry.orEmpty()
        fun showExpiry() { pdb.inputProductExpiry.setText(ExpiryOps.display(expiryValue)) }
        showExpiry()
        pdb.inputProductExpiry.setOnClickListener {
            val now = Calendar.getInstance()
            val initial = ExpiryOps.parse(expiryValue)?.let { Calendar.getInstance().apply { timeInMillis = it } } ?: now
            DatePickerDialog(this, { _, y, m, d ->
                expiryValue = ExpiryOps.format(y, m + 1, d)
                showExpiry()
            }, initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH)).show()
        }
        pdb.layoutProductExpiry.setEndIconOnClickListener { expiryValue = ""; showExpiry() }
        pdb.checkTrackStock.isChecked = src?.trackStock == true
        if (existing != null && existing.trackStock) {
            val existingStock = existing.stock.coerceAtLeast(0)
            if (grosirStore && existing.sellBase && (existing.hasPack || existing.hasDus)) {
                var remain = existingStock
                val perDus = if (existing.hasDus && existing.dusPackQty > 0 && existing.packQty > 0) existing.dusPackQty * existing.packQty else existing.dusQty
                val dusCount = if (existing.hasDus && perDus > 0) remain / perDus else 0
                remain -= dusCount * perDus
                val packCount = if (existing.hasPack && existing.packQty > 0) remain / existing.packQty else 0
                remain -= packCount * existing.packQty
                pdb.inputInitialDusStock.setText(dusCount.toString())
                pdb.inputInitialPackStock.setText(packCount.toString())
                pdb.inputProductStock.setText(remain.toString())
            } else pdb.inputProductStock.setText(existingStock.toString())
            updateAutomaticStockPreview()
        }
        pdb.checkTrackStock.setOnCheckedChangeListener { _, _ -> updateStockUi() }
        pdb.inputBaseUnitName.doAfterTextChanged { updateStockUi(); updateDusUnitHint() }
        updateStockUi()
        pdb.layoutProductBarcode.setEndIconOnClickListener {
            startScan("Scan barcode produk") { code ->
                pdb.inputProductBarcode.setText(code)
                pdb.inputProductBarcode.error = null
            }
        }

        // Petunjuk per menu: ikon ⓘ di samping tulisan, ketuk untuk melihat penjelasannya.
        attachInfoIcon(pdb.txtSellUnitHeading, "Satuan jual",
            "Pilih hanya satuan yang benar-benar dijual: Dus, Pack, atau Pcs. Satuan yang tidak dicentang tidak akan muncul saat kasir memilih produk ini.")
        attachInfoIcon(pdb.checkSellDus, "Jual per Dus",
            "Centang bila produk dijual per dus. Bila hanya Dus yang dicentang, isi jumlah stok awal Dus, lalu modal dan harga jual per dus (tidak perlu mengisi Pack). Isi Pack per Dus hanya bila Pack atau Pcs juga dijual; jumlahnya dihitung otomatis dari isi kemasan.")
        attachInfoIcon(pdb.checkSellPack, "Jual per Pack",
            "Centang bila produk dijual per pack. Isi Total Pack (stok awal), Pcs per Pack, lalu modal dan harga jual per pack. Jika hanya Pack yang aktif, stok dimasukkan sebagai jumlah Pack.")
        attachInfoIcon(pdb.checkSellBase, "Jual per Pcs",
            "Centang bila produk juga dijual satuan (per pcs). Isi modal dan harga jual per pcs. Jika Pcs aktif bersama Pack/Dus, total pcs dihitung otomatis dari isi kemasan, lalu tambahkan sisa pcs bila ada. Matikan Pcs bila hanya menjual Pack atau Dus.")
        attachInfoIcon(pdb.checkTrackStock, "Hitung stok",
            "Bila aktif, isi jumlah stok yang tersedia saat ini. Stok berkurang otomatis setiap transaksi tersimpan dan bertambah dari pembelian stok. Pada mode Pack/Dus, stok diambil dari kolom jumlah Pack/Dus.")
        attachInfoIcon(pdb.checkBanding, "Banding (harga paket)",
            "Dipakai untuk harga paket per kelipatan. Contoh: harga satuan Rp3.500, kelipatan 3, harga banding Rp10.000. Beli 3 menjadi Rp10.000, beli 4 menjadi Rp13.500.")
        attachInfoIcon(pdb.layoutProductBarcode, "Barcode",
            "Opsional. Ketuk ikon scan pada kolom barcode untuk memindai kode memakai kamera.")
        attachInfoIcon(pdb.layoutProductExpiry, "Tanggal kedaluwarsa",
            "Opsional. Ketuk kolom untuk memilih tanggal. Kosongkan bila produk tidak memiliki tanggal kedaluwarsa.")

        val builder = MaterialAlertDialogBuilder(this)
            .setTitle(if (existing != null) "Ubah produk" else if (duplicateFrom != null) "Duplikat produk" else "Tambah produk")
            .setView(pdb.root)
            .setPositiveButton("Simpan", null)  // diatur di bawah agar dialog tidak tertutup bila isian salah
            .setNegativeButton("Batal", null)
        if (existing != null) builder.setNeutralButton("Hapus", null)
        val dialog = builder.create()
        dialog.setOnShowListener {

            ButtonIcons.decorateDialog(dialog)
            if (duplicateFrom != null && existing == null) {
                // Langsung siap mengetik nama baru: seluruh nama lama terpilih.
                pdb.inputProductName.requestFocus()
                pdb.inputProductName.selectAll()
                dialog.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
            }
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val name = pdb.inputProductName.text?.toString()?.trim().orEmpty()
                val baseOn = !grosirStore || pdb.checkSellBase.isChecked
                if (!baseOn && !pdb.checkSellPack.isChecked && !pdb.checkSellDus.isChecked) {
                    toast("Pilih minimal satu satuan jual: ${pdb.inputBaseUnitName.text?.toString()?.trim()?.ifBlank { StoreType.baseLabel } ?: StoreType.baseLabel}, Pack, atau Dus.")
                    return@setOnClickListener
                }
                // Renceng tidak dijual: harga/modal renceng tidak dipakai.
                val price = if (baseOn) parseNumber(pdb.inputProductPrice.text?.toString()) else 0L
                val cost = if (baseOn) (parseNumber(pdb.inputProductCost.text?.toString()) ?: 0L) else 0L
                val barcode = pdb.inputProductBarcode.text?.toString()?.trim().orEmpty()
                // Pada mode tanpa Renceng, stok awal otomatis diambil dari jumlah Pack.
                // Pengguna tidak perlu mengaktifkan/mengisi stok secara terpisah.
                val autoPackStock = grosirStore && !pdb.checkSellBase.isChecked && pdb.checkSellPack.isChecked
                val autoDusStock = grosirStore && !pdb.checkSellBase.isChecked && !pdb.checkSellPack.isChecked && pdb.checkSellDus.isChecked
                val mixedUnitStock = grosirStore && pdb.checkSellBase.isChecked && (pdb.checkSellPack.isChecked || pdb.checkSellDus.isChecked)
                val track = autoPackStock || autoDusStock || mixedUnitStock || pdb.checkTrackStock.isChecked
                val baseStockInput = (parseNumber(pdb.inputProductStock.text?.toString()) ?: 0L).coerceIn(0L, 999_999L)
                val initialPackCount = (parseNumber(pdb.inputInitialPackStock.text?.toString()) ?: 0L).coerceIn(0L, 999_999L)
                val initialDusCount = (parseNumber(pdb.inputInitialDusStock.text?.toString()) ?: 0L).coerceIn(0L, 999_999L)
                val stockLong = when {
                    autoPackStock -> parseNumber(pdb.inputPackQty.text?.toString()) ?: 0L
                    autoDusStock -> parseNumber(pdb.inputDusQty.text?.toString()) ?: 0L
                    mixedUnitStock -> (if (pdb.checkSellPack.isChecked) initialPackCount * (parseNumber(pdb.inputPackQty.text?.toString()) ?: 0L) else initialDusCount * (parseNumber(pdb.inputDusQty.text?.toString()) ?: 0L)) + baseStockInput
                    track -> baseStockInput
                    else -> 0L
                }
                if (stockLong > 999_999L) {
                    pdb.inputProductStock.error = "Total stok terlalu besar (maksimal 999.999 satuan dasar)"
                    pdb.inputProductStock.requestFocus()
                    return@setOnClickListener
                }
                val stock = stockLong.toInt()
                val discountPercent = discountPercentInput.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.toIntOrNull() ?: 0
                if (discountPercent !in 0..100) {
                    discountPercentInput.error = "Diskon harus 0 sampai 100%"
                    discountPercentInput.requestFocus()
                    return@setOnClickListener
                }

                if (name.isEmpty()) {
                    pdb.inputProductName.error = "Isi nama produk"
                    pdb.inputProductName.requestFocus()
                    return@setOnClickListener
                }
                if (price == null) {
                    pdb.inputProductPrice.error = "Isi harga jual"
                    pdb.inputProductPrice.requestFocus()
                    return@setOnClickListener
                }
                val packOn = pdb.checkSellPack.isChecked
                val dusOn = pdb.checkSellDus.isChecked
                val packQty = (parseNumber(pdb.inputPackQty.text?.toString()) ?: 0L).coerceIn(0L, 99_999L).toInt()
                val packPrice = parseNumber(pdb.inputPackPrice.text?.toString()) ?: 0L
                val packCost = parseNumber(pdb.inputPackCost.text?.toString()) ?: 0L
                val dusInputQty = (parseNumber(pdb.inputDusQty.text?.toString()) ?: 0L).coerceIn(0L, 99_999L).toInt()
                // Produk lama menyimpan isi Dus langsung dalam satuan dasar. Bila angkanya tidak diubah,
                // pertahankan arti lama agar edit produk tidak menggandakan stok secara tidak sengaja.
                val legacyDusBaseQty = existing?.takeIf { it.dusPackQty <= 0 && it.dusQty > 0 }?.dusQty
                val keepLegacyDusValue = packOn && dusOn && legacyDusBaseQty != null && dusInputQty == legacyDusBaseQty
                val dusPackQty = if (packOn && dusOn && !keepLegacyDusValue) dusInputQty else 0
                val dusBaseQtyLong = when {
                    !baseOn && packOn && dusOn -> dusInputQty.toLong() // stok Pack; isi Dus dihitung dalam Pack
                    !baseOn && dusOn && !packOn -> dusInputQty.toLong() // jumlah stok Dus
                    keepLegacyDusValue -> legacyDusBaseQty!!.toLong()
                    packOn && dusOn -> packQty.toLong() * dusInputQty.toLong()
                    else -> dusInputQty.toLong()
                }
                if (dusBaseQtyLong > 99_999L) {
                    pdb.inputDusQty.error = "Total isi dus terlalu besar (maksimal 99.999 ${pdb.inputBaseUnitName.text?.toString()?.trim()?.ifBlank { StoreType.baseLabel }?.lowercase() ?: StoreType.baseWord})"
                    pdb.inputDusQty.requestFocus()
                    return@setOnClickListener
                }
                val dusQty = dusBaseQtyLong.toInt()
                val dusPrice = parseNumber(pdb.inputDusPrice.text?.toString()) ?: 0L
                val dusCost = parseNumber(pdb.inputDusCost.text?.toString()) ?: 0L
                val bandingOn = baseOn && pdb.checkBanding.isChecked
                val bandingQty = (parseNumber(pdb.inputBandingQty.text?.toString()) ?: 0L).coerceIn(0L, 99_999L).toInt()
                val bandingPrice = parseNumber(pdb.inputBandingPrice.text?.toString()) ?: 0L
                if (bandingOn && bandingQty < 2) {
                    pdb.inputBandingQty.error = "Isi minimal 2"
                    pdb.inputBandingQty.requestFocus()
                    return@setOnClickListener
                }
                if (bandingOn && bandingPrice <= 0L) {
                    pdb.inputBandingPrice.error = "Isi harga banding"
                    pdb.inputBandingPrice.requestFocus()
                    return@setOnClickListener
                }
                if (bandingOn && bandingPrice >= bandingQty * price) {
                    pdb.inputBandingPrice.error = "Harga banding harus lebih murah dari Rp ${ReceiptFormatter.rupiah(bandingQty * price)} (harga biasa)"
                    pdb.inputBandingPrice.requestFocus()
                    return@setOnClickListener
                }
                if (discountPercent > 0 && !dusOn) {
                    discountPercentInput.error = "Aktifkan harga dus terlebih dahulu untuk memberi diskon dus"
                    discountPercentInput.requestFocus()
                    return@setOnClickListener
                }
                if (packOn && packQty < if (!baseOn) 1 else 2) {
                    pdb.inputPackQty.error = if (!baseOn) "Masukkan minimal 1 Pack sebagai stok awal" else "Isi minimal 2 ${pdb.inputBaseUnitName.text?.toString()?.trim()?.ifBlank { StoreType.baseLabel }?.lowercase() ?: StoreType.baseWord}"
                    pdb.inputPackQty.requestFocus()
                    return@setOnClickListener
                }
                if (packOn && packPrice <= 0L) {
                    pdb.inputPackPrice.error = "Isi harga jual pack"
                    pdb.inputPackPrice.requestFocus()
                    return@setOnClickListener
                }
                if (dusOn && dusInputQty < if (!baseOn && !packOn) 1 else 2) {
                    pdb.inputDusQty.error = if (!baseOn && !packOn) "Isi minimal 1 Dus" else if (packOn) "Isi minimal 2 pack" else "Isi minimal 2 ${pdb.inputBaseUnitName.text?.toString()?.trim()?.ifBlank { StoreType.baseLabel }?.lowercase() ?: StoreType.baseWord}"
                    pdb.inputDusQty.requestFocus()
                    return@setOnClickListener
                }
                if (dusOn && dusPrice <= 0L) {
                    pdb.inputDusPrice.error = "Isi harga jual dus"
                    pdb.inputDusPrice.requestFocus()
                    return@setOnClickListener
                }
                val owner = ProductList.barcodeOwner(products, barcode, existing?.id)
                if (owner != null) {
                    pdb.inputProductBarcode.error = "Barcode sudah dipakai: ${owner.name}"
                    return@setOnClickListener
                }

                val saved = try {
                    productStore.save(
                        Product(
                            existing?.id ?: 0L, name, price, barcode, cost, track, stock, expiryValue,
                            if (packOn) packQty else 0, if (packOn) packPrice else 0L, if (packOn) packCost else 0L,
                            if (dusOn) dusQty else 0, if (dusOn) dusPrice else 0L, if (dusOn) dusCost else 0L,
                            if (bandingOn) bandingQty else 0, if (bandingOn) bandingPrice else 0L, discountPercent,
                            sellBase = baseOn,
                            dusPackQty = if (dusOn) dusPackQty else 0,
                            baseUnitName = if (grosirStore) pdb.inputBaseUnitName.text?.toString()?.trim()?.take(16).orEmpty() else "",
                            category = selectedCategory.trim().take(40)
                        )
                    )
                } catch (e: Exception) {
                    showError("Gagal menyimpan produk: ${e.message}")
                    return@setOnClickListener
                }
                try {
                    val temp = pendingPhoto
                    if (temp != null) productImageStore.commit(saved.id, temp)
                    else if (removePhoto) productImageStore.delete(saved.id)
                    pendingPhoto = null
                } catch (e: Exception) {
                    toast("Produk tersimpan, tetapi gambar gagal disimpan: ${e.message}")
                }
                if (saved.category.isNotBlank()) productCategoryStore.add(saved.category)
                products = productStore.all()
                renderProducts()
                if (shownPage == Page.LOWSTOCK) renderLowStockPage()
                LocalBackup.autoBackup(this)
                dialog.dismiss()
                toast(if (existing == null) "Produk disimpan" else "Produk diperbarui")
                onSaved?.invoke(saved)
            }

            // Tombol Simpan harus selalu terlihat di footer dialog.
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).visibility = View.VISIBLE
            if (existing != null) {
                dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
                    MaterialAlertDialogBuilder(this)
                        .setMessage("Hapus produk \"${existing.name}\" dari daftar?")
                        .setPositiveButton("Hapus") { _, _ ->
                            requireOwnerPin("Verifikasi pemilik untuk menghapus produk ${existing.name}.", "delete_product") {
                                try {
                                    productStore.delete(existing.id)
                                    productImageStore.delete(existing.id)
                                } catch (e: Exception) {
                                    showError("Gagal menghapus produk: ${e.message}")
                                    return@requireOwnerPin
                                }
                                products = productStore.all()
                                renderProducts()
                                dialog.dismiss()
                                toast("Produk dihapus")
                            }
                        }
                        .setNegativeButton("Batal", null)
                        .showWithTopClose()
                }
            }
        }
        dialog.setOnDismissListener { pendingPhoto?.delete(); pendingPhoto = null }
        dialog.showWithTopClose(
            if (existing != null) "Ubah produk" else if (duplicateFrom != null) "Duplikat produk" else "Tambah produk"
        )
    }

    // ---------- Stok produk ----------

    /** Produk di daftar untuk barang belanja ini (null = barang manual atau produknya sudah dihapus). */
    private fun productOf(item: ReceiptItem): Product? =
        if (item.productId > 0L) products.firstOrNull { it.id == item.productId } else null

    /**
     * Stok yang masih bisa dijual untuk [p]. Jika keranjang ini sudah tersimpan di Riwayat,
     * stoknya sudah dikurangi, jadi jumlah di transaksi itu dihitung kembali.
     */
    private fun availableStock(p: Product): Int {
        val reserved = currentSale?.let { StockOps.qtyByProduct(it.items)[p.id] } ?: 0
        return p.stock + reserved
    }

    /**
     * Menjalankan [proceed]. Jika jumlah belanja baru melewati stok, tanya dulu
     * (hanya saat pertama kali melewati, bukan setiap kali tombol + ditekan).
     */
    private fun withStockCheck(p: Product, currentQty: Int, wantedQty: Int, unitQty: Int = 1, proceed: () -> Unit) {
        val fresh = products.firstOrNull { it.id == p.id } ?: p
        if (wantedQty > currentQty && ExpiryOps.isExpired(fresh)) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Produk kedaluwarsa")
                .setMessage("${fresh.name} sudah kedaluwarsa (${ExpiryOps.display(fresh.expiry)}).\n\nTetap dijual?")
                .setPositiveButton("Tetap jual") { _, _ -> checkStockThen(fresh, currentQty, wantedQty, unitQty, proceed) }
                .setNegativeButton("Batal", null)
                .showWithTopClose()
            return
        }
        checkStockThen(fresh, currentQty, wantedQty, unitQty, proceed)
    }

    /** Pengecekan stok dalam renceng: [currentQty]/[wantedQty] dalam renceng jual baris ini, dikali [unitQty]. */
    private fun checkStockThen(fresh: Product, currentQty: Int, wantedQty: Int, unitQty: Int, proceed: () -> Unit) {
        val available = availableStock(fresh)
        val cartNow = cartRencengOf(fresh.id)
        val cartWanted = (cartNow - currentQty.toLong() * unitQty + wantedQty.toLong() * unitQty)
            .coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
        val exceeds = fresh.trackStock && cartWanted > available && cartWanted > cartNow && cartNow <= available
        if (!exceeds) {
            proceed()
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Stok tidak cukup")
            .setMessage(
                "Stok ${fresh.name} tinggal ${StockOps.formatQuantity(fresh, available.coerceAtLeast(0))}, sedangkan belanja menjadi ${StockOps.formatQuantity(fresh, cartWanted)}.\n\n" +
                    "Tetap tambahkan? (stok di Produk bisa disetel ulang kapan saja)"
            )
            .setPositiveButton("Tetap tambahkan") { _, _ -> proceed() }
            .setNegativeButton("Batal", null)
            .showWithTopClose()
    }

    private fun withStockCheck(item: ReceiptItem, wantedQty: Int, proceed: () -> Unit) {
        val p = productOf(item)
        if (p == null) proceed() else withStockCheck(p, item.qty, wantedQty, item.unitQty, proceed)
    }

    /** Tekan lama produk = tambah stok masuk. */
    private fun showRestockDialog(p: Product) {
        if (!p.trackStock) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Stok belum dihitung")
                .setMessage(
                    "Stok ${p.name} belum dihitung. Buka Ubah produk, centang \"Hitung stok produk ini\", " +
                        "lalu isi stok awalnya."
                )
                .setPositiveButton("Ubah produk") { _, _ -> showProductDialog(p) }
                .setNegativeButton("Batal", null)
                .showWithTopClose()
            return
        }
        val isiInfo = listOfNotNull(
            if (StoreType.isGrosir && p.hasPack) "1 pack = ${p.packQty} ${p.baseUnitWord}" else null,
            if (StoreType.isGrosir && p.hasDus && p.dusPackQty > 0) "1 dus = ${p.dusPackQty} pack (${p.dusQty} ${p.baseUnitWord})" else if (StoreType.isGrosir && p.hasDus) "1 dus = ${p.dusQty} ${p.baseUnitWord}" else null
        ).joinToString(", ")
        val restockMessage = "Stok sekarang: ${StockOps.formatQuantity(p, p.stock)}. Jumlah stok tetap disimpan dalam ${p.baseUnitWord}" +
            (if (isiInfo.isNotEmpty()) " ($isiInfo)." else ".")
        askNumber("Tambah stok ${p.name}", 1, restockMessage) { qty ->
            if (qty <= 0) return@askNumber
            try {
                val before = productStore.all().firstOrNull { it.id == p.id }?.stock ?: p.stock
                productStore.adjustStock(mapOf(p.id to qty))
                val after = productStore.all().firstOrNull { it.id == p.id }?.stock ?: (before + qty)
                runCatching { stockMovementStore.add(p.id, p.name, "Stok masuk", qty, before, after, "Tambah stok manual / barcode") }
                LocalBackup.autoBackup(this)
            } catch (e: Exception) {
                showError("Gagal menambah stok: ${e.message}")
                return@askNumber
            }
            products = productStore.all()
            renderProducts()
            val now = products.firstOrNull { it.id == p.id }?.stock ?: (p.stock + qty)
            toast("Stok ${p.name} sekarang $now")
        }
    }

    // ---------- Hutang & piutang ----------

    private var debtSearchQuery: String = ""

    private fun setupDebts() {
        val d = binding.sectionDebts
        d.edtDebtSearch.doAfterTextChanged { editable ->
            debtSearchQuery = editable?.toString()?.trim().orEmpty()
            renderDebts()
        }
        d.btnAddDebt.setOnClickListener { showCreateDebtDialog() }
        d.btnDebtFilter.setOnClickListener {
            showOnlyUnpaidDebts = !showOnlyUnpaidDebts
            renderDebts()
        }
        renderDebts()
    }

    private fun refreshDebts() {
        debts = debtStore.all()
        renderDebts()
        if (::customerStore.isInitialized) renderCustomers()
    }

    private fun money(value: Long): String = "Rp ${ReceiptFormatter.rupiah(value)}"

    /** Menampilkan nominal langsung dalam format Rupiah, misalnya Rp 100.000. */
    private fun formatRupiahInput(editText: EditText, prefix: String = "Rp. ") {
        var changing = false
        editText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(editable: android.text.Editable?) {
                if (changing) return
                val digits = editable?.toString()?.filter { it.isDigit() }?.take(12).orEmpty()
                val formatted = if (digits.isEmpty()) "" else "$prefix${ReceiptFormatter.rupiah(digits.toLongOrNull() ?: 0L)}"
                if (editable?.toString() != formatted) {
                    changing = true
                    try {
                        editText.setText(formatted)
                        // Panjang teks bisa lebih pendek dari [formatted] bila ada batas panjang di layout.
                        editText.setSelection(editText.text?.length ?: 0)
                    } finally {
                        changing = false
                    }
                }
            }
        })
    }

    private fun renderDebts() {
        val d = binding.sectionDebts
        if (!::debtStore.isInitialized) return
        debts = debtStore.all()
        val open = debts.filterNot { it.isPaid }
        val totalOpen = open.sumOf { it.remaining }
        val totalPaid = debts.sumOf { it.paid }
        d.txtDebtSummary.text = "Belum lunas: ${open.size} catatan\nSisa seluruh hutang: ${money(totalOpen)}\nTotal pembayaran diterima: ${money(totalPaid)}"
        d.btnDebtFilter.text = if (showOnlyUnpaidDebts) "Tampilkan: Hutang belum lunas" else "Tampilkan: Semua hutang"
        val filteredByStatus = if (showOnlyUnpaidDebts) debts.filterNot { it.isPaid } else debts
        val query = debtSearchQuery.trim()
        val shown = if (query.isBlank()) filteredByStatus else filteredByStatus.filter { debt ->
            val customer = customers.firstOrNull { it.id == debt.customerId }
            listOf(debt.customerName, debt.customerPhone, debt.title, debt.note, customer?.phone.orEmpty())
                .any { it.contains(query, ignoreCase = true) }
        }
        d.txtDebtCount.text = if (query.isBlank()) "${shown.size} catatan hutang" else "${shown.size} hasil pencarian dari ${filteredByStatus.size} catatan"
        d.debtsContainer.removeAllViews()
        d.txtEmptyDebts.isVisible = shown.isEmpty()
        d.txtEmptyDebts.text = if (debts.isEmpty()) "Belum ada catatan hutang.\nTekan ‘Catat hutang baru’ untuk mulai." else "Tidak ada hutang pada filter ini."
        shown.forEachIndexed { index, debt ->
            if (index > 0) {
                val line = View(this).apply { setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.divider)) }
                d.debtsContainer.addView(line, LinearLayout.LayoutParams(-1, dp(1)))
            }
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), dp(12), dp(10), dp(12))
            }
            val linkedCustomerForCard = customers.firstOrNull { it.id == debt.customerId }
            val titleRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val customerFace = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(40), dp(40)).apply { marginEnd = dp(10) }
                scaleType = ImageView.ScaleType.CENTER_CROP
                val facePath = linkedCustomerForCard?.facePhoto.orEmpty()
                val faceFile = facePath.takeIf { it.isNotBlank() }?.let(::File)
                if (faceFile != null && faceFile.exists()) setImageURI(Uri.fromFile(faceFile))
                else setImageResource(R.drawable.ic_evidence_face_3d)
            }
            val title = TextView(this).apply {
                text = "${debt.customerName}  •  ${if (debt.isPaid) "LUNAS" else "BELUM LUNAS"}"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f); setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, if (debt.isPaid) R.color.status_ok else R.color.text_primary))
            }
            titleRow.addView(customerFace)
            titleRow.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
            val details = TextView(this).apply {
                val createdLabel = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID")).format(Date(debt.createdAt))
                text = "${debt.title}\nDicatat: $createdLabel\nTotal hutang: ${money(debt.principal)}\nTerbayar: ${money(debt.paid)}\nSisa hutang: ${money(debt.remaining)}" +
                    (if (debt.dueDate.isNotBlank()) "\nJatuh tempo: ${debt.dueDate}" else "")
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(0, dp(6), 0, dp(6))
            }
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
            val detailButton = com.google.android.material.button.MaterialButton(this).apply {
                text = "Detail / Bayar"; textSize = 12f; setOnClickListener { showDebtDetails(debt.id) }
            }
            ButtonIcons.setIcon(detailButton, R.drawable.btn3d_wallet, 20, 6)
            actions.addView(detailButton, LinearLayout.LayoutParams(-2, dp(42)))
            card.addView(titleRow); card.addView(details); card.addView(actions)
            d.debtsContainer.addView(card)
        }
    }

    /** Satu foto profil pelanggan saja; bukti barang dan KTP hanya tersedia pada formulir hutang. */
    private fun addCustomerFacePhotoControl(parent: LinearLayout, initialPath: String, onChanged: (String) -> Unit) {
        var path = initialPath
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(8))
        }
        val preview = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_icon_soft)
            setOnClickListener { if (path.isNotBlank()) showEvidencePhoto(path, "Foto pelanggan") }
        }
        val label = TextView(this).apply {
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(dp(10), 0, dp(6), 0)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        fun refresh() {
            val file = path.takeIf { it.isNotBlank() }?.let(::File)
            if (file != null && file.exists()) {
                preview.setPadding(0, 0, 0, 0)
                preview.setImageURI(Uri.fromFile(file))
                preview.scaleType = ImageView.ScaleType.CENTER_CROP
                label.text = "Foto pelanggan\nFoto tersimpan"
            } else {
                preview.setImageResource(R.drawable.ic_evidence_face_3d)
                preview.setPadding(dp(7), dp(7), dp(7), dp(7))
                preview.scaleType = ImageView.ScaleType.CENTER_INSIDE
                label.text = "Foto pelanggan\nBelum ada foto (opsional)"
            }
        }
        val button = com.google.android.material.button.MaterialButton(this).apply {
            text = if (path.isBlank()) "Ambil foto" else "Ganti"
            textSize = 11f
            ButtonIcons.setIcon(this, R.drawable.btn3d_camera, 18, 4)
            setOnClickListener {
                chooseEvidenceSource(0, "Foto pelanggan") { newPath ->
                    val previous = path
                    if (previous.isNotBlank() && previous != newPath) runCatching { File(previous).delete() }
                    path = newPath
                    onChanged(path)
                    refresh()
                    this.text = if (path.isBlank()) "Ambil foto" else "Ganti"
                }
            }
        }
        refresh()
        row.addView(preview)
        row.addView(label)
        row.addView(button)
        parent.addView(TextView(this).apply {
            text = "Foto profil pelanggan (opsional)"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setTypeface(typeface, Typeface.BOLD)
        })
        parent.addView(row)
    }

    /** Tiga bukti foto opsional khusus catatan hutang. Foto diperkecil dan disimpan lokal. */
    private fun addEvidencePhotoControls(parent: LinearLayout, paths: Array<String>, onChanged: (Int, String) -> Unit) {
        val heading = TextView(this).apply {
            text = "Bukti foto (semua opsional)"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(12), 0, dp(6))
        }
        parent.addView(heading)
        val labels = listOf("Foto wajah", "Foto barang / struk", "Foto KTP")
        labels.forEachIndexed { index, label ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(5), 0, dp(5))
            }
            val preview = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = ContextCompat.getDrawable(this@MainActivity, R.drawable.bg_icon_soft)
                val size = dp(58)
                layoutParams = LinearLayout.LayoutParams(size, size)
                setOnClickListener { if (paths[index].isNotBlank()) showEvidencePhoto(paths[index], label) }
            }
            fun refreshPreview() {
                val file = paths[index].takeIf { it.isNotBlank() }?.let(::File)
                if (file != null && file.exists()) {
                    preview.setPadding(0, 0, 0, 0)
                    preview.setImageURI(Uri.fromFile(file))
                    preview.scaleType = ImageView.ScaleType.CENTER_CROP
                } else {
                    preview.setImageResource(listOf(
                        R.drawable.ic_evidence_face_3d,
                        R.drawable.ic_evidence_item_3d,
                        R.drawable.ic_evidence_ktp_3d
                    )[index])
                    preview.scaleType = ImageView.ScaleType.CENTER_INSIDE
                    preview.setPadding(dp(7), dp(7), dp(7), dp(7))
                }
            }
            refreshPreview()
            val text = TextView(this).apply {
                this.text = "$label\n${if (paths[index].isBlank()) "Belum ada foto" else "Foto tersimpan"}"
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                setPadding(dp(10), 0, dp(6), 0)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            }
            val button = com.google.android.material.button.MaterialButton(this).apply {
                this.text = if (paths[index].isBlank()) "Tambah" else "Ganti"
                textSize = 11f
                ButtonIcons.setIcon(this, R.drawable.btn3d_camera, 18, 4)
                setOnClickListener {
                    chooseEvidenceSource(index, label) { path ->
                        val previous = paths[index]
                        if (previous.isNotBlank() && previous != path) runCatching { File(previous).delete() }
                        paths[index] = path
                        onChanged(index, path)
                        refreshPreview()
                        text.text = "$label\n${if (path.isBlank()) "Belum ada foto" else "Foto tersimpan"}"
                        this.text = if (path.isBlank()) "Tambah" else "Ganti"
                    }
                }
            }
            row.addView(preview); row.addView(text); row.addView(button)
            parent.addView(row)
        }
        parent.addView(TextView(this).apply {
            text = "Foto dikompres otomatis (maksimal 800 piksel, target sekitar 100–200 KB)."
            textSize = 11f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, dp(2), 0, dp(8))
        })
    }

    private fun chooseEvidenceSource(index: Int, label: String, onSaved: (String) -> Unit) {
        showIconChoiceDialog(
            label, R.drawable.btn3d_user,
            listOf(
                "Ambil foto dengan kamera" to R.drawable.btn3d_camera,
                "Pilih dari galeri" to R.drawable.btn3d_photo,
                "Hapus foto" to R.drawable.btn3d_trash
            )
        ) { which ->
            when (which) {
                0 -> {
                    val file = File(cacheDir, "evidence_capture_${System.currentTimeMillis()}.jpg")
                    pendingEvidenceCameraFile = file
                    pendingEvidenceCallback = onSaved
                    pendingEvidencePrefix = "evidence_$index"
                    val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
                    evidenceCameraLauncher.launch(uri)
                }
                1 -> {
                    pendingEvidenceCallback = onSaved
                    pendingEvidencePrefix = "evidence_$index"
                    evidenceGalleryLauncher.launch("image/*")
                }
                2 -> onSaved("")
            }
        }
    }

    private fun showEvidencePhoto(path: String, title: String) {
        val file = File(path)
        if (!file.exists()) { toast("File foto tidak ditemukan"); return }
        val image = ImageView(this).apply {
            setImageURI(Uri.fromFile(file))
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        MaterialAlertDialogBuilder(this).setTitle(title).setView(image).setPositiveButton("Tutup", null).show()
    }

    private fun showCreateDebtDialog() {
        if (customers.isEmpty()) {
            MaterialAlertDialogBuilder(this).setTitle("Pelanggan belum tersedia")
                .setMessage("Tambahkan data pelanggan terlebih dahulu agar catatan hutang tersimpan atas nama yang benar.")
                .setPositiveButton("Tambah pelanggan") { _, _ -> openPage(Page.CUSTOMERS) }
                .setNegativeButton("Batal", null).showWithTopClose()
            return
        }
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(8), dp(22), 0) }
        val customerSearch = EditText(this).apply {
            hint = "Cari nama / nomor HP pelanggan..."
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
        }
        val customerSpinner = Spinner(this)
        val customerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            customers.map { "${it.name}${if (it.phone.isNotBlank()) " • ${it.phone}" else ""}" })
        customerSpinner.adapter = customerAdapter
        var visibleCustomers = customers.toList()
        var selectedCustomerId = customers.first().id
        customerSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                visibleCustomers.getOrNull(position)?.let { selectedCustomerId = it.id }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        customerSearch.doAfterTextChanged { editable ->
            val q = editable?.toString()?.trim().orEmpty()
            val matches = customers.filter { it.name.contains(q, true) || it.phone.contains(q, true) }
            visibleCustomers = matches
            customerAdapter.clear()
            customerAdapter.addAll(matches.map { "${it.name}${if (it.phone.isNotBlank()) " • ${it.phone}" else ""}" })
            customerAdapter.notifyDataSetChanged()
            if (matches.isNotEmpty()) {
                val keep = matches.indexOfFirst { it.id == selectedCustomerId }
                customerSpinner.setSelection(if (keep >= 0) keep else 0)
                if (keep < 0) selectedCustomerId = matches.first().id
            }
        }
        fun field(hint: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText = EditText(this).apply {
            this.hint = hint; inputType = type; setSingleLine(type != InputType.TYPE_CLASS_TEXT)
        }
        val title = field("Keperluan / nama hutang (contoh: Belanja sembako)")
        val amount = field("Nominal hutang (Rp)", InputType.TYPE_CLASS_NUMBER)
        formatRupiahInput(amount)
        // Tanggal jatuh tempo ditampilkan sebagai tombol kalender yang lebar,
        // bukan EditText + dua tombol dalam satu baris yang membuat teks terpotong.
        var dueDateValue = ""
        val dueRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val chooseDue = com.google.android.material.button.MaterialButton(this).apply {
            text = "Pilih tanggal jatuh tempo"
            textSize = 13f
            isAllCaps = false
            minWidth = 0
            setIconTint(null)
            icon = ContextCompat.getDrawable(this@MainActivity, R.drawable.btn3d_calendar)
            iconSize = dp(24)
            iconGravity = com.google.android.material.button.MaterialButton.ICON_GRAVITY_TEXT_START
            iconPadding = dp(8)
            layoutParams = LinearLayout.LayoutParams(0, dp(52), 1f).apply {
                marginEnd = dp(8)
            }
            setOnClickListener {
                val now = Calendar.getInstance()
                DatePickerDialog(this@MainActivity, { _, year, month, day ->
                    dueDateValue = String.format(Locale("id", "ID"), "%02d/%02d/%04d", day, month + 1, year)
                    text = dueDateValue
                }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).apply {
                    datePicker.minDate = System.currentTimeMillis() - 1000L
                }.show()
            }
        }
        val clearDue = com.google.android.material.button.MaterialButton(this).apply {
            text = "Hapus"
            textSize = 12f
            isAllCaps = false
            minWidth = 0
            layoutParams = LinearLayout.LayoutParams(dp(88), dp(52))
            setPadding(dp(8), 0, dp(8), 0)
            ButtonIcons.setIcon(this, R.drawable.btn3d_close, 18, 4)
            setOnClickListener {
                dueDateValue = ""
                chooseDue.text = "Pilih tanggal jatuh tempo"
            }
        }
        dueRow.addView(chooseDue)
        dueRow.addView(clearDue)
        val note = field("Catatan tambahan (opsional)")
        // Foto bukti khusus untuk catatan hutang ini; tidak mengambil foto barang/KTP dari profil pelanggan.
        val debtEvidence = arrayOf("", "", "")
        wrap.addView(TextView(this).apply { text = "Pilih pelanggan"; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary)); setPadding(0, dp(8), 0, dp(4)) })
        wrap.addView(customerSearch)
        wrap.addView(customerSpinner)
        listOf(title, amount, note).forEach { wrap.addView(it) }
        wrap.addView(TextView(this).apply {
            text = "Tanggal jatuh tempo (opsional)"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(0, dp(8), 0, dp(2))
        })
        wrap.addView(dueRow)
        wrap.addView(TextView(this).apply {
            text = "Pengingat otomatis: H-3, H-1, hari H, H+1, H+3, H+7, lalu setiap 7 hari sampai lunas."
            textSize = 11f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, dp(2), 0, dp(8))
        })
        addEvidencePhotoControls(wrap, debtEvidence) { index, path -> debtEvidence[index] = path }
        val debtFormScroll = ScrollView(this).apply {
            isFillViewport = true
            addView(wrap)
        }
        MaterialAlertDialogBuilder(this).setTitle("Catat hutang baru").setView(debtFormScroll)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan hutang", null)
            .create().also { dialog ->
                dialog.setOnShowListener {
                    ButtonIcons.decorateDialog(dialog)
                    dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                        val value = parseNumber(amount.text?.toString())
                        if (title.text.isNullOrBlank() || value == null || value <= 0L) {
                            toast("Isi keterangan dan nominal hutang yang benar"); return@setOnClickListener
                        }
                        val customer = customers.firstOrNull { it.id == selectedCustomerId }
                        if (visibleCustomers.isEmpty() || customer == null) { toast("Pilih pelanggan yang sesuai dari hasil pencarian"); return@setOnClickListener }
                        runCatching {
                            debtStore.add(Debt(0L, customer.id, customer.name, title.text.toString().trim(), value,
                                System.currentTimeMillis(), dueDateValue, note.text.toString().trim(),
                                facePhoto = debtEvidence[0], itemPhoto = debtEvidence[1], idPhoto = debtEvidence[2],
                                customerPhone = customer.phone))
                        }.onSuccess { savedDebt ->
                            reportDebtTelegram("🧾 HUTANG BARU DICATAT", savedDebt, "Hutang baru berhasil dicatat.")
                            if (savedDebt.dueDate.isNotBlank()) DebtReminderScheduler.schedule(this@MainActivity, savedDebt)
                            refreshDebts()
                            dialog.dismiss()
                            toast(if (savedDebt.dueDate.isBlank()) "Hutang berhasil dicatat" else "Hutang tersimpan. Pengingat jatuh tempo diaktifkan")
                        }
                            .onFailure { toast("Gagal menyimpan hutang: ${it.message}") }
                    }
                }
                dialog.showWithTopClose()
            }
    }

    /** Menyimpan transaksi penjualan sekaligus membuat piutang dari sisa pembayaran. */
    private fun showInstallmentSaleDialog() {
        val data = buildReceiptData()
        if (!validateReceipt(data)) return
        val total = data.total
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(8), dp(22), 0)
        }
        val search = EditText(this).apply {
            hint = "Cari nama / nomor HP pelanggan (opsional)"
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_SEARCH
        }
        val spinner = Spinner(this)
        val options = mutableListOf<com.printerstruk.app.customer.Customer?>().apply {
            add(null)
            addAll(customers)
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            options.map { c -> if (c == null) "Pelanggan umum / tanpa nama" else "${c.name}${if (c.phone.isNotBlank()) " • ${c.phone}" else ""}" })
        spinner.adapter = adapter
        var visible = options.toList()
        var selectedId = currentCustomer?.id ?: 0L
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedId = visible.getOrNull(position)?.id ?: 0L
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        search.doAfterTextChanged { value ->
            val q = value?.toString()?.trim().orEmpty()
            val matches = customers.filter { it.name.contains(q, true) || it.phone.contains(q, true) }
            visible = listOf(null) + matches
            adapter.clear()
            adapter.addAll(visible.map { c -> if (c == null) "Pelanggan umum / tanpa nama" else "${c.name}${if (c.phone.isNotBlank()) " • ${c.phone}" else ""}" })
            adapter.notifyDataSetChanged()
            val index = visible.indexOfFirst { (it?.id ?: 0L) == selectedId }
            spinner.setSelection(if (index >= 0) index else 0)
            if (index < 0) selectedId = 0L
        }
        fun input(hintText: String, type: Int = InputType.TYPE_CLASS_TEXT) = EditText(this).apply {
            hint = hintText
            inputType = type
            setSingleLine(true)
        }
        val paid = input("Pembayaran awal (Rp) — boleh 0", InputType.TYPE_CLASS_NUMBER)
        paid.setText("0")
        formatRupiahInput(paid)
        var dueDate = ""
        val due = com.google.android.material.button.MaterialButton(this).apply {
            text = "Pilih tanggal jatuh tempo (opsional)"
            isAllCaps = false
            ButtonIcons.setIcon(this, R.drawable.btn3d_calendar, 22)
            setOnClickListener {
                val now = Calendar.getInstance()
                DatePickerDialog(this@MainActivity, { _, year, month, day ->
                    dueDate = String.format(Locale("id", "ID"), "%02d/%02d/%04d", day, month + 1, year)
                    text = dueDate
                }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).apply {
                    datePicker.minDate = System.currentTimeMillis() - 1000L
                }.show()
            }
        }
        val note = input("Catatan hutang (opsional)")
        // Ikon 3D cicilan di bagian atas dialog.
        wrap.addView(ImageView(this).apply {
            setImageResource(R.drawable.btn3d_installment)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(dp(56), dp(56)).apply { bottomMargin = dp(4) })
        wrap.addView(TextView(this).apply { text = "Total belanja: ${money(total)}"; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary)); textSize = 16f; setPadding(0, dp(4), 0, dp(8)) })
        // Pelanggan yang sudah dipilih di halaman Transaksi langsung dipakai, tidak perlu dipilih lagi.
        val chosenCustomer = currentCustomer
        if (chosenCustomer != null) {
            wrap.addView(TextView(this).apply {
                text = "Pelanggan: ${chosenCustomer.name}${if (chosenCustomer.phone.isNotBlank()) " • ${chosenCustomer.phone}" else ""}"
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                textSize = 15f
                setTypeface(typeface, Typeface.BOLD)
                setPadding(0, dp(2), 0, dp(8))
            })
        } else {
            wrap.addView(TextView(this).apply { text = "Pelanggan (opsional)"; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary)) })
            wrap.addView(search)
            wrap.addView(spinner)
        }
        // Metode pembayaran awal (DP): Cash masuk laci; Transfer/QRIS tidak masuk laci kasir.
        val dpMethodGroup = android.widget.RadioGroup(this).apply {
            orientation = android.widget.RadioGroup.HORIZONTAL
            setPadding(0, dp(4), 0, dp(4))
        }
        val dpMethodButtons = linkedMapOf<String, android.widget.RadioButton>()
        listOf(
            PayMethod.CASH to "Cash",
            PayMethod.TRANSFER to "Transfer",
            PayMethod.QRIS to "QRIS"
        ).forEach { (method, label) ->
            val radio = android.widget.RadioButton(this).apply {
                id = View.generateViewId()
                text = label
                isChecked = method == PayMethod.CASH
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            }
            dpMethodButtons[method] = radio
            dpMethodGroup.addView(radio, android.widget.RadioGroup.LayoutParams(0, -2, 1f))
        }
        val dpMethodHint = TextView(this).apply {
            text = "Cash masuk ke laci kasir."
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
        }
        dpMethodGroup.setOnCheckedChangeListener { _, _ ->
            val m = dpMethodButtons.entries.firstOrNull { it.value.isChecked }?.key ?: PayMethod.CASH
            dpMethodHint.text = if (PayMethod.isCash(m)) "Cash masuk ke laci kasir." else "${PayMethod.label(m)} tidak masuk ke laci kasir."
        }
        wrap.addView(TextView(this).apply {
            text = "Metode pembayaran awal (DP)"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(0, dp(10), 0, dp(2))
        })
        wrap.addView(dpMethodGroup)
        wrap.addView(dpMethodHint)
        wrap.addView(paid)
        val remainingText = TextView(this).apply { text = "Sisa hutang: ${money(total)}"; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary)); setPadding(0, dp(4), 0, dp(4)) }
        wrap.addView(remainingText)
        paid.doAfterTextChanged {
            val amount = parseNumber(paid.text?.toString()) ?: 0L
            remainingText.text = "Sisa hutang: ${money((total - amount).coerceAtLeast(0L))}"
        }
        wrap.addView(due)
        wrap.addView(note)
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(wrap) }
        MaterialAlertDialogBuilder(this).setTitle("Catat transaksi sebagai cicilan")
            .setView(scroll).setNegativeButton("Batal", null).setPositiveButton("Simpan cicilan", null)
            .create().also { dialog ->
                dialog.setOnShowListener {
                    ButtonIcons.decorateDialog(dialog)
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val firstPayment = parseNumber(paid.text?.toString()) ?: 0L
                        if (firstPayment < 0L || firstPayment > total) {
                            toast("Pembayaran awal tidak boleh melebihi total belanja ${money(total)}")
                            return@setOnClickListener
                        }
                        val customer = customers.firstOrNull { it.id == selectedId }
                        if (selectedId > 0L && customer == null) {
                            toast("Pelanggan yang dipilih tidak ditemukan")
                            return@setOnClickListener
                        }
                        if (isCartSaved()) {
                            toast("Transaksi ini sudah tersimpan. Mulai transaksi berikutnya sebelum mencatat cicilan lain.")
                            return@setOnClickListener
                        }
                        val dpMethod = dpMethodButtons.entries.firstOrNull { it.value.isChecked }?.key ?: PayMethod.CASH
                        val dpData = data.copy(method = dpMethod)
                        dialog.dismiss()
                        // Pastikan pelanggan yang dipilih pada dialog cicilan juga tersimpan
                        // pada Riwayat transaksi, bukan hanya pada catatan hutang.
                        currentCustomer = customer
                        updateCustomerUi()
                        guardSavedSaleChange {
                            recordSale(dpData, printed = false, deferTelegram = true) { savedSale ->
                                runCatching {
                                    val debtTitle = "Pembelian ${data.receiptNo}"
                                    val savedDebt = debtStore.add(Debt(
                                        0L, customer?.id ?: 0L,
                                        customer?.name ?: "Pelanggan umum",
                                        debtTitle, total, System.currentTimeMillis(), dueDate,
                                        note.text?.toString()?.trim().orEmpty(),
                                        customerPhone = customer?.phone.orEmpty()
                                    ))
                                    val finalDebt = if (firstPayment > 0L) debtStore.addPayment(savedDebt.id, firstPayment, "Pembayaran awal transaksi ${data.receiptNo}", dpMethod) ?: savedDebt else savedDebt
                                    finalDebt
                                }.onSuccess { debt ->
                                    reportDebtTelegram("🧾 HUTANG BARU DARI TRANSAKSI CICILAN", debt,
                                        "Transaksi ${data.receiptNo} berhasil dicatat. Pembayaran awal: ${money(firstPayment)} (${PayMethod.label(dpMethod)}). Sisa hutang: ${money(debt.remaining)}.")
                                    // Laporan transaksi dikirim setelah hutang tercatat, dengan status cicilan (bukan Lunas).
                                    reportSaleToTelegram(savedSale, previous = null, creditPaid = firstPayment)
                                    if (debt.dueDate.isNotBlank()) DebtReminderScheduler.schedule(this@MainActivity, debt)
                                    refreshDebts()
                                    if (binding.sectionHistory.root.isVisible) refreshHistory()
                                    refreshHome()
                                    startNewTransaction()
                                    val creditData = dpData.copy(creditPaid = firstPayment)
                                    val choices = arrayOf("Cetak struk belanja", "Cetak bukti hutang", "Cetak keduanya", "Nanti saja")
                                    MaterialAlertDialogBuilder(this@MainActivity)
                                        .setTitle("Cicilan berhasil disimpan")
                                        .setMessage("Total: ${money(total)}\nDibayar: ${money(firstPayment)} (${PayMethod.label(dpMethod)})\nSisa hutang: ${money(debt.remaining)}")
                                        .setItems(choices) { _, which ->
                                            when (which) {
                                                0 -> sendReceipt(creditData)
                                                1 -> printDebtReceipt(debt, DebtReceiptKind.DEBT)
                                                2 -> { sendReceipt(creditData); printDebtReceipt(debt, DebtReceiptKind.DEBT) }
                                            }
                                        }.show()
                                }.onFailure { error ->
                                    reportSaleToTelegram(savedSale, previous = null, creditPaid = firstPayment)
                                    toast("Penjualan tersimpan, tetapi catatan hutang gagal dibuat: ${error.message}. Segera catat hutang secara manual.")
                                }
                            }
                        }
                    }
                }
                dialog.showWithTopClose()
            }
    }

    // ---------- Jadwal buka/tutup toko & daftar cek ----------

    private class CheckItem(val title: String, val detail: String, val ok: Boolean, val action: () -> Unit)

    /** Daftar yang perlu dicek pemilik. Tiap item: ✓ bila sudah sesuai, ✗ bila perlu dicek ulang. */
    private fun buildChecklist(phase: StoreSchedule.Phase): List<CheckItem> {
        val open = phase == StoreSchedule.Phase.OPEN
        val items = mutableListOf<CheckItem>()
        val idLocale = Locale("id", "ID")
        fun rp(v: Long) = "Rp. ${ReceiptFormatter.rupiah(v)}"
        val all = productStore.all()

        // 1. Cek stok toko (dicatat otomatis dari halaman Cek stok)
        val rec = StoreSchedule.getRecord(this, phase, "stockcheck")
        items += CheckItem(
            if (open) "Cek stok toko" else "Cek stok akhir hari",
            when {
                rec == "ok" -> "Stok toko sesuai dengan aplikasi"
                rec != null && rec.startsWith("diff:") -> "Ada ${rec.removePrefix("diff:")} produk yang selisih, cek ulang"
                rec == "partial" -> "Belum semua produk dicek"
                else -> "Belum dicek"
            },
            rec == "ok"
        ) { selectRoot(Page.STOCKCHECK) }

        val cashDay = cashFloatStore.get(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
        if (open) {
            // 2. Modal kas / uang receh
            items += CheckItem(
                "Modal kas hari ini",
                if (cashDay != null) "Modal ${rp(cashDay.opening)} sudah dicatat" else "Belum diisi",
                cashDay != null
            ) { openPage(Page.CASH) }

            // 3. Stok menipis / habis
            val low = all.count { StockOps.isLow(it) }
            items += CheckItem(
                "Stok menipis / habis",
                if (low == 0) "Semua stok aman" else "$low produk menipis atau habis, siapkan belanja",
                low == 0
            ) { selectRoot(Page.LOWSTOCK) }

            // 4. Kedaluwarsa
            val expired = all.count { ExpiryOps.isExpired(it) }
            items += CheckItem(
                "Produk kedaluwarsa",
                if (expired == 0) "Tidak ada produk kedaluwarsa" else "$expired produk sudah kedaluwarsa, tarik dari rak",
                expired == 0
            ) { selectRoot(Page.LOWSTOCK) }

            // 5. Barang hilang
            val lost = lostItemStore.all().count { !it.isFound }
            items += CheckItem(
                "Barang hilang",
                if (lost == 0) "Tidak ada barang hilang yang belum ketemu" else "$lost catatan belum ketemu",
                lost == 0
            ) { openPage(Page.LOSTITEMS) }

            // 6. Printer
            val printerOk = PrinterConnection.isConnected
            items += CheckItem(
                "Printer struk",
                if (printerOk) "Printer terhubung" else "Printer belum terhubung",
                printerOk
            ) { openPage(Page.PRINTER) }
        } else {
            // 2. Hitung uang di laci
            val countOk = cashDay != null && cashDay.isClosed && cashDay.difference == 0L
            items += CheckItem(
                "Uang di laci kas",
                when {
                    cashDay == null -> "Modal kas hari ini belum diisi"
                    !cashDay.isClosed -> "Uang di laci belum dihitung"
                    cashDay.difference == 0L -> "Uang di laci sesuai"
                    else -> "Selisih ${rp(kotlin.math.abs(cashDay.difference))}, hitung ulang"
                },
                countOk
            ) { openPage(Page.CASH) }

            // 3. Hutang pelanggan lewat jatuh tempo
            val parser = SimpleDateFormat("dd/MM/yyyy", idLocale).apply { isLenient = false }
            val startToday = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
            }.timeInMillis
            val overdue = debtStore.all().count { d ->
                !d.isPaid && d.dueDate.isNotBlank() &&
                    (runCatching { parser.parse(d.dueDate)?.time }.getOrNull() ?: Long.MAX_VALUE) < startToday
            }
            items += CheckItem(
                "Hutang pelanggan",
                if (overdue == 0) "Tidak ada yang lewat jatuh tempo" else "$overdue hutang lewat jatuh tempo, tagih",
                overdue == 0
            ) { openPage(Page.DEBTS) }

            // 4. Hutang supplier lewat jatuh tempo
            val supplierOverdue = supplierDebtStore.all().count { it.isOverdue }
            items += CheckItem(
                "Hutang supplier",
                if (supplierOverdue == 0) "Tidak ada yang lewat jatuh tempo" else "$supplierOverdue hutang supplier lewat jatuh tempo",
                supplierOverdue == 0
            ) { showSupplierDebts() }

            // 5. Pesanan nanti
            val pending = pendingOrderStore.all().count { !it.isDone }
            items += CheckItem(
                "Pesanan nanti",
                if (pending == 0) "Tidak ada pesanan yang menunggu" else "$pending pesanan belum selesai",
                pending == 0
            ) { pendingOpenOrderId = null; openPage(Page.PENDING) }

            // 6. Rekap penjualan hari ini
            val seen = StoreSchedule.getRecord(this, phase, "report") != null
            items += CheckItem(
                "Rekap penjualan hari ini",
                if (seen) "Rekap sudah dilihat" else "Belum dilihat",
                seen
            ) {
                StoreSchedule.record(this, phase, "report", "1")
                openPage(Page.REPORT)
            }
        }
        return items
    }

    private fun refreshHomeChecklist() {
        if (!::binding.isInitialized) return
        val h = binding.sectionHome
        val phase = StoreSchedule.activePhase(this)
        if (phase == null) { h.cardHomeChecklist.isVisible = false; return }
        val cfg = StoreSchedule.load(this)
        val items = runCatching { buildChecklist(phase) }.getOrNull() ?: run { h.cardHomeChecklist.isVisible = false; return }
        val bad = items.count { !it.ok }
        // Setelah semua item checklist sesuai, kartu pengingat tidak ditampilkan lagi.
        if (bad == 0) { h.cardHomeChecklist.isVisible = false; return }
        val open = phase == StoreSchedule.Phase.OPEN
        h.txtHomeChecklistTitle.text = if (open) "Cek sebelum toko buka (${StoreSchedule.fmt(cfg.openMin)})"
            else "Cek sebelum toko tutup (${StoreSchedule.fmt(cfg.closeMin)})"
        h.txtHomeChecklistDetail.text = if (bad == 0) "Semua sudah sesuai" else "$bad dari ${items.size} perlu dicek, ketuk untuk melihat"
        h.txtHomeChecklistStatus.text = if (bad == 0) "✓" else "✗"
        h.txtHomeChecklistStatus.setTextColor(ContextCompat.getColor(this, if (bad == 0) R.color.status_ok else R.color.status_error))
        h.cardHomeChecklist.setOnClickListener { showChecklistDialog(phase) }
        h.cardHomeChecklist.isVisible = true
    }

    private fun showChecklistDialog(phase: StoreSchedule.Phase) {
        val cfg = StoreSchedule.load(this)
        val items = buildChecklist(phase)
        val open = phase == StoreSchedule.Phase.OPEN
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val badColor = ContextCompat.getColor(this, R.color.status_error)
        val primary = ContextCompat.getColor(this, R.color.text_primary)
        val secondary = ContextCompat.getColor(this, R.color.text_secondary)
        var dialog: androidx.appcompat.app.AlertDialog? = null

        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), dp(4)) }
        box.addView(TextView(this).apply {
            text = if (cfg.enabled) "Buka ${StoreSchedule.fmt(cfg.openMin)} • Tutup ${StoreSchedule.fmt(cfg.closeMin)}"
                else "Jadwal toko belum diaktifkan"
            textSize = 12f; setTextColor(secondary)
        })
        val bad = items.count { !it.ok }
        box.addView(TextView(this).apply {
            text = if (bad == 0) "✓ Semua sudah sesuai" else "✗ $bad perlu dicek ulang • ${items.size - bad} sesuai"
            textSize = 14f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(if (bad == 0) okColor else badColor)
            setPadding(0, dp(6), 0, dp(6))
        })
        val ripple = TypedValue().also { theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true) }
        items.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(10), 0, dp(10))
                isClickable = true; isFocusable = true
                setBackgroundResource(ripple.resourceId)
                setOnClickListener { dialog?.dismiss(); item.action() }
            }
            row.addView(TextView(this).apply {
                text = if (item.ok) "✓" else "✗"
                textSize = 24f; setTypeface(typeface, Typeface.BOLD); gravity = Gravity.CENTER
                setTextColor(if (item.ok) okColor else badColor)
                layoutParams = LinearLayout.LayoutParams(dp(36), ViewGroup.LayoutParams.WRAP_CONTENT)
            })
            val col = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            col.addView(TextView(this).apply { text = item.title; textSize = 15f; setTypeface(typeface, Typeface.BOLD); setTextColor(primary) })
            col.addView(TextView(this).apply { text = item.detail; textSize = 12f; setTextColor(if (item.ok) secondary else badColor) })
            row.addView(col)
            row.addView(TextView(this).apply { text = "›"; textSize = 24f; setTextColor(secondary) })
            box.addView(row)
            box.addView(View(this).apply {
                setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.divider))
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1))
            })
        }
        box.addView(com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            isAllCaps = false
            text = if (open) "Lihat cek sebelum tutup" else "Lihat cek sebelum buka"
            setOnClickListener {
                dialog?.dismiss()
                showChecklistDialog(if (open) StoreSchedule.Phase.CLOSE else StoreSchedule.Phase.OPEN)
            }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(12) })
        box.addView(com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            isAllCaps = false
            text = "Atur jadwal & pengingat"
            setOnClickListener { dialog?.dismiss(); showScheduleSettings() }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })

        dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (open) "Cek sebelum toko buka" else "Cek sebelum toko tutup")
            .setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton("Tutup", null)
            .create()
        dialog?.setOnDismissListener { refreshHomeChecklist() }
        dialog?.show()
    }

    private fun showScheduleSettings() {
        val cfg = StoreSchedule.load(this)
        var enabled = cfg.enabled
        var openMin = cfg.openMin
        var closeMin = cfg.closeMin
        var lead = cfg.leadMin
        var days: Set<Int> = cfg.days
        // Urutan tampil Senin..Minggu, nilai = Calendar.DAY_OF_WEEK.
        val dayValues = listOf(2, 3, 4, 5, 6, 7, 1)
        val dayNames = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        val leadValues = listOf(5, 10, 15, 30, 60)

        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), dp(4)) }
        val switch = com.google.android.material.materialswitch.MaterialSwitch(this).apply {
            text = "Aktifkan jadwal & pengingat"
            isChecked = enabled
            setOnCheckedChangeListener { _, checked -> enabled = checked }
        }
        fun outlined() = com.google.android.material.button.MaterialButton(
            this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply { isAllCaps = false }
        val btnOpen = outlined(); val btnClose = outlined(); val btnLead = outlined(); val btnDays = outlined()
        fun refresh() {
            btnOpen.text = "Jam buka: ${StoreSchedule.fmt(openMin)}"
            btnClose.text = "Jam tutup: ${StoreSchedule.fmt(closeMin)}"
            btnLead.text = "Pengingat: $lead menit sebelumnya"
            btnDays.text = "Hari buka: " + if (days.size == 7) "setiap hari"
                else dayValues.indices.filter { dayValues[it] in days }.joinToString(", ") { dayNames[it].take(3) }
        }
        btnOpen.setOnClickListener {
            android.app.TimePickerDialog(this, { _, h, m -> openMin = h * 60 + m; refresh() }, openMin / 60, openMin % 60, true).show()
        }
        btnClose.setOnClickListener {
            android.app.TimePickerDialog(this, { _, h, m -> closeMin = h * 60 + m; refresh() }, closeMin / 60, closeMin % 60, true).show()
        }
        btnLead.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Pengingat sebelum toko tutup")
                .setItems(leadValues.map { "$it menit" }.toTypedArray()) { _, which -> lead = leadValues[which]; refresh() }
                .show()
        }
        btnDays.setOnClickListener {
            val checked = BooleanArray(7) { dayValues[it] in days }
            MaterialAlertDialogBuilder(this)
                .setTitle("Hari toko buka")
                .setMultiChoiceItems(dayNames.toTypedArray(), checked) { _, i, c -> checked[i] = c }
                .setPositiveButton("OK") { _, _ ->
                    days = dayValues.indices.filter { checked[it] }.map { dayValues[it] }.toSet()
                    refresh()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
        refresh()
        box.addView(switch)
        listOf(btnOpen, btnClose, btnLead, btnDays).forEach {
            box.addView(it, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
        }
        box.addView(TextView(this).apply {
            text = "Notifikasi pengingat hanya muncul sebelum jam tutup, berisi daftar yang perlu dicek " +
                "(stok akhir, uang di laci, hutang, pesanan, dan rekap penjualan). Ketuk notifikasi untuk langsung membukanya."
            textSize = 12f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, dp(12), 0, 0)
        })

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Jadwal toko & pengingat")
            .setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (closeMin <= openMin) { toast("Jam tutup harus setelah jam buka"); return@setOnClickListener }
            if (days.isEmpty()) { toast("Pilih minimal satu hari buka"); return@setOnClickListener }
            StoreSchedule.save(this, ScheduleConfig(enabled, openMin, closeMin, lead, days))
            StoreSchedule.ensureChannel(this)
            StoreSchedule.schedule(this)
            if (enabled) ensureDebtReminderNotifications()   // sekaligus meminta izin notifikasi bila perlu
            refreshHomeChecklist()
            toast(if (enabled) "Jadwal tersimpan, pengingat aktif" else "Jadwal tersimpan, pengingat dimatikan")
            dialog.dismiss()
        }
    }

    private fun ensureDebtReminderNotifications() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            val channel = android.app.NotificationChannel(
                DebtReminderReceiver.CHANNEL_ID,
                "Pengingat jatuh tempo hutang",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Pengingat satu hari sebelum dan pada tanggal jatuh tempo hutang" }
            manager.createNotificationChannel(channel)
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7401)
        }
    }

    private fun showDebtDetails(debtId: Long) {
        val debt = debtStore.all().firstOrNull { it.id == debtId } ?: return
        val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        val message = buildString {
            append("Pelanggan: ${debt.customerName}\n")
            val linkedPhone = debt.customerPhone.ifBlank { customers.firstOrNull { it.id == debt.customerId }?.phone.orEmpty() }
            if (linkedPhone.isNotBlank()) append("Nomor HP: $linkedPhone\n")
            append("Keterangan: ${debt.title}\n")
            append("Tanggal dibuat: ${dateFmt.format(Date(debt.createdAt))}\n")
            if (debt.dueDate.isNotBlank()) append("Jatuh tempo: ${debt.dueDate}\n")
            append("\nTotal hutang: ${money(debt.principal)}\n")
            append("Sudah dibayar: ${money(debt.paid)}\n")
            append("Sisa hutang: ${money(debt.remaining)}\n")
            append("Status: ${if (debt.isPaid) "LUNAS" else "BELUM LUNAS"}\n")
            if (debt.note.isNotBlank()) append("Catatan: ${debt.note}\n")
        }
        val scroll = ScrollView(this)
        val detailContent = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        detailContent.addView(TextView(this).apply {
            text = message; setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary)); setPadding(dp(22), dp(8), dp(22), dp(12))
        })
        // Riwayat pembayaran dibuat per kartu agar DP dan setiap angsuran terbaca terpisah.
        detailContent.addView(TextView(this).apply {
            text = "RIWAYAT PEMBAYARAN"
            setTypeface(typeface, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(dp(22), dp(8), dp(22), dp(8))
        })
        if (debt.payments.isEmpty()) {
            detailContent.addView(TextView(this).apply {
                text = "Belum ada pembayaran."
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(dp(22), dp(4), dp(22), dp(12))
            })
        } else {
            val orderedPayments = debt.payments.sortedBy { it.time }
            val hasInitialDp = orderedPayments.firstOrNull()?.note?.contains("awal", ignoreCase = true) == true
            orderedPayments.forEachIndexed { index, payment ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(14), dp(10), dp(14), dp(10))
                    background = android.graphics.drawable.GradientDrawable().apply {
                        setColor(ContextCompat.getColor(this@MainActivity, R.color.archive_row))
                        cornerRadius = dp(12).toFloat()
                        setStroke(dp(1), ContextCompat.getColor(this@MainActivity, R.color.outline))
                    }
                }
                val isInitialDp = index == 0 && hasInitialDp
                val installmentNumber = if (hasInitialDp) index else index + 1
                val heading = if (isInitialDp) "DP AWAL TRANSAKSI" else "ANGSURAN KE-$installmentNumber"
                card.addView(TextView(this).apply {
                    text = heading
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                })
                card.addView(TextView(this).apply {
                    text = money(payment.amount)
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                    setPadding(0, dp(3), 0, dp(2))
                })
                card.addView(TextView(this).apply {
                    text = "${dateFmt.format(Date(payment.time))}  •  ${com.printerstruk.app.sales.PayMethod.label(payment.method)}"
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                })
                if (payment.note.isNotBlank()) card.addView(TextView(this).apply {
                    text = payment.note
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    setPadding(0, dp(4), 0, 0)
                })
                detailContent.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                    setMargins(dp(22), dp(3), dp(22), dp(7))
                })
            }
        }
        val waRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(22), dp(4), dp(22), dp(12))
            isClickable = true
            isFocusable = true
            setOnClickListener { openDebtWhatsApp(debt) }
        }
        waRow.addView(ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(30), dp(30))
            setImageResource(R.drawable.ic_brand_whatsapp)
            contentDescription = "WhatsApp"
        })
        waRow.addView(TextView(this).apply {
            text = "Kirim pengingat melalui WhatsApp"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(dp(10), 0, 0, 0)
            setTypeface(typeface, Typeface.BOLD)
        })
        if (!debt.isPaid) detailContent.addView(waRow)
        // Bukti hutang adalah foto yang disimpan pada catatan hutang itu sendiri.
        // Foto profil pelanggan tetap terpisah dan hanya dipakai sebagai avatar daftar.
        val debtPhotos = listOf(
            "Foto wajah" to debt.facePhoto,
            "Foto barang / struk" to debt.itemPhoto,
            "Foto KTP" to debt.idPhoto
        ).filter { it.second.isNotBlank() && File(it.second).exists() }
        if (debtPhotos.isNotEmpty()) {
            detailContent.addView(TextView(this).apply {
                text = "Bukti foto"; setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary)); setPadding(dp(22), dp(4), dp(22), dp(6))
            })
            debtPhotos.forEach { (label, path) ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(22), dp(4), dp(22), dp(4)) }
                val thumb = ImageView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setImageURI(Uri.fromFile(File(path)))
                    setOnClickListener { showEvidencePhoto(path, label) }
                }
                row.addView(thumb)
                row.addView(TextView(this).apply {
                    text = label; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary)); setPadding(dp(12), 0, 0, 0)
                })
                detailContent.addView(row)
            }
        }
        // Pilihan cetak bukti hutang, setiap angsuran, dan bukti pelunasan.
        detailContent.addView(TextView(this).apply {
            text = "Cetak bukti"; setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(dp(22), dp(12), dp(22), dp(6))
        })
        val printButtons = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), 0, dp(22), dp(12))
        }
        fun addDebtPrintButton(label: String, onClick: () -> Unit) {
            val button = com.google.android.material.button.MaterialButton(this).apply {
                text = label
                isAllCaps = false
                ButtonIcons.setIcon(this, R.drawable.btn3d_print, 22)
                setOnClickListener { onClick() }
            }
            printButtons.addView(button, LinearLayout.LayoutParams(-1, dp(44)).apply { bottomMargin = dp(6) })
        }
        addDebtPrintButton("Cetak bukti hutang") { printDebtReceipt(debt, DebtReceiptKind.DEBT) }
        if (debt.payments.isNotEmpty()) {
            addDebtPrintButton("Cetak angsuran") { showDebtInstallmentPicker(debt) }
        }
        if (debt.isPaid) {
            addDebtPrintButton("Cetak bukti lunas") { printDebtReceipt(debt, DebtReceiptKind.SETTLEMENT) }
        }
        detailContent.addView(printButtons)

        scroll.addView(detailContent)
        val builder = MaterialAlertDialogBuilder(this).setTitle("Detail hutang").setView(scroll).setNegativeButton("Tutup", null)
        if (!debt.isPaid) {
            builder.setNeutralButton("Catat angsuran", null).setPositiveButton("Lunasi", null)
        } else {
            builder.setPositiveButton("Hapus catatan", null)
        }
        builder.create().also { dialog ->
            dialog.setOnShowListener {
                ButtonIcons.decorateDialog(dialog)
                if (!debt.isPaid) {
                    dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { dialog.dismiss(); showDebtPaymentDialog(debt.id, false) }
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { dialog.dismiss(); showDebtPaymentDialog(debt.id, true) }
                } else {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        MaterialAlertDialogBuilder(this)
                            .setTitle("Hapus catatan hutang lunas?")
                            .setMessage("Catatan ${debt.customerName} sebesar ${money(debt.principal)} beserta riwayat pembayarannya akan dihapus. Tindakan ini tidak bisa dibatalkan dan memerlukan PIN pemilik.")
                            .setNegativeButton("Batal", null)
                            .setPositiveButton("Lanjut dengan PIN") { _, _ ->
                                requireOwnerPin("Masukkan PIN pemilik untuk menghapus catatan hutang yang sudah lunas.", "delete_records") {
                                    val deleted = runCatching { debtStore.deletePaid(debt.id) }.getOrDefault(false)
                                    if (deleted) { reportDebtTelegram("🗑️ CATATAN HUTANG DIHAPUS", debt, "Catatan hutang lunas dihapus setelah verifikasi PIN pemilik."); refreshDebts(); toast("Catatan hutang lunas berhasil dihapus") }
                                    else toast("Catatan tidak dapat dihapus. Pastikan statusnya sudah lunas.")
                                }
                            }.showWithTopClose()
                        dialog.dismiss()
                    }
                }
            }
            dialog.showWithTopClose()
        }
    }


    private enum class DebtReceiptKind { DEBT, INSTALLMENT, SETTLEMENT }

    /** Memilih pembayaran tertentu dengan kartu ringkas agar teks tidak memanjang. */
    private fun showDebtInstallmentPicker(debt: Debt) {
        if (debt.payments.isEmpty()) { toast("Belum ada angsuran untuk dicetak"); return }
        val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        val ascending = debt.payments.sortedBy { it.time }
        val hasInitialDp = ascending.firstOrNull()?.note?.contains("awal", ignoreCase = true) == true
        val indexed = ascending.mapIndexed { index, payment ->
            val isDp = index == 0 && hasInitialDp
            val number = if (hasInitialDp) index else index + 1
            Triple(payment, if (isDp) "DP AWAL TRANSAKSI" else "ANGSURAN KE-$number", index)
        }.sortedByDescending { it.first.time }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(8))
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = false
            addView(content)
        }
        var picker: AlertDialog? = null
        indexed.forEach { (payment, heading, _) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                isClickable = true
                isFocusable = true
                setPadding(dp(14), dp(11), dp(14), dp(11))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(ContextCompat.getColor(this@MainActivity, R.color.archive_row))
                    cornerRadius = dp(12).toFloat()
                    setStroke(dp(1), ContextCompat.getColor(this@MainActivity, R.color.outline))
                }
                setOnClickListener {
                    picker?.dismiss()
                    printDebtReceipt(debt, DebtReceiptKind.INSTALLMENT, payment)
                }
            }
            card.addView(TextView(this).apply {
                text = heading
                setTypeface(typeface, Typeface.BOLD)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            })
            card.addView(TextView(this).apply {
                text = money(payment.amount)
                setTypeface(typeface, Typeface.BOLD)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                setPadding(0, dp(3), 0, dp(3))
            })
            card.addView(TextView(this).apply {
                text = "${dateFmt.format(Date(payment.time))}\nMetode: ${com.printerstruk.app.sales.PayMethod.label(payment.method)}"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            })
            if (payment.note.isNotBlank()) card.addView(TextView(this).apply {
                text = "Catatan: ${payment.note}"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
                setPadding(0, dp(4), 0, 0)
            })
            content.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(8)
            })
        }
        picker = MaterialAlertDialogBuilder(this)
            .setTitle("Pilih pembayaran untuk dicetak")
            .setView(scroll)
            .setNegativeButton("Tutup", null)
            .create()
        picker?.showWithTopClose()
    }

    /** Membuat struk hutang/pembayaran melalui printer thermal yang sedang dipilih. */
    private fun printDebtReceipt(debt: Debt, kind: DebtReceiptKind, payment: com.printerstruk.app.debt.DebtPayment? = null) {
        val paperForJob = paper
        val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        val created = dateFmt.format(Date(debt.createdAt))
        val phone = debt.customerPhone.ifBlank { customers.firstOrNull { it.id == debt.customerId }?.phone.orEmpty() }
        val title = when (kind) {
            DebtReceiptKind.DEBT -> "BUKTI HUTANG"
            DebtReceiptKind.INSTALLMENT -> "BUKTI PEMBAYARAN ANGSURAN"
            DebtReceiptKind.SETTLEMENT -> "BUKTI PELUNASAN HUTANG"
        }

        // Setiap baris dibuat sebagai PrintLine tersendiri agar judul dapat memiliki
        // perataan berbeda dan semua label, titik dua, serta nilai memakai kolom tetap.
        val cols = paperForJob.columns
        val labelWidth = 13
        val valueWidth = (cols - labelWidth - 2).coerceAtLeast(8)
        val lines = mutableListOf<PrintLine>()
        fun addField(label: String, value: String) {
            val prefix = label.padEnd(labelWidth) + ": "
            val wrapped = ReceiptFormatter.wrap(value, valueWidth)
            if (wrapped.isEmpty()) {
                lines += PrintLine(prefix.trimEnd())
            } else {
                lines += PrintLine(prefix + wrapped.first())
                wrapped.drop(1).forEach { lines += PrintLine(" ".repeat(labelWidth + 2) + it) }
            }
        }
        fun addSeparator(char: String = "-") { lines += PrintLine(char.repeat(cols)) }

        // Semua jenis bukti hutang memakai judul rata tengah.
        // Baris isi tetap rata kiri dengan kolom label/nilai yang konsisten.
        lines += PrintLine(title, Align.CENTER, bold = true)
        addSeparator("=")
        addField("No. Hutang", debt.id.toString())
        addField("Pelanggan", debt.customerName)
        if (phone.isNotBlank()) addField("No. HP", phone)
        addField("Keperluan", debt.title)
        addField("Dibuat", created)
        if (debt.dueDate.isNotBlank()) addField("Jatuh tempo", debt.dueDate)
        addSeparator()

        when (kind) {
            DebtReceiptKind.DEBT -> {
                addField("TOTAL HUTANG", money(debt.principal))
                addField("Terbayar", money(debt.paid))
                addField("Sisa", money(debt.remaining))
                addField("Status", if (debt.isPaid) "LUNAS" else "BELUM LUNAS")
            }
            DebtReceiptKind.INSTALLMENT -> {
                val p = payment ?: run { toast("Data angsuran tidak ditemukan"); return }
                addField("Waktu bayar", dateFmt.format(Date(p.time)))
                addField("Pembayaran", money(p.amount))
                addField("Metode", com.printerstruk.app.sales.PayMethod.label(p.method))
                if (p.note.isNotBlank()) addField("Catatan bayar", p.note)
                addField("Total hutang", money(debt.principal))
                addField("Total dibayar", money(debt.paid))
                addField("Sisa hutang", money(debt.remaining))
                addField("Status", if (debt.isPaid) "LUNAS" else "BELUM LUNAS")
            }
            DebtReceiptKind.SETTLEMENT -> {
                val lastPayment = debt.payments.maxByOrNull { it.time }
                if (lastPayment != null) {
                    addField("Dilunasi", dateFmt.format(Date(lastPayment.time)))
                    addField("Metode", com.printerstruk.app.sales.PayMethod.label(lastPayment.method))
                }
                addField("Total hutang", money(debt.principal))
                addField("Total dibayar", money(debt.paid))
                addField("Sisa hutang", money(debt.remaining))
                addField("Status", "LUNAS")
            }
        }
        if (debt.note.isNotBlank()) addField("Catatan", debt.note)
        addSeparator("=")
        lines += PrintLine("Terima kasih")
        lines += PrintLine("Simpan struk ini sebagai bukti.")

        printJob(title.lowercase().replaceFirstChar { it.uppercase() }) {
            PrintJobs.receipt(lines, null, null, paperForJob)
        }
    }

    private fun openDebtWhatsApp(debt: Debt) {
        val rawPhone = debt.customerPhone.ifBlank { customers.firstOrNull { it.id == debt.customerId }?.phone.orEmpty() }
        var phone = rawPhone.filter { it.isDigit() }
        if (phone.startsWith("0")) phone = "62" + phone.drop(1)
        else if (phone.startsWith("8")) phone = "62$phone"
        if (phone.isBlank()) {
            toast("Nomor HP pelanggan belum diisi. Lengkapi nomor di menu Pelanggan.")
            return
        }
        val dueText = if (debt.dueDate.isNotBlank()) " pada ${debt.dueDate}" else ""
        val message = buildString {
            append("Halo ${debt.customerName}, kami ingin mengingatkan bahwa tagihan hutang")
            append(" untuk ${debt.title} sebesar ${money(debt.remaining)}")
            append("$dueText")
            append(" masih tercatat belum lunas. Mohon konfirmasi atau lakukan pembayaran. Terima kasih.")
        }
        val url = "https://wa.me/$phone?text=${Uri.encode(message)}"
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            toast("Tidak dapat membuka WhatsApp atau browser.")
        }
    }

    private fun showDebtPaymentDialog(debtId: Long, settle: Boolean) {
        val debt = debtStore.all().firstOrNull { it.id == debtId } ?: return
        if (debt.isPaid) { toast("Hutang ini sudah lunas"); return }
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(8), dp(22), 0) }
        val amount = EditText(this).apply {
            hint = "Nominal pembayaran (Rp)"; inputType = InputType.TYPE_CLASS_NUMBER
        }
        formatRupiahInput(amount)
        amount.setText(if (settle) money(debt.remaining) else "")
        amount.isEnabled = !settle
        val note = EditText(this).apply { hint = "Catatan pembayaran (opsional)" }
        val methodGroup = android.widget.RadioGroup(this).apply {
            orientation = android.widget.RadioGroup.HORIZONTAL
            setPadding(0, dp(6), 0, dp(6))
        }
        val methodButtons = linkedMapOf<String, android.widget.RadioButton>()
        listOf(
            com.printerstruk.app.sales.PayMethod.CASH to "Cash",
            com.printerstruk.app.sales.PayMethod.TRANSFER to "Transfer",
            com.printerstruk.app.sales.PayMethod.QRIS to "QRIS"
        ).forEach { (method, label) ->
            val radio = android.widget.RadioButton(this).apply {
                id = android.view.View.generateViewId()
                text = label
                isChecked = method == com.printerstruk.app.sales.PayMethod.CASH
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            }
            methodButtons[method] = radio
            methodGroup.addView(radio, android.widget.RadioGroup.LayoutParams(0, -2, 1f))
        }
        wrap.addView(TextView(this).apply {
            text = "Metode pembayaran"
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            setPadding(0, dp(10), 0, dp(2))
        })
        wrap.addView(methodGroup)
        wrap.addView(TextView(this).apply {
            text = "Sisa hutang: ${money(debt.remaining)}"; setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
        })
        wrap.addView(amount); wrap.addView(note)
        MaterialAlertDialogBuilder(this).setTitle(if (settle) "Pelunasan hutang" else "Catat angsuran")
            .setView(wrap).setNegativeButton("Batal", null).setPositiveButton("Simpan pembayaran", null)
            .create().also { dialog ->
                dialog.setOnShowListener {
                    ButtonIcons.decorateDialog(dialog)
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val value = parseNumber(amount.text?.toString())
                        if (value == null || value <= 0L) { toast("Masukkan nominal pembayaran"); return@setOnClickListener }
                        if (value > debt.remaining) { toast("Pembayaran melebihi sisa hutang ${money(debt.remaining)}"); return@setOnClickListener }
                        val selectedMethod = methodButtons.entries.firstOrNull { it.value.isChecked }?.key ?: com.printerstruk.app.sales.PayMethod.CASH
                        runCatching { debtStore.addPayment(debt.id, value, note.text.toString().trim(), selectedMethod) }
                            .onSuccess { saved ->
                                if (saved == null) toast("Pembayaran gagal disimpan") else {
                                    reportDebtTelegram(if (saved.isPaid) "✅ HUTANG LUNAS" else "💰 PEMBAYARAN ANGSURAN", saved,
                                        "Pembayaran diterima: ${money(value)}\nMetode: ${com.printerstruk.app.sales.PayMethod.label(selectedMethod)}\nCatatan pembayaran: ${note.text.toString().trim().ifBlank { "-" }}")
                                    refreshDebts(); dialog.dismiss()
                                    // Angsuran yang dibayar masuk ke Riwayat penjualan & ringkasan hari ini.
                                    if (binding.sectionHistory.root.isVisible) refreshHistory()
                                    refreshHome()
                                    toast(if (saved.isPaid) "Hutang berhasil dilunasi" else "Angsuran berhasil dicatat")
                                }
                            }.onFailure { toast("Gagal menyimpan pembayaran: ${it.message}") }
                    }
                }
                dialog.showWithTopClose()
            }
    }

    // ---------- Pelanggan ----------

    private fun setupCustomers() {
        val c = binding.sectionCustomers
        c.btnAddCustomer.setOnClickListener { showCustomerDialog(null) }
        c.inputCustomerSearch.doAfterTextChanged { renderCustomers() }
        c.groupCustomerFilter.check(when (customerFilter) { 1 -> R.id.btnFilterActive; 2 -> R.id.btnFilterInactive; else -> R.id.btnFilterAll })
        c.groupCustomerFilter.addOnButtonCheckedListener { _, id, checked ->
            if (!checked) return@addOnButtonCheckedListener
            customerFilter = when (id) { R.id.btnFilterActive -> 1; R.id.btnFilterInactive -> 2; else -> 0 }
            renderCustomers()
        }
        c.btnInactiveSetting.setOnClickListener {
            requireOwnerPin("Masukkan PIN pemilik untuk mengatur batas pelanggan non aktif.", "customer_data") { showInactiveLimitDialog() }
        }
        renderCustomers()
    }

    /** Filter daftar pelanggan: 0 = semua, 1 = aktif, 2 = non aktif (jarang belanja). */
    private var customerFilter = 0

    private val dayMs = 86_400_000L

    /** Status pelanggan dari belanja terakhirnya: 0 = belum pernah belanja, 1 = aktif, 2 = non aktif. Dihitung ulang tiap tampil, jadi belanja baru otomatis mengaktifkan lagi. */
    private fun customerStatusOf(stat: CustomerStats?, now: Long = System.currentTimeMillis()): Int = when {
        stat == null -> 0
        now - stat.lastTime >= prefs.customerInactiveDays * dayMs -> 2
        else -> 1
    }

    private fun durationText(days: Int): String = when {
        days % 30 == 0 -> "${days / 30} bulan"
        days % 7 == 0 -> "${days / 7} minggu"
        else -> "$days hari"
    }

    private fun agoText(time: Long, now: Long = System.currentTimeMillis()): String {
        val days = ((now - time) / dayMs).toInt()
        return when {
            days <= 0 -> "hari ini"
            days == 1 -> "kemarin"
            days < 30 -> "$days hari lalu"
            else -> "${days / 30} bulan lalu"
        }
    }

    /** Pemilik toko mengatur lama tidak belanja sebelum pelanggan masuk daftar non aktif (jarang belanja). */
    private fun showInactiveLimitDialog() {
        val days = prefs.customerInactiveDays
        val units = arrayOf("Hari", "Minggu", "Bulan")
        val unitDays = intArrayOf(1, 7, 30)
        val startUnit = when { days % 30 == 0 -> 2; days % 7 == 0 -> 1; else -> 0 }
        val startValue = days / unitDays[startUnit]

        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(android.text.InputFilter.LengthFilter(4))
            setText(startValue.toString()); setSelection(text.length)
            gravity = Gravity.CENTER
        }
        val spinner = android.widget.Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, units)
            setSelection(startUnit)
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            addView(input, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(spinner, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) })
        }
        val note = TextView(this).apply {
            text = "Pelanggan yang tidak belanja selama batas ini atau lebih ditandai NON AKTIF (jarang belanja). " +
                "Begitu belanja lagi, otomatis kembali AKTIF."
            textSize = 13f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, 0, 0, dp(12))
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), 0)
            addView(note); addView(row)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Batas pelanggan non aktif")
            .setView(box)
            .setPositiveButton("Simpan") { _, _ ->
                val value = input.text?.toString()?.toIntOrNull() ?: 0
                val total = value.toLong() * unitDays[spinner.selectedItemPosition]
                if (value <= 0 || total > 3650L) {
                    toast("Isi angka lebih dari 0 (maksimal 10 tahun)")
                    return@setPositiveButton
                }
                prefs.customerInactiveDays = total.toInt()
                logActivity("Atur batas pelanggan non aktif", durationText(total.toInt()))
                toast("Batas disimpan: ${durationText(total.toInt())}")
                renderCustomers()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** Menghitung ulang jumlah & total belanja tiap pelanggan dari Riwayat, lalu menampilkan daftar. */
    private fun refreshCustomers() {
        renderCustomers()
        customersJob?.cancel()
        customersJob = lifecycleScope.launch {
            val stats = withContext(Dispatchers.IO) {
                runCatching { CustomerStatsCalc.of(saleStore.all()) }.getOrNull()
            } ?: return@launch
            customerStats = stats
            renderCustomers()
        }
    }

    private fun customerInitial(name: String): String =
        name.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "?"

    private fun renderCustomers() {
        val c = binding.sectionCustomers
        val query = c.inputCustomerSearch.text?.toString().orEmpty()
        val now = System.currentTimeMillis()
        val searched = CustomerSearch.filter(customers, query)
        // Jumlah di tombol filter dihitung dari semua pelanggan; urutan: non aktif = paling lama tidak belanja dulu.
        val statusCounts = customers.groupingBy { customerStatusOf(customerStats[it.id], now) }.eachCount()
        c.btnFilterAll.text = "Semua (${customers.size})"
        c.btnFilterActive.text = "Aktif (${statusCounts[1] ?: 0})"
        c.btnFilterInactive.text = "Non aktif (${statusCounts[2] ?: 0})"
        c.txtInactiveRule.text = "Non aktif = tidak belanja ${durationText(prefs.customerInactiveDays)} atau lebih. Belanja lagi = otomatis aktif."
        val found = when (customerFilter) {
            1 -> searched.filter { customerStatusOf(customerStats[it.id], now) == 1 }
                .sortedByDescending { customerStats[it.id]?.lastTime ?: 0L }
            2 -> searched.filter { customerStatusOf(customerStats[it.id], now) == 2 }
                .sortedBy { customerStats[it.id]?.lastTime ?: 0L }
            else -> searched
        }
        c.customersContainer.removeAllViews()
        found.take(MAX_CUSTOMER_ROWS).forEachIndexed { index, cu ->
            if (index > 0) {
                val divider = View(this)
                divider.setBackgroundColor(ContextCompat.getColor(this, R.color.divider))
                val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1))
                lp.marginStart = dp(66)
                lp.marginEnd = dp(16)
                c.customersContainer.addView(divider, lp)
            }
            val row = ItemCustomerRowBinding.inflate(layoutInflater, c.customersContainer, false)
            row.txtCustomerInitial.text = customerInitial(cu.name)
            val faceFile = cu.facePhoto.takeIf { it.isNotBlank() }?.let(::File)
            if (faceFile != null && faceFile.exists()) {
                row.imgCustomerFacePhoto.setImageURI(Uri.fromFile(faceFile))
                row.imgCustomerFacePhoto.isVisible = true
                row.txtCustomerInitial.isVisible = false
            } else {
                row.imgCustomerFacePhoto.setImageDrawable(null)
                row.imgCustomerFacePhoto.isVisible = false
                row.txtCustomerInitial.isVisible = true
            }
            row.txtCustomerName.text = cu.name
            val stat = customerStats[cu.id]
            // Tanda status: Aktif (hijau) / Non aktif (merah) / Baru (belum pernah belanja).
            val status = customerStatusOf(stat, now)
            row.txtCustomerStatus.isVisible = true
            when (status) {
                1 -> { row.txtCustomerStatus.text = "Aktif"; row.txtCustomerStatus.setBackgroundResource(R.drawable.bg_pill_ok)
                    row.txtCustomerStatus.setTextColor(ContextCompat.getColor(this, R.color.status_ok)) }
                2 -> { row.txtCustomerStatus.text = "Non aktif"; row.txtCustomerStatus.setBackgroundResource(R.drawable.bg_pill_error)
                    row.txtCustomerStatus.setTextColor(ContextCompat.getColor(this, R.color.status_error)) }
                else -> { row.txtCustomerStatus.text = "Baru"; row.txtCustomerStatus.setBackgroundResource(R.drawable.bg_pill_off)
                    row.txtCustomerStatus.setTextColor(ContextCompat.getColor(this, R.color.status_off)) }
            }
            // Baris 1: nomor HP + poin. Baris 2: ringkasan belanja. Baris 3: terakhir belanja. Baris 4 (merah): sisa hutang.
            val contact = mutableListOf<String>()
            if (cu.phone.isNotBlank()) contact += cu.phone
            if (loyalty.pointsEnabled) contact += "${pointBalanceOf(cu.id)} poin"
            row.txtCustomerInfo.text = contact.joinToString(" • ")
            row.txtCustomerInfo.isVisible = contact.isNotEmpty()
            row.txtCustomerStats.text = if (stat == null) "Belum pernah belanja"
            else "${stat.transactions}x belanja • ${money(stat.total)}"
            row.txtCustomerLast.isVisible = stat != null
            if (stat != null) row.txtCustomerLast.text = "Terakhir belanja ${agoText(stat.lastTime, now)}"
            val debtBalance = debts.filter { it.customerId == cu.id }.sumOf { it.remaining }
            row.txtCustomerDebt.isVisible = debtBalance > 0L
            if (debtBalance > 0L) row.txtCustomerDebt.text = "Sisa hutang ${money(debtBalance)}"
            row.root.setOnClickListener { startShoppingFor(cu) }
            row.btnDetailCustomer.setOnClickListener { openCustomerDetail(cu) }
            row.btnEditCustomer.setOnClickListener { showCustomerDialog(cu) }
            c.customersContainer.addView(row.root)
        }

        val filtering = query.isNotBlank() || customerFilter != 0
        var countText = if (!filtering) "${customers.size} pelanggan" else "${found.size} dari ${customers.size} pelanggan"
        if (found.size > MAX_CUSTOMER_ROWS) countText += " (tampil $MAX_CUSTOMER_ROWS, pakai pencarian)"
        c.txtCustomerCount.text = countText
        c.txtEmptyCustomers.isVisible = found.isEmpty()
        c.txtEmptyCustomers.text = when {
            customers.isEmpty() -> "Belum ada pelanggan.\nTekan \"Tambah pelanggan\" untuk mulai."
            customerFilter == 1 && query.isBlank() -> "Belum ada pelanggan yang aktif."
            customerFilter == 2 && query.isBlank() -> "Tidak ada pelanggan non aktif."
            else -> "Pelanggan tidak ditemukan."
        }
    }

    // ---------- Detail belanja pelanggan ----------

    /** Memuat semua transaksi pelanggan dari penyimpanan penjualan (di thread latar), lalu menampilkan detailnya. */
    private fun openCustomerDetail(cu: Customer) {
        lifecycleScope.launch {
            val sales = withContext(Dispatchers.IO) {
                runCatching { saleStore.all().filter { it.customerId == cu.id }.sortedByDescending { it.time } }
                    .getOrDefault(emptyList())
            }
            showCustomerDetail(cu, sales)
        }
    }

    /**
     * Detail pelanggan: data diri, ringkasan, produk yang pernah dibeli (digabung), dan daftar
     * transaksi lengkap dengan isi belanjanya. Ketuk transaksi / tombol Cetak struk untuk mencetak ulang.
     */
    private fun showCustomerDetail(cu: Customer, sales: List<Sale>) {
        val dark = ContextCompat.getColor(this, R.color.text_primary)
        val soft = ContextCompat.getColor(this, R.color.text_secondary)
        val line = ContextCompat.getColor(this, R.color.divider)
        val bad = ContextCompat.getColor(this, R.color.status_error)
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        val timeFmt = SimpleDateFormat("EEE, d MMM yyyy HH:mm", localeId)

        fun text(value: String, size: Float = 14f, bold: Boolean = false, color: Int = dark, top: Int = 0) = TextView(this).apply {
            this.text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(top), 0, 0)
        }
        fun heading(value: String) = text(value, 16f, true, dark, 16).apply { setPadding(0, dp(16), 0, dp(4)) }
        fun twoCols(left: String, right: String, rightColor: Int = dark, bold: Boolean = false) = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(3), 0, dp(3))
            addView(TextView(this@MainActivity).apply { text = left; textSize = 14f; setTextColor(soft) },
                LinearLayout.LayoutParams(0, wrap, 1f))
            addView(TextView(this@MainActivity).apply {
                text = right; textSize = 14f; setTextColor(rightColor); gravity = Gravity.END
                if (bold) setTypeface(typeface, Typeface.BOLD)
            })
        }
        fun divider() = View(this).apply {
            setBackgroundColor(line)
            layoutParams = LinearLayout.LayoutParams(match, dp(1)).apply { topMargin = dp(8); bottomMargin = dp(8) }
        }

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }

        // ----- Data diri -----
        val head = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val faceFile = cu.facePhoto.takeIf { it.isNotBlank() }?.let(::File)
        if (faceFile != null && faceFile.exists()) {
            head.addView(ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageURI(Uri.fromFile(faceFile))
            }, LinearLayout.LayoutParams(dp(64), dp(64)).apply { marginEnd = dp(14) })
        } else {
            head.addView(TextView(this).apply {
                text = customerInitial(cu.name); gravity = Gravity.CENTER
                textSize = 24f; setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.on_brand))
                setBackgroundResource(R.drawable.bg_circle_brand)
            }, LinearLayout.LayoutParams(dp(64), dp(64)).apply { marginEnd = dp(14) })
        }
        val who = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        who.addView(text(cu.name, 19f, true))
        if (cu.phone.isNotBlank()) who.addView(text(cu.phone, 14f, color = soft, top = 2))
        if (cu.address.isNotBlank()) who.addView(text(cu.address, 13f, color = soft, top = 2))
        head.addView(who, LinearLayout.LayoutParams(0, wrap, 1f))
        column.addView(head)
        if (cu.note.isNotBlank()) column.addView(text("Catatan: ${cu.note}", 13f, color = soft, top = 8))

        // ----- Ringkasan -----
        val debtLeft = debts.filter { it.customerId == cu.id }.sumOf { it.remaining }
        column.addView(heading("Ringkasan"))
        column.addView(twoCols("Jumlah belanja", "${sales.size}x"))
        column.addView(twoCols("Total belanja", money(sales.sumOf { it.total }), bold = true))
        val detailStatus = customerStatusOf(customerStats[cu.id] ?: sales.firstOrNull()?.let {
            CustomerStats(sales.size, sales.sumOf { s -> s.total }, it.time)
        })
        column.addView(twoCols("Status", when (detailStatus) { 1 -> "Aktif"; 2 -> "Non aktif (jarang belanja)"; else -> "Belum pernah belanja" },
            when (detailStatus) { 1 -> ContextCompat.getColor(this, R.color.status_ok); 2 -> bad; else -> soft }, bold = true))
        sales.firstOrNull()?.let {
            column.addView(twoCols("Belanja terakhir", "${timeFmt.format(Date(it.time))} (${agoText(it.time)})"))
        }
        if (sales.isNotEmpty()) column.addView(twoCols("Rata-rata per belanja", money(sales.sumOf { it.total } / sales.size)))
        if (debtLeft > 0L) column.addView(twoCols("Sisa hutang", money(debtLeft), bad, bold = true))
        if (loyalty.pointsEnabled) column.addView(twoCols("Poin", "${pointBalanceOf(cu.id)}"))

        if (sales.isEmpty()) {
            column.addView(text("Pelanggan ini belum pernah belanja. Setelah belanja atas namanya, produk yang dibeli otomatis tercatat di sini.", 14f, color = soft, top = 16))
        } else {
            // ----- Produk yang pernah dibeli (digabung per nama) -----
            val products = sales.flatMap { it.items }.groupBy { it.name.trim().lowercase(Locale.ROOT) }.values
                .map { list -> Triple(list.first().name.trim(), list.sumOf { it.qty }, list.sumOf { it.subtotal }) }
                .sortedWith(compareByDescending<Triple<String, Int, Long>> { it.second }.thenBy { it.first.lowercase(Locale.ROOT) })
            column.addView(heading("Produk yang pernah dibeli (${products.size})"))
            products.take(15).forEach { (name, qty, total) ->
                column.addView(twoCols("$name × $qty", money(total)))
            }
            if (products.size > 15) column.addView(text("+ ${products.size - 15} produk lainnya (lihat di riwayat transaksi)", 12f, color = soft, top = 4))

            // ----- Riwayat transaksi (bisa dicari per tanggal) -----
            val historyTitle = heading("")
            column.addView(historyTitle)
            val dateFmt = SimpleDateFormat("EEE, d MMM yyyy", localeId)
            var dayFilter: Long? = null      // awal hari (ms) yang dipilih; null = semua tanggal
            var shown = 10
            val historyBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

            fun sameDay(time: Long, dayStart: Long): Boolean {
                val end = Calendar.getInstance().apply { timeInMillis = dayStart; add(Calendar.DAY_OF_MONTH, 1) }.timeInMillis
                return time in dayStart until end
            }

            val pickButton = pendingButton("Pilih tanggal", false) { }
            val allButton = pendingButton("Semua tanggal", false) { }
            ButtonIcons.setIcon(pickButton, R.drawable.btn3d_calendar, 20, 6)
            val filterRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(pickButton, LinearLayout.LayoutParams(0, wrap, 1f))
                addView(allButton, LinearLayout.LayoutParams(0, wrap, 1f).apply { marginStart = dp(8) })
            }
            column.addView(filterRow, LinearLayout.LayoutParams(match, wrap).apply { bottomMargin = dp(2) })
            column.addView(historyBox)

            fun renderHistory() {
                historyBox.removeAllViews()
                val day = dayFilter
                val list = if (day == null) sales else sales.filter { sameDay(it.time, day) }
                allButton.isVisible = day != null
                historyTitle.text = if (day == null) "Riwayat belanja (${sales.size})"
                    else "Belanja ${dateFmt.format(Date(day))} (${list.size})"
                if (day != null) {
                    historyBox.addView(text(
                        if (list.isEmpty()) "Tidak ada belanja pada tanggal ini."
                        else "Total belanja hari itu: ${money(list.sumOf { it.total })}",
                        13f, list.isNotEmpty(), if (list.isEmpty()) soft else dark, 4
                    ))
                }
                list.take(shown).forEach { sale ->
                    historyBox.addView(divider())
                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        isClickable = true; isFocusable = true
                        setOnClickListener { showSaleDetail(sale) }
                    }
                    card.addView(twoCols(timeFmt.format(Date(sale.time)), money(sale.total), bold = true))
                    var meta = "No. ${sale.receiptNo}"
                    if (!PayMethod.isCash(sale.method)) meta += " • ${PayMethod.label(sale.method)}"
                    card.addView(text(meta, 12f, color = soft))
                    sale.items.forEach { it2 ->
                        card.addView(text("• ${it2.name} × ${it2.qty} = ${money(it2.subtotal)}", 13f, top = 3))
                    }
                    if (sale.discount > 0L) card.addView(text("Diskon -${money(sale.discount)}" +
                        (if (sale.discountLabel.isNotBlank()) " (${sale.discountLabel})" else ""), 12f, color = soft, top = 3))
                    if (sale.pointsUsed > 0) card.addView(text("Poin dipakai ${sale.pointsUsed} (-${money(sale.pointsValue)})", 12f, color = soft, top = 2))
                    val debtOfSale = debts.filter { it.title == CreditSales.debtTitle(sale.receiptNo) }.sumOf { it.remaining }
                    if (debtOfSale > 0L) card.addView(text("Sisa hutang transaksi ini ${money(debtOfSale)}", 12f, true, bad, 3))
                    historyBox.addView(card)
                    historyBox.addView(pendingButton("Cetak struk", false) { sendReceipt(receiptDataOf(sale)) },
                        LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(6) })
                }
                if (list.size > shown) {
                    historyBox.addView(divider())
                    historyBox.addView(text("Menampilkan $shown dari ${list.size} transaksi.", 12f, color = soft))
                    historyBox.addView(pendingButton("Tampilkan lebih banyak", false) { shown += 10; renderHistory() },
                        LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(6) })
                }
            }

            pickButton.setOnClickListener {
                val start = Calendar.getInstance().apply { timeInMillis = dayFilter ?: sales.first().time }
                DatePickerDialog(this, { _, y, mo, d ->
                    // Pilih tanggal -> daftar langsung menampilkan belanja pada tanggal itu.
                    dayFilter = Calendar.getInstance().apply {
                        set(y, mo, d, 0, 0, 0); set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    shown = 10
                    renderHistory()
                }, start.get(Calendar.YEAR), start.get(Calendar.MONTH), start.get(Calendar.DAY_OF_MONTH)).apply {
                    datePicker.maxDate = System.currentTimeMillis()
                }.show()
            }
            allButton.setOnClickListener { dayFilter = null; shown = 10; renderHistory() }
            renderHistory()
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Detail pelanggan")
            .setView(ScrollView(this).apply { addView(column) })
            .setPositiveButton("Mulai belanja") { _, _ -> startShoppingFor(cu) }
            .setNegativeButton("Tutup", null)
            .show()
    }

    /** Ketuk nama pelanggan → langsung ke menu Transaksi atas nama pelanggan itu. */
    private fun startShoppingFor(customer: Customer) {
        fun go() {
            setCurrentCustomer(customer)
            openPage(Page.RECEIPT)
        }
        when {
            items.isEmpty() -> go()
            currentCustomer?.id == customer.id -> go()
            isCartSaved() -> {
                startNewTransaction()
                go()
            }
            else -> MaterialAlertDialogBuilder(this)
                .setTitle("Ada belanjaan yang belum disimpan")
                .setMessage(
                    "Daftar belanja saat ini (${CartOps.totalQty(items)} barang) belum dicetak atau disimpan. " +
                        "Pakai daftar ini untuk ${customer.name}, atau mulai transaksi baru?"
                )
                .setPositiveButton("Pakai daftar ini") { _, _ -> go() }
                .setNegativeButton("Mulai baru") { _, _ ->
                    startNewTransaction()
                    go()
                }
                .setNeutralButton("Batal", null)
                .show()
        }
    }

    private fun setCurrentCustomer(customer: Customer?) {
        currentCustomer = customer
        pointsWanted = 0
        updateCustomerUi()
        updateTotals()
        updateSaleStatus()
    }

    private fun updateCustomerUi() {
        val r = binding.sectionReceipt
        val cu = currentCustomer
        r.txtReceiptCustomer.text = cu?.name ?: "Pelanggan umum (tanpa nama)"
        r.btnClearCustomer.isVisible = cu != null
        r.btnPickCustomer.text = if (cu == null) "Pilih" else "Ganti"
    }

    /** Memilih pelanggan dari halaman Transaksi. */
    private fun showCustomerPicker() {
        if (customers.isEmpty()) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Belum ada pelanggan")
                .setMessage("Tambahkan pelanggan dulu, lalu pilih namanya di sini setiap kali ia berbelanja.")
                .setPositiveButton("Tambah pelanggan") { _, _ ->
                    showCustomerDialog(null) { saved -> setCurrentCustomer(saved) }
                }
                .setNegativeButton("Nanti", null)
                .show()
            return
        }

        val pkb = DialogCustomerPickerBinding.inflate(layoutInflater)
        val adapter = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, mutableListOf())
        pkb.listCustomerPicker.adapter = adapter
        var shown: List<Customer> = emptyList()

        fun refresh() {
            shown = CustomerSearch.filter(customers, pkb.inputCustomerPickerSearch.text?.toString().orEmpty())
            adapter.clear()
            adapter.addAll(shown.map { cu -> if (cu.phone.isBlank()) cu.name else "${cu.name} — ${cu.phone}" })
            pkb.txtCustomerPickerEmpty.isVisible = shown.isEmpty()
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Pilih pelanggan")
            .setView(pkb.root)
            .setNeutralButton("Pelanggan baru") { _, _ ->
                showCustomerDialog(null) { saved -> setCurrentCustomer(saved) }
            }
            .setNegativeButton("Batal", null)
            .create()
        pkb.listCustomerPicker.setOnItemClickListener { _, _, position, _ ->
            val picked = shown.getOrNull(position) ?: return@setOnItemClickListener
            setCurrentCustomer(picked)
            dialog.dismiss()
        }
        pkb.inputCustomerPickerSearch.doAfterTextChanged { refresh() }
        refresh()
        dialog.showWithTopClose()
    }

    private var customerEditPinGranted = false

    /** Dialog tambah / ubah pelanggan. [onSaved] dipanggil setelah data tersimpan. */
    private fun showCustomerDialog(existing: Customer?, onSaved: ((Customer) -> Unit)? = null) {
        val cdb = DialogCustomerBinding.inflate(layoutInflater)
        var customerFacePhoto = existing?.facePhoto.orEmpty()
        val formContainer = (cdb.root as? android.widget.ScrollView)?.getChildAt(0) as? LinearLayout
        if (formContainer != null) addCustomerFacePhotoControl(formContainer, customerFacePhoto) { path -> customerFacePhoto = path }
        if (existing != null) {
            cdb.inputCustomerName.setText(existing.name)
            cdb.inputCustomerPhone.setText(existing.phone)
            cdb.inputCustomerAddress.setText(existing.address)
            cdb.inputCustomerNote.setText(existing.note)
        }

        val builder = MaterialAlertDialogBuilder(this)
            .setTitle(if (existing == null) "Tambah pelanggan" else "Ubah pelanggan")
            .setView(cdb.root)
            .setPositiveButton("Simpan", null)  // diatur di bawah agar dialog tidak tertutup bila isian salah
            .setNegativeButton("Batal", null)
        if (existing != null) builder.setNeutralButton("Hapus", null)
        val dialog = builder.create()

        dialog.setOnShowListener {

            ButtonIcons.decorateDialog(dialog)
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val name = cdb.inputCustomerName.text?.toString()?.trim().orEmpty()
                if (name.isEmpty()) {
                    cdb.inputCustomerName.error = "Isi nama pelanggan"
                    cdb.inputCustomerName.requestFocus()
                    return@setOnClickListener
                }
                if (existing != null && !customerEditPinGranted) {
                    requireOwnerPin("Masukkan PIN pemilik untuk mengubah data pelanggan.", "customer_data") {
                        customerEditPinGranted = true
                        dialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick()
                        customerEditPinGranted = false
                    }
                    return@setOnClickListener
                }
                val saved = try {
                    customerStore.save(
                        Customer(
                            id = existing?.id ?: 0L,
                            name = name,
                            phone = cdb.inputCustomerPhone.text?.toString()?.trim().orEmpty(),
                            address = cdb.inputCustomerAddress.text?.toString()?.trim().orEmpty(),
                            note = cdb.inputCustomerNote.text?.toString()?.trim().orEmpty(),
                            facePhoto = customerFacePhoto, itemPhoto = "", idPhoto = ""
                        )
                    )
                } catch (e: Exception) {
                    showError("Gagal menyimpan pelanggan: ${e.message}")
                    return@setOnClickListener
                }
                if (existing == null) {
                    reportCustomerTelegram("👤 PELANGGAN BARU", saved, "Data pelanggan baru berhasil ditambahkan.")
                } else if (saved != existing) {
                    reportCustomerTelegram("📝 DATA PELANGGAN DIUBAH", saved,
                        "Data sebelum:\nNama: ${existing.name}\nNo. HP: ${existing.phone.ifBlank { "-" }}\nAlamat: ${existing.address.ifBlank { "-" }}\nCatatan: ${existing.note.ifBlank { "-" }}\n\nData terbaru:\nNama: ${saved.name}\nNo. HP: ${saved.phone.ifBlank { "-" }}\nAlamat: ${saved.address.ifBlank { "-" }}\nCatatan: ${saved.note.ifBlank { "-" }}")
                }
                customers = customerStore.all()
                LocalBackup.autoBackup(this)
                if (currentCustomer?.id == saved.id) {
                    currentCustomer = saved
                    updateCustomerUi()
                }
                renderCustomers()
                dialog.dismiss()
                toast(if (existing == null) "Pelanggan disimpan" else "Pelanggan diperbarui")
                onSaved?.invoke(saved)
            }

            if (existing != null) {
                dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
                    MaterialAlertDialogBuilder(this)
                        .setMessage(
                            "Hapus pelanggan \"${existing.name}\" dari daftar?\n\n" +
                                "Riwayat belanjanya tetap tersimpan di Riwayat Penjualan."
                        )
                        .setPositiveButton("Lanjut dengan PIN") { _, _ ->
                            requireOwnerPin("Masukkan PIN pemilik untuk menghapus data pelanggan.", "customer_data") {
                                try {
                                    customerStore.delete(existing.id)
                                    reportCustomerTelegram("🗑️ DATA PELANGGAN DIHAPUS", existing, "Data pelanggan dihapus setelah verifikasi PIN pemilik.")
                                } catch (e: Exception) {
                                    showError("Gagal menghapus pelanggan: ${e.message}")
                                    return@requireOwnerPin
                                }
                                customers = customerStore.all()
                                if (currentCustomer?.id == existing.id) setCurrentCustomer(null)
                                renderCustomers()
                                dialog.dismiss()
                                toast("Pelanggan dihapus")
                            }
                        }
                        .setNegativeButton("Batal", null)
                        .showWithTopClose()
                }
            }
        }
        dialog.showWithTopClose(
            if (existing == null) "Tambah pelanggan" else "Ubah pelanggan",
            R.drawable.btn3d_user_add
        )
    }

    private fun updateLogoInfo() {
        val r = binding.sectionReceipt
        val current = logo
        r.txtLogoInfo.text = if (current == null) {
            "Belum ada logo. Buat di Lainnya > Dokumen & Cetak > Cetak Gambar."
        } else {
            "Logo tersimpan (${current.width} x ${current.height} titik)."
        }
        r.checkPrintLogo.isEnabled = current != null
        r.btnRemoveLogo.isVisible = current != null
    }

    private fun saveReceiptSettings() {
        val r = binding.sectionReceipt
        prefs.storeName = r.inputStoreName.text?.toString().orEmpty()
        prefs.storeInfo = r.inputStoreInfo.text?.toString().orEmpty()
        prefs.cashier = r.inputCashier.text?.toString().orEmpty()
        prefs.footer = r.inputFooter.text?.toString().orEmpty()
        prefs.receiptQr = r.inputReceiptQr.text?.toString().orEmpty()
        prefs.printLogo = r.checkPrintLogo.isChecked
        prefs.printQr = r.checkPrintQr.isChecked
    }

    private fun buildReceiptData(): ReceiptData {
        saveReceiptSettings()
        markProductDiscounts()
        val r = binding.sectionReceipt
        val now = Date()
        val pricing = currentPricing()
        val cu = currentCustomer
        val balanceAfter = if (cu != null && loyalty.pointsEnabled)
            pointBalanceOf(cu.id, currentSale?.id ?: 0L) + pricing.pointsEarned - pricing.pointsUsed else -1
        return ReceiptData(
            storeName = prefs.storeName,
            storeInfo = prefs.storeInfo,
            cashier = prefs.cashier,
            items = items.toList(),
            paid = if (PayMethod.isCash(payMethod)) (parseNumber(r.inputPaid.text?.toString()) ?: (pricing.total - pendingSalePrepaid).coerceAtLeast(0L)) + pendingSalePrepaid else null,
            footer = if (pendingSalePrepaid > 0L) {
                listOf(prefs.footer, "DP sebelumnya: Rp ${ReceiptFormatter.rupiah(pendingSalePrepaid)}",
                    "Sisa dibayar saat pengambilan: Rp ${ReceiptFormatter.rupiah((pricing.total - pendingSalePrepaid).coerceAtLeast(0L))}")
                    .filter { it.isNotBlank() }.joinToString("\n")
            } else prefs.footer,
            dateTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(now),
            receiptNo = currentSale?.receiptNo ?: SimpleDateFormat("yyMMddHHmmss", Locale.US).format(now),
            customer = cu?.name.orEmpty(),
            discount = pricing.discount,
            discountLabel = pricing.discountLabel,
            pointsUsed = pricing.pointsUsed,
            pointsValue = pricing.pointsValue,
            pointsEarned = pricing.pointsEarned,
            pointsBalance = balanceAfter.coerceAtLeast(-1),
            method = payMethod
        )
    }

    private fun validateReceipt(data: ReceiptData): Boolean {
        if (data.items.isEmpty()) {
            toast("Tambahkan minimal satu barang.")
            return false
        }
        val paid = data.paid
        if (paid != null && paid < data.total) {
            showError("Uang bayar kurang dari total setelah memperhitungkan DP.")
            return false
        }
        return true
    }

    private fun monoImageToBitmap(image: MonoImage): Bitmap {
        val bitmap = Bitmap.createBitmap(image.width, image.height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(image.width * image.height) { index ->
            if (image.pixels[index]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        }
        bitmap.setPixels(pixels, 0, image.width, 0, 0, image.width, image.height)
        return bitmap
    }

    private fun showReceiptPreview() {
        val data = buildReceiptData()
        if (!validateReceipt(data)) return
        val currentPaper = paper
        val r = binding.sectionReceipt
        val body = ReceiptFormatter.toPreview(ReceiptFormatter.format(data, currentPaper.columns), currentPaper.columns)
        val showLogo = r.checkPrintLogo.isChecked && logo != null
        val bottom = if (r.checkPrintQr.isChecked && prefs.receiptQr.isNotBlank()) "\n\n[ QR CODE ]" else ""

        val previewPad = dp(12)
        // Lebar pratinjau harus mengikuti lebar kertas, bukan lebar layar/dialog.
        // Lebar tetap ini mencegah TextView membungkus setiap beberapa karakter.
        val previewTextSize = if (currentPaper == Paper.MM58) 12f else 10f
        val receiptWidth = (currentPaper.columns * previewTextSize * 0.62f * resources.displayMetrics.scaledDensity).toInt()
        val previewWidth = receiptWidth + previewPad * 2
        val previewContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFFFFFFFF.toInt())
            setPadding(previewPad, previewPad, previewPad, previewPad)
            layoutParams = LinearLayout.LayoutParams(previewWidth, LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        if (showLogo) {
            val logoView = ImageView(this).apply {
                setImageBitmap(monoImageToBitmap(logo!!))
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = "Logo toko"
            }
            // Logo dibuat lebih kecil agar tidak memenuhi lebar struk pada pratinjau.
            val maxLogoWidth = (previewWidth * 0.42f).toInt().coerceAtLeast(dp(80))
            val maxLogoHeight = dp(112)
            previewContent.addView(logoView, LinearLayout.LayoutParams(maxLogoWidth, maxLogoHeight).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = (8 * resources.displayMetrics.density).toInt()
            })
        }
        val textView = TextView(this).apply {
            text = body + bottom
            typeface = Typeface.MONOSPACE
            setTextSize(TypedValue.COMPLEX_UNIT_SP, previewTextSize)
            setTextColor(0xFF000000.toInt())
            setBackgroundColor(0xFFFFFFFF.toInt())
            setPadding(0, 0, 0, 0)
            includeFontPadding = true
        }
        previewContent.addView(textView, LinearLayout.LayoutParams(receiptWidth, LinearLayout.LayoutParams.WRAP_CONTENT))
        val horizontal = HorizontalScrollView(this).apply {
            isFillViewport = true
            isHorizontalScrollBarEnabled = true
            addView(previewContent, FrameLayout.LayoutParams(previewWidth, FrameLayout.LayoutParams.WRAP_CONTENT))
        }
        // Tinggi area struk dibatasi agar tombol "Cetak struk" dan "Kembali" selalu terlihat;
        // struk yang panjang bisa digulir di dalam area ini.
        val maxPreviewHeight = (resources.displayMetrics.heightPixels * 0.5f).toInt()
        val container = ScrollView(this).apply {
            isFillViewport = false
            addView(horizontal, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        }
        val previewHost = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(container, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxPreviewHeight))
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Pratinjau struk")
            .setView(previewHost)
            .setPositiveButton("Cetak struk") { _, _ -> printReceipt() }
            .setNegativeButton("Kembali", null)
            .show()
    }

    /** Membuat PDF struk mandiri agar bisa disimpan dan dibagikan lewat WhatsApp. */
    private fun createReceiptPdf(data: ReceiptData): ByteArray {
        val cols = paper.columns
        val lines = ReceiptFormatter.format(data, cols)
        val pageWidth = if (paper == Paper.MM58) 230 else 340
        val margin = 16f
        val lineHeight = 16f
        val pageHeight = (margin * 2 + lines.size * lineHeight + 20).toInt().coerceAtLeast(420)
        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create())
        val canvas: Canvas = page.canvas
        canvas.drawColor(android.graphics.Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = if (paper == Paper.MM58) 9.5f else 10.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        var y = margin + 12f
        lines.forEach { line ->
            paint.isFakeBoldText = line.bold
            paint.textSize = when (line.size) {
                // Baris TOTAL tetap memakai ukuran normal agar kolom nominal tidak melewati tepi PDF.
                TextSize.TALL -> if (line.text.startsWith("TOTAL")) {
                    if (paper == Paper.MM58) 9.5f else 10.5f
                } else if (paper == Paper.MM58) 12f else 13f
                TextSize.NORMAL -> if (paper == Paper.MM58) 9.5f else 10.5f
                else -> if (paper == Paper.MM58) 8f else 9f
            }
            val x = when (line.align) {
                Align.CENTER -> ((pageWidth - paint.measureText(line.text)) / 2f).coerceAtLeast(margin)
                Align.RIGHT -> (pageWidth - margin - paint.measureText(line.text)).coerceAtLeast(margin)
                else -> margin
            }
            canvas.drawText(line.text, x, y, paint)
            y += lineHeight
        }
        document.finishPage(page)
        val output = ByteArrayOutputStream()
        document.writeTo(output)
        document.close()
        return output.toByteArray()
    }

    private fun printReceipt() {
        val data = buildReceiptData()
        if (!validateReceipt(data)) return
        guardSavedSaleChange { sendReceipt(data) { recordSale(data, printed = true) { startNewTransaction() } } }
    }

    /** Mengirim struk ke printer (dengan logo & QR sesuai pilihan di tab Struk). */
    private fun sendReceipt(data: ReceiptData, onSuccess: (() -> Unit)? = null) {
        val r = binding.sectionReceipt
        val currentPaper = paper
        val lines = ReceiptFormatter.format(data, currentPaper.columns)
        val logoImage = if (r.checkPrintLogo.isChecked) logo else null
        val qrText = if (r.checkPrintQr.isChecked) r.inputReceiptQr.text?.toString()?.trim().orEmpty() else ""

        printJob("Struk", onSuccess) {
            val qr = if (qrText.isNotEmpty()) CodeGenerator.qr(qrText, currentPaper.dots / 2) else null
            PrintJobs.receipt(lines, logoImage, qr, currentPaper)
        }
    }

    // ---------- Simpan penjualan ----------

    /** Kunci isi keranjang: bila sama, penjualan tidak perlu disimpan ulang. */
    private fun cartKey(list: List<ReceiptItem>, paid: Long?, customerId: Long, discount: Long = 0L, pointsUsed: Int = 0, method: String = payMethod): String =
        list.joinToString("|") { "${it.name}\t${it.qty}\t${it.price}\t${it.cost}\t${it.productId}\t${it.unitQty}" } + "#" + (if (PayMethod.isCash(method)) paid ?: "" else "") + "@" + customerId + "~" + discount + "/" + pointsUsed + "^" + PayMethod.normalize(method)

    private fun isCartSaved(): Boolean =
        currentSale != null && currentSaleKey == currentPricing().let { pr ->
            cartKey(items,
                (parseNumber(binding.sectionReceipt.inputPaid.text?.toString()) ?: (pr.total - pendingSalePrepaid).coerceAtLeast(0L)) + pendingSalePrepaid,
                currentCustomer?.id ?: 0L, pr.discount, pr.pointsUsed) + "#DP" + pendingSalePrepaid
        }

    /**
     * Menyimpan penjualan ke Riwayat. Dipanggil otomatis setelah struk berhasil dicetak.
     * Cetak ulang daftar yang sama tidak membuat catatan baru; bila daftar barang diubah lalu
     * dicetak lagi, catatan yang lama diperbarui.
     */
    private class SaleResult(val sale: Sale, val lowStock: List<Product>, val stockFailed: Boolean)

    private fun recordSale(
        data: ReceiptData,
        printed: Boolean,
        /** True = laporan Telegram transaksi dikirim nanti oleh pemanggil (transaksi cicilan, setelah hutang dicatat). */
        deferTelegram: Boolean = false,
        onSaved: ((Sale) -> Unit)? = null
    ) {
        val customer = currentCustomer
        val key = cartKey(data.items, data.paid, customer?.id ?: 0L, data.discount, data.pointsUsed) + "#DP" + pendingSalePrepaid
        val existing = currentSale
        if (existing != null && key == currentSaleKey) {
            if (!printed) toast("Penjualan ini sudah tersimpan di Riwayat.")
            return
        }
        val sale = Sale(
            id = existing?.id ?: 0L,
            time = existing?.time ?: System.currentTimeMillis(),
            receiptNo = data.receiptNo,
            cashier = data.cashier,
            paid = data.paid?.minus(pendingSalePrepaid)?.coerceAtLeast(0L),
            items = data.items,
            customerId = customer?.id ?: 0L,
            customerName = customer?.name.orEmpty(),
            discount = data.discount,
            discountLabel = data.discountLabel,
            pointsUsed = data.pointsUsed,
            pointsValue = data.pointsValue,
            pointsEarned = data.pointsEarned,
            method = PayMethod.normalize(data.method),
            prepaid = pendingSalePrepaid.coerceAtLeast(0L)
        )
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    // Hitung selisih terhadap transaksi lama: transaksi baru mengurangi stok,
                    // sedangkan perubahan jumlah/produk hanya menerapkan selisihnya.
                    val deltas = StockOps.delta(existing?.items.orEmpty(), sale.items)
                    val beforeProducts = productStore.all().associateBy { it.id }
                    val changedProducts = productStore.adjustStock(deltas)
                    try {
                        val saved = if (existing != null) saleStore.update(sale) else saleStore.add(sale)
                        changedProducts.forEach { changed ->
                            val d = deltas[changed.id] ?: 0
                            val before = beforeProducts[changed.id]?.stock ?: changed.stock - d
                            runCatching { stockMovementStore.add(changed.id, changed.name, if (d < 0) "Penjualan" else "Penyesuaian transaksi", d, before, changed.stock, "Struk ${sale.receiptNo}") }
                        }
                        val low = changedProducts.filter { (deltas[it.id] ?: 0) < 0 && StockOps.isLow(it) }
                        SaleResult(saved, low, false)
                    } catch (e: Exception) {
                        // Jangan biarkan stok berubah bila transaksi gagal disimpan.
                        runCatching { productStore.adjustStock(deltas.mapValues { -it.value }) }
                        throw e
                    }
                }
            }
            result.onSuccess { res ->
                val saved = res.sale
                invalidatePointBalances()
                products = productStore.all()
                if (binding.sectionProducts.root.isVisible) renderProducts()
                if (items.isNotEmpty()) {  // daftar belum dikosongkan selama menyimpan
                    currentSale = saved
                    currentSaleKey = key
                }
                updateSaleStatus()
                if (!deferTelegram) reportSaleToTelegram(saved, previous = existing)
                if (res.lowStock.isNotEmpty()) telegramNotice("📦", "Stok menipis", res.lowStock.joinToString("\n") { "${it.name}: ${it.stock}" })
                LocalBackup.autoBackup(this@MainActivity)
                if (binding.sectionHistory.root.isVisible) refreshHistory()
                var message = if (existing != null) "Riwayat penjualan diperbarui" else "Penjualan tersimpan di Riwayat"
                if (res.lowStock.isNotEmpty()) {
                    message += "\nStok menipis: " +
                        res.lowStock.joinToString(", ") { "${it.name} (${it.stock.coerceAtLeast(0)})" }
                }
                val bar = Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
                    .setAction("Transaksi baru") { startNewTransaction() }
                // Pesan stok menipis bisa lebih dari dua baris.
                bar.view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)?.maxLines = 4
                bar.show()
                onSaved?.invoke(saved)
            }.onFailure { e ->
                showError("Penjualan gagal disimpan ke Riwayat: ${e.message}")
            }
        }
    }

    private fun startNewTransaction() {
        appliedDiscount = null
        pointsWanted = 0
        items.clear()
        currentSale = null
        currentSaleKey = null
        pendingSalePrepaid = 0L
        currentCustomer = null
        updateCustomerUi()
        binding.sectionReceipt.inputPaid.setText("")
        binding.sectionReceipt.radioPayCash.isChecked = true
        payMethod = PayMethod.CASH
        receiptStep = 1
        applyReceiptStep()
        renderItems()
        renderProductGrid()
    }

    private fun updateSaleStatus() {
        val r = binding.sectionReceipt
        val sale = currentSale
        r.txtSaleStatus.isVisible = sale != null
        if (sale == null) return
        if (isCartSaved()) {
            r.txtSaleStatus.text = "✓ Tersimpan di Riwayat (No. ${sale.receiptNo})"
            r.txtSaleStatus.setTextColor(ContextCompat.getColor(this, R.color.status_ok))
        } else {
            r.txtSaleStatus.text = "Data berubah sejak disimpan (barang atau pelanggan). Cetak atau simpan lagi untuk memperbarui Riwayat."
            r.txtSaleStatus.setTextColor(ContextCompat.getColor(this, R.color.status_error))
        }
    }

    // ---------- Halaman Riwayat & Laporan ----------

    private val localeId = Locale("id", "ID")

    private fun setupHistory() {
        val h = binding.sectionHistory
        h.chipGroupPeriod.setOnCheckedStateChangeListener { _, checkedIds ->
            val kind = when (checkedIds.firstOrNull()) {
                R.id.chipToday -> PeriodKind.TODAY
                R.id.chipYesterday -> PeriodKind.YESTERDAY
                R.id.chip7Days -> PeriodKind.LAST_7_DAYS
                R.id.chipThisMonth -> PeriodKind.THIS_MONTH
                R.id.chipLastMonth -> PeriodKind.LAST_MONTH
                R.id.chipAll -> PeriodKind.ALL
                else -> null  // "Pilih tanggal" diatur lewat pemilih tanggal
            }
            if (kind != null) {
                historyKind = kind
                refreshHistory()
            }
        }
        h.chipCustom.setOnClickListener { showDateRangePicker() }
        h.btnPrintRecap.setOnClickListener { printRecap() }
        updatePinStatus()
        setupTelegram()
        h.btnDeletePeriod.setOnClickListener {
            if (historyShown.isEmpty()) return@setOnClickListener
            val what = if (historyKind == PeriodKind.ALL) "SEMUA riwayat penjualan" else "Riwayat ${periodLabel(currentPeriod())}"
            confirmDeleteSales(historyShown, what)
        }
    }

    private fun chipIdFor(kind: PeriodKind): Int = when (kind) {
        PeriodKind.TODAY -> R.id.chipToday
        PeriodKind.YESTERDAY -> R.id.chipYesterday
        PeriodKind.LAST_7_DAYS -> R.id.chip7Days
        PeriodKind.THIS_MONTH -> R.id.chipThisMonth
        PeriodKind.LAST_MONTH -> R.id.chipLastMonth
        PeriodKind.ALL -> R.id.chipAll
        PeriodKind.CUSTOM -> R.id.chipCustom
    }

    private fun currentPeriod(): Period {
        val custom = customPeriod
        return if (historyKind == PeriodKind.CUSTOM && custom != null) {
            custom
        } else {
            Periods.of(historyKind, System.currentTimeMillis(), TimeZone.getDefault())
        }
    }

    private fun showDateRangePicker() {
        val picker = try {
            MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Pilih rentang tanggal")
                .build()
        } catch (e: Exception) {
            showError("Pemilih tanggal tidak bisa dibuka: ${e.message}")
            binding.sectionHistory.chipGroupPeriod.check(chipIdFor(historyKind))
            return
        }
        var picked = false
        picker.addOnPositiveButtonClickListener { selection ->
            val first = selection.first
            val second = selection.second
            if (first != null && second != null) {
                picked = true
                customPeriod = Periods.custom(first, second, TimeZone.getDefault())
                historyKind = PeriodKind.CUSTOM
                refreshHistory()
            }
        }
        picker.addOnDismissListener {
            // Dibatalkan: kembalikan pilihan chip sebelumnya.
            if (!picked) binding.sectionHistory.chipGroupPeriod.check(chipIdFor(historyKind))
        }
        picker.show(supportFragmentManager, "rentang_tanggal")
    }

    /** Label periode (hanya huruf ASCII agar bisa dicetak). */
    private fun periodLabel(period: Period): String {
        val day = SimpleDateFormat("EEEE, d MMM yyyy", localeId)
        val short = SimpleDateFormat("d MMM yyyy", localeId)
        val month = SimpleDateFormat("MMMM yyyy", localeId)
        val lastDay = Date(period.to - 1)
        return when (period.kind) {
            PeriodKind.TODAY -> "Hari ini, ${day.format(Date(period.from))}"
            PeriodKind.YESTERDAY -> "Kemarin, ${day.format(Date(period.from))}"
            PeriodKind.THIS_MONTH, PeriodKind.LAST_MONTH -> month.format(Date(period.from))
            PeriodKind.ALL -> "Semua riwayat"
            PeriodKind.LAST_7_DAYS, PeriodKind.CUSTOM -> {
                val a = short.format(Date(period.from))
                val b = short.format(lastDay)
                if (a == b) day.format(Date(period.from)) else "$a - $b"
            }
        }
    }

    private fun refreshHistory() {
        historyJob?.cancel()
        val hs = binding.sectionHistory
        val skeleton = if (hs.salesContainer.childCount == 0) {
            Motion.skeleton(hs.salesContainer, 4) {
                hs.cardSales.isVisible = true
                hs.txtHistoryEmpty.isVisible = false
            }
        } else null
        historyJob = lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { salesLedger() } }
            skeleton?.cancel()
            result.onSuccess { renderHistory(it) }
                .onFailure { showError("Riwayat tidak bisa dibaca: ${it.message}") }
        }
        historyJob?.invokeOnCompletion { hs.salesContainer.post { skeleton?.cancel() } }
    }

    private fun rupiahSigned(value: Long): String =
        if (value < 0) "-Rp ${ReceiptFormatter.rupiah(-value)}" else "Rp ${ReceiptFormatter.rupiah(value)}"

    private var summaryPagerReady = false

    /**
     * Halaman tambahan di kartu ringkasan Riwayat (geser kiri/kanan): Transfer, QRIS, dan Cicilan.
     * Hanya menampilkan data; angka kartu utama (halaman pertama) tidak diubah.
     */
    private fun renderSummaryPages(period: Period, list: List<Sale>, all: List<Sale>) {
        val h = binding.sectionHistory
        val pager = h.pagerSummary
        val scroll = h.scrollSummary
        val keepPage = scroll.currentPage()
        while (pager.childCount > 1) pager.removeViewAt(pager.childCount - 1)
        val label = periodLabel(period)

        fun statCell(title: String, value: String): View = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            addView(TextView(this@MainActivity, null, 0, R.style.StatLabel).apply { text = title })
            addView(TextView(this@MainActivity, null, 0, R.style.StatValue).apply { text = value })
        }

        fun addPage(title: String, mainLabel: String, mainValue: String, rows: List<List<Pair<String, String>>>) {
            val page = com.printerstruk.app.databinding.ItemSummaryPageBinding.inflate(layoutInflater, pager, false)
            page.txtPageTitle.text = title
            page.txtPageMainLabel.text = mainLabel
            page.txtPageMainValue.text = mainValue
            rows.forEachIndexed { index, cells ->
                page.pageRows.addView(LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dp(if (index == 0) 14 else 10) }
                    cells.forEach { (t, v) -> addView(statCell(t, v)) }
                })
            }
            pager.addView(page.root)
        }

        fun methodPage(method: String) {
            val rows = list.filter { it.isNonCash && PayMethod.normalize(it.method) == method }
            val name = PayMethod.label(method)
            addPage(
                "$name · $label", "Total $name (tidak masuk laci)", money(rows.sumOf { it.total }),
                listOf(
                    listOf("Jumlah transaksi" to rows.size.toString(), "Barang terjual" to "${rows.sumOf { it.qty }} pcs"),
                    listOf("Modal" to money(rows.sumOf { it.cost }), "Keuntungan" to rupiahSigned(rows.sumOf { it.profit }))
                )
            )
        }
        methodPage(PayMethod.TRANSFER)
        methodPage(PayMethod.QRIS)

        val credit = list.filter { it.isCredit && !it.isInstallment }
        val installments = list.filter { it.isInstallment }
        val debtIds = (credit + installments).mapNotNull { it.share?.debtId }.toSet()
        val remaining = debtIds.sumOf { id ->
            all.filter { it.share?.debtId == id }.minOfOrNull { it.share?.remainingAfter ?: 0L } ?: 0L
        }
        addPage(
            "Cicilan · $label", "Sisa hutang saat ini", money(remaining),
            listOf(
                listOf("Jumlah transaksi" to credit.size.toString(), "Total belanja cicilan" to money(credit.sumOf { it.share?.creditTotal ?: 0L })),
                listOf("DP diterima" to money(credit.sumOf { it.cashIn }), "Angsuran diterima" to money(installments.sumOf { it.cashIn })),
                listOf("Keuntungan (sesuai uang masuk)" to rupiahSigned((credit + installments).sumOf { it.recognizedProfit }))
            )
        )

        fun updateDots(selected: Int) {
            val dots = h.dotsSummary
            if (dots.childCount != pager.childCount) {
                dots.removeAllViews()
                repeat(pager.childCount) {
                    dots.addView(View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(dp(8), dp(8)).apply { marginStart = dp(4); marginEnd = dp(4) }
                    })
                }
            }
            for (i in 0 until dots.childCount) {
                val on = i == selected
                dots.getChildAt(i).background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(ContextCompat.getColor(this@MainActivity, if (on) R.color.brand else R.color.text_secondary))
                    alpha = if (on) 255 else 90
                }
            }
        }

        fun applyWidths() {
            val w = scroll.width
            if (w <= 0) return
            var changed = false
            for (i in 0 until pager.childCount) {
                val lp = pager.getChildAt(i).layoutParams
                if (lp.width != w) { lp.width = w; changed = true }
            }
            if (changed) pager.requestLayout()
        }

        if (!summaryPagerReady) {
            summaryPagerReady = true
            scroll.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> applyWidths() }
        }
        scroll.onPageChanged = { updateDots(it) }
        applyWidths()
        updateDots(keepPage.coerceIn(0, pager.childCount - 1))
        scroll.post { scroll.goToPage(keepPage, false) }
    }

    private fun renderHistory(all: List<Sale>) {
        val h = binding.sectionHistory
        val period = currentPeriod()
        val list = SalesRecap.filter(all, period)
        historyShown = list
        val recap = SalesRecap.summarize(list)

        h.txtPeriodLabel.text = periodLabel(period)
        h.txtProfit.text = rupiahSigned(recap.profit)
        h.txtProfit.setTextColor(
            ContextCompat.getColor(this, if (recap.profit < 0) R.color.on_hero_negative else R.color.on_hero)
        )
        // Kartu utama memisahkan penjualan reguler (Cash/Transfer/QRIS) dari transaksi cicilan.
        // Modal cicilan ditampilkan tersendiri agar tidak tercampur dengan modal penjualan reguler.
        val regularSales = list.filter { !it.isCredit && !it.isInstallment }
        val creditSales = list.filter { it.isCredit && !it.isInstallment }
        val regularRevenue = regularSales.sumOf { it.salesRevenue }
        val regularCost = regularSales.sumOf { it.cost }
        val creditCost = creditSales.sumOf { it.cost }

        h.txtRevenue.text = "Rp ${ReceiptFormatter.rupiah(regularRevenue)}"
        h.txtCost.text = "Rp ${ReceiptFormatter.rupiah(regularCost)}"
        h.txtTxCount.text = regularSales.size.plus(creditSales.size).toString()
        h.txtQtySoldLabel.text = "Modal Cicilan"
        h.txtQtySold.text = "Rp ${ReceiptFormatter.rupiah(creditCost)}"
        h.txtUnknownCost.isVisible = recap.unknownCostQty > 0
        h.txtUnknownCost.text = "* ${recap.unknownCostQty} barang terjual (Rp ${ReceiptFormatter.rupiah(recap.unknownCostRevenue)}) " +
            "belum ada modalnya, jadi tidak ikut dihitung dalam keuntungan. Isi modal di menu Produk " +
            "agar penjualan berikutnya terhitung."
        h.btnPrintRecap.isEnabled = list.isNotEmpty() && !busy
        h.btnDeletePeriod.isEnabled = list.isNotEmpty()
        renderSummaryPages(period, list, all)

        // Produk terlaris
        val top = SalesRecap.topProducts(list, 5)
        h.cardTopProducts.isVisible = top.isNotEmpty()
        h.topProductsContainer.removeAllViews()
        top.forEachIndexed { index, p ->
            val row = ItemProductRowBinding.inflate(layoutInflater, h.topProductsContainer, false)
            row.txtProductName.text = "${index + 1}. ${p.name}"
            row.txtProductInfo.text = when {
                p.unknownCostQty >= p.qty -> "${p.qty} pcs terjual • modal belum diisi"
                p.unknownCostQty > 0 -> "${p.qty} pcs terjual • untung ${rupiahSigned(p.profit)} (sebagian tanpa modal)"
                else -> "${p.qty} pcs terjual • untung ${rupiahSigned(p.profit)}"
            }
            row.txtProductPrice.text = "Rp ${ReceiptFormatter.rupiah(p.revenue)}"
            row.root.isClickable = false
            h.topProductsContainer.addView(row.root)
        }

        // Daftar transaksi, dikelompokkan per hari
        h.salesContainer.removeAllViews()
        val tz = TimeZone.getDefault()
        val days = SalesRecap.byDay(list, tz).associateBy { it.dayStart }
        val dayFormat = SimpleDateFormat("EEEE, d MMM yyyy", localeId)
        val timeFormat = SimpleDateFormat("HH:mm", localeId)
        var lastDay = Long.MIN_VALUE
        list.take(MAX_SALE_ROWS).forEach { sale ->
            val day = Periods.startOfDay(sale.time, tz)
            if (day != lastDay) {
                lastDay = day
                val header = ItemHistoryHeaderBinding.inflate(layoutInflater, h.salesContainer, false)
                val d = days[day]
                header.txtDayHeader.text = if (d == null) dayFormat.format(Date(day)) else
                    "${dayFormat.format(Date(day))}\n${d.transactions} transaksi • Rp ${ReceiptFormatter.rupiah(d.revenue)} • untung ${rupiahSigned(d.profit)}"
                h.salesContainer.addView(header.root)
            }
            val row = ItemProductRowBinding.inflate(layoutInflater, h.salesContainer, false)
            row.txtProductName.text = "${timeFormat.format(Date(sale.time))} • No. ${sale.receiptNo}"
            val unknown = if (sale.hasUnknownCost) " (sebagian tanpa modal)" else ""
            val who = if (sale.customerName.isBlank()) "" else "${sale.customerName} • "
            val share = sale.share
            row.txtProductInfo.text = when {
                sale.isInstallment -> "${who}Angsuran diterima • " +
                    (if (share != null && share.remainingAfter <= 0L) "LUNAS" else "sisa Rp ${ReceiptFormatter.rupiah(share?.remainingAfter ?: 0L)}")
                sale.isCredit -> "${who}${sale.qty} barang • CICILAN, total Rp ${ReceiptFormatter.rupiah(share?.creditTotal ?: sale.total)}" +
                    " • sisa Rp ${ReceiptFormatter.rupiah(share?.remainingAfter ?: 0L)}"
                else -> "$who${sale.qty} barang • untung ${rupiahSigned(sale.profit)}$unknown"
            }
            row.txtProductName.text = (if (sale.isInstallment) "Angsuran • " else "") + row.txtProductName.text
            row.txtProductPrice.text = if (sale.isNonCash) PayMethod.label(sale.method) else "Rp ${ReceiptFormatter.rupiah(sale.cashIn)}"
            row.imgRowIcon.setImageResource(R.drawable.ic_row_receipt)
            row.root.setOnClickListener { showSaleDetail(sale) }
            h.salesContainer.addView(row.root)
        }

        h.txtHistoryEmpty.isVisible = list.isEmpty()
        h.cardSales.isVisible = list.isNotEmpty()
        h.txtHistoryEmpty.text = if (all.isEmpty()) {
            "Belum ada penjualan tersimpan.\nPenjualan tercatat otomatis setiap kali struk dicetak di menu Transaksi."
        } else {
            "Tidak ada penjualan pada periode ini."
        }
        h.txtHistoryMore.isVisible = list.size > MAX_SALE_ROWS
        h.txtHistoryMore.text = "Menampilkan $MAX_SALE_ROWS transaksi terbaru dari ${list.size}. " +
            "Rekap di atas tetap menghitung semuanya."
    }

    /** Data struk dari penjualan yang tersimpan (nama & alamat toko memakai pengaturan saat ini). */
    private fun receiptDataOf(sale: Sale): ReceiptData {
        saveReceiptSettings()
        return ReceiptData(
            storeName = prefs.storeName,
            storeInfo = prefs.storeInfo,
            cashier = sale.cashier,
            items = sale.items,
            paid = sale.paid,
            footer = prefs.footer,
            dateTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date(sale.time)),
            receiptNo = sale.receiptNo,
            customer = sale.customerName,
            discount = sale.discount,
            discountLabel = sale.discountLabel,
            pointsUsed = sale.pointsUsed,
            pointsValue = sale.pointsValue,
            pointsEarned = sale.pointsEarned,
            pointsBalance = if (sale.customerId > 0L && loyalty.pointsEnabled) pointBalanceOf(sale.customerId) else -1,
            method = sale.method,
            creditPaid = sale.share?.takeIf { !it.installment }?.cashIn
        )
    }

    private fun showSaleDetail(sale: Sale) {
        if (sale.isInstallment) { showInstallmentEntryDetail(sale); return }
        val cols = paper.columns
        val data = receiptDataOf(sale)
        val receiptText = ReceiptFormatter.toPreview(ReceiptFormatter.format(data, cols), cols)
        val pad = dp(16)

        val info = TextView(this).apply {
            text = buildString {
                if (sale.customerName.isNotBlank()) append("Pelanggan: ${sale.customerName}\n")
                if (sale.discount > 0L) append("Diskon: -Rp ${ReceiptFormatter.rupiah(sale.discount)}" + (if (sale.discountLabel.isNotBlank()) " (${sale.discountLabel})" else "") + "\n")
                if (sale.pointsUsed > 0) append("Poin dipakai: ${sale.pointsUsed} (-Rp ${ReceiptFormatter.rupiah(sale.pointsValue)})\n")
                if (sale.pointsEarned > 0) append("Poin didapat: ${sale.pointsEarned}\n")
                if (sale.isNonCash) append("Pembayaran: ${PayMethod.label(sale.method)} (nominal tidak dihitung di Riwayat, tidak masuk laci)\n")
                else append("Penjualan: Rp ${ReceiptFormatter.rupiah(sale.total)}\n")
                sale.share?.let { sh ->
                    append("Uang masuk (DP): Rp ${ReceiptFormatter.rupiah(sh.cashIn)}\n")
                    append("Sisa hutang saat transaksi: Rp ${ReceiptFormatter.rupiah(sh.remainingAfter)}\n")
                    append("Angsuran berikutnya dicatat di Riwayat saat dibayar.\n")
                }
                append("Modal: Rp ${ReceiptFormatter.rupiah(sale.cost)}\n")
                append("Keuntungan: ${rupiahSigned(sale.profit)}")
                if (sale.hasUnknownCost) append("\n* Sebagian barang belum ada modalnya, tidak dihitung.")
            }
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setPadding(pad, dp(8), pad, dp(8))
        }
        val receiptView = TextView(this).apply {
            text = receiptText
            typeface = Typeface.MONOSPACE
            setTextSize(TypedValue.COMPLEX_UNIT_SP, if (paper == Paper.MM58) 12f else 10f)
            setTextColor(0xFF000000.toInt())
            setBackgroundColor(0xFFFFFFFF.toInt())
            setPadding(pad, pad, pad, pad)
        }
        val column = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(info)
            addView(HorizontalScrollView(this@MainActivity).apply { addView(receiptView) })
        }
        val title = SimpleDateFormat("EEEE, d MMM yyyy HH:mm", localeId).format(Date(sale.time))

        // Tombol dibuat sendiri di bawah area struk: Tutup di kiri, Cetak ulang di kanan,
        // dan selalu terlihat walaupun struknya panjang (struk digulir di dalam area sendiri).
        val holder = arrayOfNulls<androidx.appcompat.app.AlertDialog>(1)
        fun actionButton(label: String, onClick: () -> Unit) =
            com.google.android.material.button.MaterialButton(
                this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = label
                isAllCaps = false
                // Satu baris dengan tinggi sama, supaya tombol sebaris (Tutup & Cetak ulang) selalu sejajar.
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                insetTop = 0
                insetBottom = 0
                setPadding(dp(8), 0, dp(8), 0)
                androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    this, 10, 15, 1, android.util.TypedValue.COMPLEX_UNIT_SP
                )
                ButtonIcons.iconFor(label)?.let { ButtonIcons.setIcon(this, it, 20, 6) }
                setOnClickListener { holder[0]?.dismiss(); onClick() }
            }
        fun rowOf(vararg buttons: View) = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(4), 0, dp(4))
            buttons.forEachIndexed { i, b ->
                addView(b, LinearLayout.LayoutParams(0, dp(52), 1f).apply {
                    if (i > 0) marginStart = dp(8)
                })
            }
        }

        val hasManual = sale.items.any { it.productId == 0L }
        val buttonArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(12))
            val ownerButtons = mutableListOf<View>()
            if (hasManual) ownerButtons += actionButton("Ubah modal") {
                requireOwnerPin("Masukkan PIN pemilik untuk mengubah modal penjualan.", "edit_cost") { showEditManualCost(sale) }
            }
            ownerButtons += actionButton("Hapus") { confirmDeleteSales(listOf(sale), "Transaksi No. ${sale.receiptNo}") }
            addView(rowOf(*ownerButtons.toTypedArray()))
            addView(rowOf(
                actionButton("Tutup") {},
                actionButton("Cetak ulang") { sendReceipt(receiptDataOf(sale)) }
            ))
        }
        val maxReceiptHeight = (resources.displayMetrics.heightPixels * 0.5f).toInt()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(ScrollView(this@MainActivity).apply { addView(column) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxReceiptHeight))
            addView(buttonArea)
        }

        holder[0] = MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setView(content)
            .show()
    }

    /** Detail baris angsuran di Riwayat (bukan transaksi belanja, jadi tidak bisa diedit/dihapus dari sini). */
    private fun showInstallmentEntryDetail(sale: Sale) {
        val sh = sale.share ?: return
        val fmt = SimpleDateFormat("EEEE, d MMM yyyy HH:mm", localeId)
        MaterialAlertDialogBuilder(this)
            .setTitle("Angsuran diterima")
            .setMessage(buildString {
                append("Struk belanja: No. ${sale.receiptNo}\n")
                if (sale.customerName.isNotBlank()) append("Pelanggan: ${sale.customerName}\n")
                append("Waktu bayar: ${fmt.format(Date(sale.time))}\n\n")
                append("Total hutang: Rp ${ReceiptFormatter.rupiah(sh.creditTotal)}\n")
                append("Angsuran masuk: Rp ${ReceiptFormatter.rupiah(sh.cashIn)}\n")
                append(if (sh.remainingAfter <= 0L) "Status: LUNAS" else "Sisa hutang: Rp ${ReceiptFormatter.rupiah(sh.remainingAfter)}")
            })
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Lihat hutang") { _, _ -> openPage(Page.DEBTS) }
            .showWithTopClose()
    }

    /**
     * Pemilik toko mengisi modal barang yang diinput manual (tanpa produk terdaftar),
     * supaya modal dan keuntungan penjualan itu bisa dihitung. Hanya mengubah modal;
     * nama, jumlah, dan harga jual tidak berubah, jadi total penjualan tetap.
     */
    private fun showEditManualCost(sale: Sale) {
        val hintColor = ContextCompat.getColor(this, R.color.text_hint)
        val primary = ContextCompat.getColor(this, R.color.text_primary)
        val okColor = ContextCompat.getColor(this, R.color.status_ok)
        val badColor = ContextCompat.getColor(this, R.color.status_error)
        val manualIndexes = sale.items.indices.filter { sale.items[it].productId == 0L }
        val inputs = mutableMapOf<Int, EditText>()
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        manualIndexes.forEach { index ->
            val item = sale.items[index]
            val profitText = TextView(this).apply { textSize = 12f }
            val input = EditText(this).apply {
                hint = "Modal per barang (Rp)"
                setSingleLine(true)
                inputType = InputType.TYPE_CLASS_NUMBER
                formatRupiahInput(this, "Rp. ")
                if (item.cost > 0L) setText(item.cost.toString())
            }
            fun refresh() {
                val cost = parseNumber(input.text?.toString()) ?: 0L
                if (cost <= 0L) {
                    profitText.text = "Modal belum diisi, tidak dihitung"
                    profitText.setTextColor(hintColor)
                } else {
                    val profit = (item.price - cost) * item.qty
                    profitText.text = "Keuntungan: ${rupiahSigned(profit)}"
                    profitText.setTextColor(if (profit >= 0) okColor else badColor)
                }
            }
            input.doAfterTextChanged { refresh() }
            refresh()
            inputs[index] = input
            list.addView(TextView(this).apply {
                text = item.name; textSize = 15f; setTypeface(typeface, Typeface.BOLD); setTextColor(primary)
                setPadding(0, dp(12), 0, 0)
            })
            list.addView(TextView(this).apply {
                text = "${item.qty} x Rp ${ReceiptFormatter.rupiah(item.price)} = Rp ${ReceiptFormatter.rupiah(item.subtotal)}" +
                    if (item.bundleDiscount > 0L) "  (banding ${item.bundleQty} = Rp ${ReceiptFormatter.rupiah(item.bundlePrice)})" else ""
                textSize = 12f; setTextColor(hintColor)
            })
            list.addView(input)
            list.addView(profitText)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(TextView(this@MainActivity).apply {
                text = "Isi modal per barang untuk barang yang diinput manual. Nama, jumlah, dan harga jual tidak berubah."
                textSize = 13f; setTextColor(hintColor)
            })
            addView(ScrollView(this@MainActivity).apply { addView(list) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (resources.displayMetrics.heightPixels * 0.45f).toInt()))
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Ubah modal penjualan")
            .setView(root)
            .setPositiveButton("Simpan") { _, _ ->
                val newItems = sale.items.mapIndexed { index, item ->
                    val field = inputs[index]
                    if (field == null) item
                    else item.copy(cost = parseNumber(field.text?.toString()) ?: 0L)
                }
                val updated = sale.copy(items = newItems)
                try {
                    saleStore.update(updated)
                    invalidatePointBalances()
                    runCatching { LocalBackup.autoBackup(this) }
                } catch (e: Exception) {
                    showError("Gagal menyimpan modal: ${e.message}")
                    return@setPositiveButton
                }
                toast("Modal tersimpan")
                refreshHistory()
                showSaleDetail(updated)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDeleteSales(allRows: List<Sale>, what: String) {
        // Baris angsuran adalah catatan hutang, bukan transaksi: tidak ikut dihapus dari Riwayat.
        val sales = allRows.filter { !it.isInstallment }
        if (sales.isEmpty()) return
        val total = sales.sumOf { it.total }
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus riwayat?")
            .setMessage(
                "$what akan dihapus permanen (${sales.size} transaksi, penjualan Rp ${ReceiptFormatter.rupiah(total)}).\n\n" +
                    "Stok produk tidak berubah (barang yang sudah terjual tetap mengurangi stok). Data yang sudah dihapus tidak bisa dikembalikan."
            )
            .setPositiveButton("Hapus") { _, _ ->
                requireOwnerPin("Masukkan PIN pemilik untuk menghapus riwayat.", "delete_history") {
                    deleteSales(sales, what)
                }
            }
            .setNegativeButton("Batal", null)
            .showWithTopClose()
    }

    private fun deleteSales(sales: List<Sale>, what: String) {
        val ids = sales.map { it.id }.toSet()
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    // Menghapus riwayat hanya menghapus catatannya. Barang yang sudah keluar / terjual
                    // tetap mengurangi stok, jadi stok produk TIDAK dikembalikan.
                    val actuallyRemoving = saleStore.all().filter { it.id in ids }
                    invalidatePointBalances()
                    val removed = saleStore.delete(ids)
                    logActivity("Hapus transaksi", "$removed transaksi, total ${money(actuallyRemoving.sumOf { it.total })}: " +
                        actuallyRemoving.take(5).joinToString { it.receiptNo })
                    Pair(removed, false)
                }
            }
            result.onSuccess { (removed, restored) ->
                val cur = currentSale
                if (cur != null && cur.id in ids) {
                    currentSale = null
                    currentSaleKey = null
                    updateSaleStatus()
                }
                products = productStore.all()
                LocalBackup.autoBackup(this@MainActivity)
                if (binding.sectionProducts.root.isVisible) renderProducts()
                toast("$removed transaksi dihapus" + if (restored) ", stok disesuaikan" else "")
                if (binding.scrollHome.isVisible) refreshHome()
                val tg = TelegramReporter.settings()
                TelegramReporter.report(
                    TelegramFormat.deleted(prefs.storeName, what, sales, nowText(), tg.showProfit),
                    sendNow = true
                )
                refreshHistory()
            }.onFailure { e ->
                showError("Gagal menghapus riwayat: ${e.message}")
                refreshHistory()
            }
        }
    }

    // ---------- Laporan Telegram ----------

    private var updatingTelegramUi = false
    private val telegramListener: () -> Unit = { updateTelegramUi() }

    private fun nowText(): String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date())

    /** Pemberitahuan penting (PIN, hapus) langsung dikirim, walaupun mode Offline. */
    private fun telegramNotice(icon: String, title: String, body: String, sendNow: Boolean = true) {
        TelegramReporter.report(TelegramFormat.notice(icon, title, prefs.storeName, body, nowText()), sendNow)
    }

    private fun telegramEscape(value: String): String = value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private fun reportCustomerTelegram(title: String, customer: Customer, detail: String) {
        if (!::prefs.isInitialized) return
        val body = "<b>${telegramEscape(title)}</b>\n" +
            "Nama: ${telegramEscape(customer.name)}\nNo. HP: ${telegramEscape(customer.phone.ifBlank { "-" })}\n" +
            "Alamat: ${telegramEscape(customer.address.ifBlank { "-" })}\nCatatan: ${telegramEscape(customer.note.ifBlank { "-" })}\n" +
            "Waktu: ${telegramEscape(nowText())}\n${telegramEscape(detail)}"
        TelegramReporter.report(body)
    }

    private fun reportDebtTelegram(title: String, debt: Debt, detail: String) {
        val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        val orderedPayments = debt.payments.sortedBy { it.time }
        val hasInitialDp = orderedPayments.firstOrNull()?.note?.contains("awal", ignoreCase = true) == true
        val payments = orderedPayments.mapIndexed { index, p ->
            val label = if (index == 0 && hasInitialDp) "DP AWAL TRANSAKSI" else "ANGSURAN KE-${if (hasInitialDp) index else index + 1}"
            "<b>${telegramEscape(label)}</b>\nNominal: ${money(p.amount)}\nTanggal: ${dateFmt.format(Date(p.time))}\nMetode: ${telegramEscape(com.printerstruk.app.sales.PayMethod.label(p.method))}" +
                if (p.note.isNotBlank()) "\nCatatan: ${telegramEscape(p.note)}" else ""
        }.joinToString("\n\n").ifBlank { "Belum ada pembayaran" }
        val body = buildString {
            append("<b>${telegramEscape(title)}</b>\n")
            append("No. hutang: ${debt.id}\nPelanggan: ${telegramEscape(debt.customerName)}\n")
            append("No. HP: ${telegramEscape(debt.customerPhone.ifBlank { "-" })}\nKeperluan: ${telegramEscape(debt.title)}\n")
            append("Dibuat: ${dateFmt.format(Date(debt.createdAt))}\nJatuh tempo: ${telegramEscape(debt.dueDate.ifBlank { "-" })}\n")
            append("Total hutang: ${money(debt.principal)}\nTerbayar: ${money(debt.paid)}\nSisa: ${money(debt.remaining)}\n")
            append("Status: ${if (debt.isPaid) "LUNAS" else "BELUM LUNAS"}\nCatatan: ${telegramEscape(debt.note.ifBlank { "-" })}\n")
            append("\n<b>RIWAYAT PEMBAYARAN</b>\n$payments\n")
            append("\n${telegramEscape(detail)}\nWaktu notifikasi: ${telegramEscape(nowText())}")
        }
        TelegramReporter.report(body)
    }

    private fun reportSaleToTelegram(sale: Sale, previous: Sale?, creditPaid: Long? = null) {
        val tg = TelegramReporter.settings()
        if (!tg.enabled) return
        // Transaksi cicilan: uang masuk hanya pembayaran awal (DP), sisanya menjadi hutang.
        val reported = if (creditPaid == null) sale else {
            val principal = sale.total
            val dp = creditPaid.coerceIn(0L, principal)
            fun part(v: Long) = if (principal <= 0L) 0L else v * dp / principal
            sale.copy(share = com.printerstruk.app.sales.CashShare(
                cashIn = dp, cost = part(sale.cost), profit = part(sale.profit),
                installment = false, debtId = 0L, creditTotal = principal,
                remainingAfter = (principal - dp).coerceAtLeast(0L)
            ))
        }
        val store = prefs.storeName
        val showProfit = tg.showProfit
        val dateTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date(sale.time))
        lifecycleScope.launch {
            val today = withContext(Dispatchers.IO) {
                runCatching {
                    val period = Periods.of(PeriodKind.TODAY, System.currentTimeMillis(), TimeZone.getDefault())
                    SalesRecap.summarize(SalesRecap.filter(salesLedger(), period))
                }.getOrNull()
            }
            // Transaksi yang diubah dengan PIN langsung dilaporkan, walaupun mode Offline.
            TelegramReporter.report(
                TelegramFormat.sale(store, reported, dateTime, today, showProfit, previous),
                sendNow = previous != null
            )
            val stockProducts = withContext(Dispatchers.IO) { productStore.all() }
            val stockNotice = TelegramFormat.stockSold(store, sale.items, stockProducts, dateTime)
            if (stockNotice.isNotBlank()) TelegramReporter.report(stockNotice, sendNow = previous != null)
        }
    }

    private fun setupTelegram() {
        val h = binding.sectionTelegram
        h.btnTelegramSettings.setOnClickListener {
            requireOwnerPin("Masukkan PIN pemilik untuk membuka pengaturan Telegram.", "telegram_settings") { showTelegramSettings() }
        }
        h.toggleTelegramMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked || updatingTelegramUi) return@addOnButtonCheckedListener
            val mode = if (checkedId == R.id.btnModeOffline) TelegramMode.OFFLINE else TelegramMode.ONLINE
            if (mode == TelegramReporter.settings().mode) return@addOnButtonCheckedListener
            val notice = if (mode == TelegramMode.OFFLINE) {
                TelegramFormat.notice(
                    "📴", "Mode Offline diaktifkan", prefs.storeName,
                    "Laporan berikutnya disimpan di HP dan dikirim saat kembali ke mode Online.", nowText()
                )
            } else {
                TelegramFormat.notice(
                    "📶", "Mode Online diaktifkan", prefs.storeName,
                    "Laporan yang tertunda dikirim sekarang.", nowText()
                )
            }
            TelegramReporter.setMode(mode, notice)
            toast(
                if (mode == TelegramMode.OFFLINE) "Mode Offline: laporan disimpan dulu di HP"
                else "Mode Online: laporan langsung dikirim"
            )
            updateTelegramUi()
        }
        h.btnTelegramSendNow.setOnClickListener {
            toast("Mengirim ${TelegramReporter.pending} laporan…")
            TelegramReporter.sendPending()
        }
        h.btnTelegramRecap.setOnClickListener { sendRecapToTelegram() }
        updateTelegramUi()
    }

    private fun updateTelegramUi() {
        val h = binding.sectionTelegram
        val tg = TelegramReporter.settings()
        val pending = TelegramReporter.pending
        h.layoutTelegramActive.isVisible = tg.enabled

        updatingTelegramUi = true
        h.toggleTelegramMode.check(if (tg.mode == TelegramMode.OFFLINE) R.id.btnModeOffline else R.id.btnModeOnline)
        updatingTelegramUi = false

        val status = StringBuilder()
        if (!tg.enabled) {
            status.append("Nonaktif. Tekan Pengaturan untuk mengaktifkan (perlu PIN pemilik).")
        } else {
            status.append("Aktif → ").append(tg.chatName.ifBlank { "belum terhubung" })
            status.append(
                if (tg.mode == TelegramMode.ONLINE) "\nMode Online: laporan langsung dikirim setiap transaksi."
                else "\nMode Offline: laporan disimpan di HP, dikirim saat kembali ke mode Online."
            )
            if (pending > 0) {
                status.append("\n⏳ $pending laporan menunggu dikirim")
            } else if (tg.lastSentAt > 0L) {
                val time = SimpleDateFormat("dd/MM HH:mm", Locale.US).format(Date(tg.lastSentAt))
                status.append("\n✓ Semua laporan terkirim (terakhir $time)")
            }
            tg.lastError?.let { status.append("\n⚠ ").append(it) }
        }
        h.txtTelegramStatus.text = status
        h.btnTelegramSendNow.isEnabled = tg.enabled && pending > 0
    }

    private fun sendRecapToTelegram() {
        val tg = TelegramReporter.settings()
        if (!tg.enabled) {
            toast("Laporan Telegram belum aktif")
            return
        }
        val list = historyShown
        if (list.isEmpty()) {
            toast("Tidak ada penjualan pada periode ini.")
            return
        }
        val dayLabel = SimpleDateFormat("EEE dd/MM", localeId)
        val text = TelegramFormat.recap(
            store = prefs.storeName,
            periodLabel = periodLabel(currentPeriod()),
            recap = SalesRecap.summarize(list),
            top = SalesRecap.topProducts(list, 10),
            days = SalesRecap.byDay(list, TimeZone.getDefault()),
            dayLabel = { dayLabel.format(Date(it)) },
            showProfit = tg.showProfit
        )
        TelegramReporter.report(text, sendNow = true)
        toast("Rekap dikirim ke Telegram")
    }

    private fun chatTypeLabel(type: String): String = when (type) {
        "private" -> " (pribadi)"
        "group", "supergroup" -> " (grup)"
        "channel" -> " (channel)"
        else -> ""
    }

    /** Pengaturan Telegram (dibuka setelah PIN pemilik benar). */
    private fun showTelegramSettings() {
        val tg = TelegramReporter.settings()
        val tb = DialogTelegramBinding.inflate(layoutInflater)
        var token = tg.token
        var chatId = tg.chatId
        var chatName = tg.chatName
        var botName = tg.botName

        tb.switchTelegram.isChecked = tg.enabled
        tb.inputTelegramToken.setText(token)
        tb.checkTelegramProfit.isChecked = tg.showProfit

        fun showChat() {
            tb.txtTelegramChat.text = when {
                chatId.isNotBlank() ->
                    "✓ Terhubung ke: $chatName" + if (botName.isNotBlank()) "\nBot: @$botName" else ""
                botName.isNotBlank() ->
                    "Bot @$botName ditemukan, tapi belum ada pesan untuknya. Buka t.me/$botName di Telegram, " +
                        "tekan Start (atau kirim /start), lalu tekan Hubungkan lagi."
                else -> "Belum terhubung."
            }
        }
        showChat()

        tb.btnTelegramConnect.setOnClickListener {
            val typed = tb.inputTelegramToken.text?.toString()?.trim().orEmpty()
            if (!TelegramFormat.isValidToken(typed)) {
                tb.layoutTelegramToken.error = "Token tidak valid. Salin token lengkap dari @BotFather (contoh: 123456789:AAH…)."
                return@setOnClickListener
            }
            tb.layoutTelegramToken.error = null
            tb.btnTelegramConnect.isEnabled = false
            tb.txtTelegramChat.text = "Menghubungkan…"
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching { TelegramApi.getMe(typed) to TelegramApi.findLatestChat(typed) }
                }
                tb.btnTelegramConnect.isEnabled = true
                result.onSuccess { (bot, chat) ->
                    if (typed != token) {  // token baru: chat lama tidak berlaku lagi
                        chatId = ""
                        chatName = ""
                    }
                    token = typed
                    botName = bot
                    if (chat != null) {
                        chatId = chat.id
                        chatName = chat.name + chatTypeLabel(chat.type)
                    }
                    showChat()
                }.onFailure { e ->
                    tb.txtTelegramChat.text = "Gagal menghubungkan: ${e.message}"
                }
            }
        }

        tb.btnTelegramTest.setOnClickListener {
            if (chatId.isBlank()) {
                toast("Tekan Hubungkan dulu")
                return@setOnClickListener
            }
            val testToken = token
            val testChat = chatId
            val text = TelegramFormat.notice(
                "✅", "Tes laporan KasIm Kasir Pintar", prefs.storeName,
                "Jika pesan ini masuk, laporan Telegram sudah siap dipakai.", nowText()
            )
            tb.btnTelegramTest.isEnabled = false
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching { TelegramReporter.sendTest(testToken, testChat, text) }
                }
                tb.btnTelegramTest.isEnabled = true
                result.onSuccess { toast("Pesan tes terkirim. Cek Telegram Anda.") }
                    .onFailure { e -> showError("Pesan tes gagal: ${e.message}") }
            }
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Laporan Telegram")
            .setView(tb.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()
        dialog.setOnShowListener {
            ButtonIcons.decorateDialog(dialog)
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val wantEnabled = tb.switchTelegram.isChecked
                val typed = tb.inputTelegramToken.text?.toString()?.trim().orEmpty()
                if (typed != token) {
                    tb.layoutTelegramToken.error = "Token berubah. Tekan Hubungkan dulu."
                    return@setOnClickListener
                }
                if (wantEnabled && (token.isBlank() || chatId.isBlank())) {
                    tb.txtTelegramChat.text = "Belum terhubung. Isi token lalu tekan Hubungkan sampai muncul \"Terhubung ke\"."
                    return@setOnClickListener
                }
                tg.token = token
                tg.chatId = chatId
                tg.chatName = chatName
                tg.botName = botName
                tg.showProfit = tb.checkTelegramProfit.isChecked

                when {
                    wantEnabled && !tg.enabled -> {
                        val modeText = if (tg.mode == TelegramMode.ONLINE) "Online" else "Offline"
                        TelegramReporter.setEnabled(
                            true,
                            TelegramFormat.notice(
                                "🔔", "Laporan Telegram aktif", prefs.storeName,
                                "Laporan setiap transaksi akan dikirim ke chat ini (mode $modeText).", nowText()
                            )
                        )
                        toast("Laporan Telegram aktif")
                    }
                    !wantEnabled && tg.enabled -> {
                        TelegramReporter.setEnabled(
                            false,
                            TelegramFormat.notice(
                                "🔕", "Laporan Telegram dinonaktifkan", prefs.storeName,
                                "Dinonaktifkan dengan PIN pemilik. Tidak ada laporan lagi sampai diaktifkan kembali.",
                                nowText()
                            )
                        )
                        toast("Laporan Telegram dinonaktifkan")
                    }
                    else -> {
                        if (tg.enabled) TelegramReporter.onAppResumed()
                        toast("Pengaturan Telegram disimpan")
                    }
                }
                dialog.dismiss()
                updateTelegramUi()
            }
        }
        dialog.showWithTopClose()
    }

    // ---------- PIN pemilik ----------

    private fun itemsKey(list: List<ReceiptItem>): String =
        list.joinToString("|") { "${it.name}\t${it.qty}\t${it.price}\t${it.cost}" }

    /**
     * Transaksi yang sudah tersimpan hanya boleh diubah (daftar barangnya) dengan PIN pemilik,
     * agar nilai penjualan tidak bisa dikurangi diam-diam setelah struk dicetak.
     * Mengubah uang bayar saja tetap boleh tanpa PIN.
     */
    private fun guardSavedSaleChange(proceed: () -> Unit) {
        val sale = currentSale
        if (sale == null || itemsKey(sale.items) == itemsKey(items)) {
            proceed()
            return
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Transaksi sudah tersimpan")
            .setMessage(
                "Struk No. ${sale.receiptNo} sudah tercatat di Riwayat, lalu daftar barangnya diubah. " +
                    "Mengubah transaksi yang sudah tersimpan hanya bisa dengan PIN pemilik.\n\n" +
                    "Jika pembeli menambah barang: tekan \"Transaksi baru\", lalu masukkan barang tambahannya saja."
            )
            .setPositiveButton("Ubah dengan PIN") { _, _ ->
                requireOwnerPin("Masukkan PIN pemilik untuk mengubah transaksi No. ${sale.receiptNo}.", "edit_sale") { proceed() }
            }
            .setNegativeButton("Batal", null)
            .showWithTopClose()
    }

    /** Menampilkan dialog dengan ikon tutup di pojok kanan atas, tanpa tombol Batal di footer. */
    private fun com.google.android.material.dialog.MaterialAlertDialogBuilder.showWithTopClose(
        titleOverride: CharSequence? = null,
        titleIcon: Int? = null
    ): androidx.appcompat.app.AlertDialog = create().showWithTopClose(titleOverride, titleIcon)

    private fun androidx.appcompat.app.AlertDialog.showWithTopClose(
        titleOverride: CharSequence? = null,
        titleIcon: Int? = null
    ): androidx.appcompat.app.AlertDialog {
        // Title eksplisit dipakai bila view judul bawaan belum sempat di-inflate.
        val titleText = titleOverride
            ?: findViewById<TextView>(com.google.android.material.R.id.alertTitle)?.text
            ?: ""
        val titleBar = LinearLayout(this@MainActivity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(8), dp(10), dp(6))
        }
        // Ikon 3D opsional di sebelah kiri judul.
        if (titleIcon != null) {
            titleBar.addView(ImageView(this@MainActivity).apply {
                setImageResource(titleIcon)
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                layoutParams = LinearLayout.LayoutParams(dp(40), dp(40)).apply { marginEnd = dp(10) }
            })
        }
        titleBar.addView(TextView(this@MainActivity).apply {
            text = titleText
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        // Area sentuh tetap 44dp, tetapi ikon 3D yang terlihat hanya sekitar 28dp.
        val closeHitArea = FrameLayout(this@MainActivity).apply {
            contentDescription = "Tutup"
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
            addView(ImageView(this@MainActivity).apply {
                setImageResource(R.drawable.ic_close_3d)
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = FrameLayout.LayoutParams(dp(30), dp(30), Gravity.CENTER)
            })
            setOnClickListener { dismiss() }
        }
        titleBar.addView(closeHitArea)
        setCustomTitle(titleBar)
        show()
        getButton(DialogInterface.BUTTON_NEGATIVE)?.visibility = View.GONE
        ButtonIcons.decorateDialog(this)
        return this
    }

    /**
     * Sama seperti [requireOwnerPin] di bawah, tetapi hanya meminta PIN bila fitur [featureKey]
     * sengaja dikunci pemilik di Keamanan & Kunci Menu. Bawaannya tidak dikunci: langsung dijalankan.
     */
    private fun requireOwnerPin(message: String, featureKey: String, onGranted: () -> Unit) {
        if (securitySettings.isFeatureLocked(featureKey)) requireOwnerPin(message, onGranted) else onGranted()
    }

    /** Menjalankan [onGranted] hanya setelah PIN pemilik benar. Jika PIN belum ada, minta dibuat dulu. */
    private fun requireOwnerPin(message: String, onGranted: () -> Unit) {
        if (!ownerPin.isSet) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Buat PIN pemilik dulu")
                .setMessage("Buat PIN pemilik terlebih dahulu. PIN ini menjadi metode cadangan jika sidik jari tidak tersedia.")
                .setPositiveButton("Buat PIN") { _, _ -> showCreatePin(changing = false, onDone = onGranted) }
                .setNegativeButton("Batal", null)
                .showWithTopClose()
            return
        }
        authenticateWithBiometricOrPin(message) {
            logActivity("Verifikasi keamanan", message)
            onGranted()
        }
    }

    /** Fingerprint menjadi metode utama; PIN aplikasi tetap tersedia sebagai cadangan. */
    private fun authenticateWithBiometricOrPin(message: String, mustComplete: Boolean = false, onGranted: () -> Unit) {
        if (!securitySettings.biometricEnabled) {
            showPinEntry(message, onGranted, onRecovered = onGranted, cancelable = !mustComplete)
            return
        }
        val manager = BiometricManager.from(this)
        val can = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        if (can != BiometricManager.BIOMETRIC_SUCCESS) {
            showPinEntry("Fingerprint tidak tersedia pada perangkat ini.\n\n$message", onGranted, onRecovered = onGranted, cancelable = !mustComplete)
            return
        }
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                appSecurityUnlocked = true
                onGranted()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                // Tombol negatif, batal, sensor bermasalah, atau lockout: selalu sediakan PIN KasIm.
                showPinEntry("$errString\n\n$message", onGranted, onRecovered = onGranted, cancelable = !mustComplete)
            }

            override fun onAuthenticationFailed() {
                toast("Sidik jari tidak cocok. Coba lagi atau gunakan PIN.")
            }
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Verifikasi pemilik")
            .setSubtitle(message)
            .setDescription("Tempelkan sidik jari atau pilih Gunakan PIN.")
            .setNegativeButtonText("Gunakan PIN")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()
        prompt.authenticate(info)
    }

    /** Mencatat aktivitas penting beserta nama kasir yang tertulis di pengaturan. */
    private fun logActivity(action: String, detail: String) {
        if (!::activityLog.isInitialized || !::prefs.isInitialized) return
        activityLog.add(prefs.cashier.ifBlank { "Kasir" }, action, detail)
    }

    private fun lockMessage(remainingMs: Long): String {
        val minutes = ((remainingMs + 59_999L) / 60_000L).coerceAtLeast(1L)
        val wait = if (minutes >= 120) "${(minutes + 59) / 60} jam" else "$minutes menit"
        return "Terlalu banyak salah. Coba lagi dalam $wait."
    }

    /** Dialog PIN yang tidak tertutup saat isian salah. */
    private fun pinDialog(
        title: String,
        pb: DialogPinBinding,
        positive: String,
        withForgot: Boolean,
        onPositive: (dialog: androidx.appcompat.app.AlertDialog) -> Unit,
        onForgot: (() -> Unit)? = null,
        cancelable: Boolean = true
    ) {
        val builder = MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setView(pb.root)
            .setPositiveButton(positive, null)
        if (withForgot) builder.setNeutralButton("Lupa PIN?", null)
        val dialog = builder.create()
        val pinTitleBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(12), dp(12), dp(8))
        }
        pinTitleBar.addView(TextView(this).apply {
            text = title; setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f); setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        if (cancelable) {
            pinTitleBar.addView(ImageView(this).apply {
                setImageResource(android.R.drawable.ic_menu_close_clear_cancel); contentDescription = "Tutup"
                setPadding(dp(10), dp(10), dp(10), dp(10)); layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
                setOnClickListener { dialog.dismiss() }
            })
        }
        dialog.setCancelable(cancelable)
        dialog.setCanceledOnTouchOutside(cancelable)
        dialog.setCustomTitle(pinTitleBar)
        dialog.setOnShowListener {
            ButtonIcons.decorateDialog(dialog)
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener { onPositive(dialog) }
            if (withForgot) {
                dialog.getButton(DialogInterface.BUTTON_NEUTRAL).setOnClickListener {
                    dialog.dismiss()
                    onForgot?.invoke()
                }
            }
        }
        val done = TextView.OnEditorActionListener { _, _, _ ->
            dialog.getButton(DialogInterface.BUTTON_POSITIVE)?.performClick()
            true
        }
        val confirmShown = pb.layoutPinConfirm.isVisible
        pb.inputPin.setOnEditorActionListener(if (confirmShown) {
            TextView.OnEditorActionListener { _, _, _ -> pb.inputPinConfirm.requestFocus(); true }
        } else done)
        pb.inputPinConfirm.setOnEditorActionListener(done)
        if (!confirmShown) pb.inputPin.imeOptions = EditorInfo.IME_ACTION_DONE
        dialog.showWithTopClose()
        // PAN: dialog digeser naik di atas keyboard sehingga seluruh isi (PIN + Ulangi PIN) tampil tanpa digulir.
        dialog.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        )
        // Jangan biarkan konten dialog dikompresi saat keyboard angka tampil.
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        pb.root.isFocusableInTouchMode = true
        pb.inputPin.requestFocus()
    }

    private fun showPinEntry(message: String, onGranted: () -> Unit, onRecovered: () -> Unit, cancelable: Boolean = true) {
        val pb = DialogPinBinding.inflate(layoutInflater)
        pb.txtPinMessage.text = message
        pb.layoutPin.hint = "PIN pemilik"
        pinDialog(
            title = "PIN pemilik",
            pb = pb,
            positive = "OK",
            withForgot = true,
            onPositive = { dialog ->
                when (val result = ownerPin.checkPin(pb.inputPin.text?.toString().orEmpty())) {
                    PinCheck.Ok -> {
                        dialog.dismiss()
                        onGranted()
                    }
                    PinCheck.NotSet -> {
                        dialog.dismiss()
                        requireOwnerPin(message, onGranted)
                    }
                    is PinCheck.Wrong -> {
                        pb.layoutPin.error = "PIN salah. Sisa ${result.attemptsLeft} kali percobaan."
                        pb.inputPin.setText("")
                    }
                    is PinCheck.Locked -> {
                        pb.layoutPin.error = lockMessage(result.remainingMs)
                        pb.inputPin.setText("")
                    }
                }
            },
            onForgot = { showRecoveryEntry(onRecovered) },
            cancelable = cancelable
        )
    }

    /** Lupa PIN: masukkan kode pemulihan, lalu buat PIN baru. */
    private fun showRecoveryEntry(onDone: () -> Unit) {
        val pb = DialogPinBinding.inflate(layoutInflater)
        pb.txtPinMessage.text = "Masukkan kode pemulihan yang dicatat saat PIN dibuat (contoh: K7QM-3XTP). " +
            "Setelah itu Anda bisa membuat PIN baru."
        pb.layoutPin.hint = "Kode pemulihan"
        pb.layoutPin.endIconMode = TextInputLayout.END_ICON_NONE
        pb.inputPin.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS or
            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        pb.inputPin.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(12), InputFilter.AllCaps())
        pinDialog(
            title = "Lupa PIN",
            pb = pb,
            positive = "Lanjut",
            withForgot = false,
            onPositive = { dialog ->
                when (val result = ownerPin.checkRecovery(pb.inputPin.text?.toString().orEmpty())) {
                    PinCheck.Ok -> {
                        dialog.dismiss()
                        telegramNotice("⚠️", "Kode pemulihan PIN dipakai", "Jika ini bukan Anda, segera ganti PIN pemilik.")
                        showCreatePin(changing = true, onDone = onDone)
                    }
                    PinCheck.NotSet -> {
                        dialog.dismiss()
                        showCreatePin(changing = false, onDone = onDone)
                    }
                    is PinCheck.Wrong -> pb.layoutPin.setError("Kode salah. Sisa ${result.attemptsLeft} kali percobaan.")
                    is PinCheck.Locked -> pb.layoutPin.setError(lockMessage(result.remainingMs))
                }
            }
        )
    }

    private fun showCreatePin(changing: Boolean, onDone: () -> Unit) {
        val pb = DialogPinBinding.inflate(layoutInflater)
        pb.txtPinMessage.text = "PIN ${OwnerPin.MIN_LENGTH}–${OwnerPin.MAX_LENGTH} angka, hanya pemilik toko yang boleh tahu. " +
            "PIN dipakai untuk mengunci menu yang Anda pilih di Keamanan & Kunci Menu."
        pb.layoutPin.hint = if (changing) "PIN baru" else "PIN pemilik"
        pb.layoutPinConfirm.isVisible = true
        pinDialog(
            title = if (changing) "Buat PIN baru" else "Buat PIN pemilik",
            pb = pb,
            positive = "Simpan",
            withForgot = false,
            onPositive = { dialog ->
                val first = pb.inputPin.text?.toString().orEmpty()
                val second = pb.inputPinConfirm.text?.toString().orEmpty()
                pb.layoutPin.error = null
                pb.layoutPinConfirm.error = null
                when {
                    !OwnerPin.isValidPin(first) ->
                        pb.layoutPin.setError("PIN harus ${OwnerPin.MIN_LENGTH}–${OwnerPin.MAX_LENGTH} angka.")
                    OwnerPin.isWeak(first) ->
                        pb.layoutPin.setError("PIN terlalu mudah ditebak (misalnya 1234 atau 1111). Pilih angka lain.")
                    first != second -> {
                        pb.layoutPinConfirm.error = "PIN tidak sama. Ketik ulang."
                        pb.inputPinConfirm.setText("")
                    }
                    else -> {
                        val code = try {
                            ownerPin.setPin(first)
                        } catch (e: Exception) {
                            showError("PIN gagal disimpan: ${e.message}")
                            return@pinDialog
                        }
                        dialog.dismiss()
                        updatePinStatus()
                        telegramNotice("🔑", if (changing) "PIN pemilik diganti" else "PIN pemilik dibuat", "")
                        showRecoveryCode(code) {
                            toast("PIN pemilik tersimpan")
                            onDone()
                        }
                    }
                }
            }
        )
    }

    /** Kode pemulihan hanya ditampilkan sekali, setelah PIN dibuat. */
    private fun showRecoveryCode(code: String, onClose: () -> Unit) {
        val pad = dp(24)
        val codeView = TextView(this).apply {
            text = code
            typeface = Typeface.MONOSPACE
            textSize = 30f
            gravity = Gravity.CENTER
            setTextIsSelectable(true)
            setPadding(pad, dp(16), pad, dp(8))
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Catat kode pemulihan")
            .setMessage(
                "Kode ini dipakai jika Anda lupa PIN. Tulis di kertas dan simpan di tempat aman, " +
                    "jangan diberitahukan ke karyawan.\n\nKode hanya ditampilkan sekali ini."
            )
            .setView(codeView)
            .setCancelable(false)
            .setPositiveButton("Sudah saya catat") { _, _ -> onClose() }
            .show()
    }

    /** Tombol "Buat PIN" / "Ganti PIN" di tab Riwayat. */
    private fun manageOwnerPin() {
        if (!ownerPin.isSet) {
            showCreatePin(changing = false) {}
        } else {
            showPinEntry("Masukkan PIN lama untuk mengganti PIN.", onGranted = {
                showCreatePin(changing = true) {}
            }, onRecovered = {})
        }
    }

    private fun showSecuritySettings() {
        if (!ownerPin.isSet) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keamanan KasIm")
                .setMessage("Buat PIN pemilik terlebih dahulu. PIN akan menjadi cadangan jika fingerprint gagal atau tidak tersedia.")
                .setPositiveButton("Buat PIN") { _, _ -> showCreatePin(changing = false) { showSecuritySettingsDialog() } }
                .setNegativeButton("Batal", null)
                .showWithTopClose()
            return
        }
        requireOwnerPin("Masukkan PIN atau gunakan fingerprint untuk mengubah pengaturan keamanan.") {
            showSecuritySettingsDialog()
        }
    }

    private fun showSecuritySettingsDialog() {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
        val note = TextView(this).apply {
            text = "Gunakan sidik jari untuk membuka menu terkunci dan mengonfirmasi tindakan penting yang Anda kunci. PIN pemilik tetap tersedia sebagai cadangan."
            textSize = 13f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_secondary))
            setPadding(0, 0, 0, dp(12))
        }
        panel.addView(note)
        val biometricSwitch = com.google.android.material.materialswitch.MaterialSwitch(this).apply {
            text = "Gunakan fingerprint"
            textSize = 15f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            isChecked = securitySettings.biometricEnabled
        }
        panel.addView(biometricSwitch)
        val appLockSwitch = com.google.android.material.materialswitch.MaterialSwitch(this).apply {
            text = "Kunci aplikasi saat dibuka kembali"
            textSize = 15f
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
            isChecked = securitySettings.lockAppOnReturn
            isEnabled = securitySettings.biometricEnabled
        }
        panel.addView(appLockSwitch)
        val selectedCount = lockedItemCount()
        val choose = com.google.android.material.button.MaterialButton(this).apply {
            text = "Pilih menu yang dikunci ($selectedCount)"
            isAllCaps = false
            setOnClickListener {
                showLockedMenuPicker {
                    text = "Pilih menu yang dikunci (${lockedItemCount()})"
                }
            }
        }
        panel.addView(choose, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        biometricSwitch.setOnCheckedChangeListener { _, checked ->
            if (checked) {
                val can = BiometricManager.from(this).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                if (can != BiometricManager.BIOMETRIC_SUCCESS) {
                    biometricSwitch.isChecked = false
                    toast("Fingerprint belum tersedia. Daftarkan sidik jari di pengaturan keamanan HP.")
                    return@setOnCheckedChangeListener
                }
            }
            securitySettings.biometricEnabled = checked
            appLockSwitch.isEnabled = checked
            if (checked && !securitySettings.lockAppOnReturn) {
                // Pilihan B: saat fingerprint diaktifkan, kunci aplikasi juga aktif secara default.
                appLockSwitch.isChecked = true
                securitySettings.lockAppOnReturn = true
                appSecurityUnlocked = false
            } else if (!checked) {
                appLockSwitch.isChecked = false
                securitySettings.lockAppOnReturn = false
            }
            updateSecurityStatus()
        }
        appLockSwitch.setOnCheckedChangeListener { _, checked ->
            securitySettings.lockAppOnReturn = checked
            if (checked) appSecurityUnlocked = false
            updateSecurityStatus()
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Keamanan & Kunci Menu")
            .setView(panel)
            .setPositiveButton("Selesai", null)
            .showWithTopClose()
    }

    /** Menu yang bisa dikunci dengan PIN (kunci: nama fitur, judul). Tidak terkunci kecuali dicentang pemilik. */
    private val lockMenuFeatures = listOf(
        "stockcheck" to "Cek Stok Toko",
        "lostitems" to "Barang Hilang",
        "loyalty" to "Poin & Diskon",
        "activity_log" to "Catatan Aktivitas",
        "telegram_settings" to "Pengaturan Telegram",
        "cashier_mgmt" to "Manajemen Kasir",
        "archive" to "Arsip & hapus riwayat",
        "backup" to "Backup & pulihkan data"
    )

    /** Tindakan penting yang bisa meminta PIN/fingerprint. Tidak terkunci kecuali dicentang pemilik. */
    private val lockActionFeatures = listOf(
        "store_profile" to "Ubah nama & logo toko",
        "cash_float" to "Ubah modal kas",
        "manual_discount" to "Diskon manual saat transaksi",
        "delete_product" to "Hapus produk",
        "customer_data" to "Ubah / hapus data pelanggan",
        "delete_records" to "Hapus catatan hutang lunas, retur & barang hilang",
        "edit_cost" to "Ubah modal penjualan",
        "delete_history" to "Hapus riwayat penjualan",
        "edit_sale" to "Ubah transaksi yang sudah tersimpan"
    )

    /** Halaman yang pengunciannya diatur lewat daftar halaman (bukan PIN bawaan). */
    private fun lockablePages(): List<Page> =
        Page.values().filter { it != Page.STOCKCHECK && it != Page.LOSTITEMS && it != Page.LOYALTY }

    /** Jumlah menu/tindakan yang sedang terkunci. */
    private fun lockedItemCount(): Int {
        val pages = securitySettings.lockedPages().count { name -> lockablePages().any { it.name == name } }
        val features = (lockMenuFeatures + lockActionFeatures).count { securitySettings.isFeatureLocked(it.first) }
        return pages + features
    }

    private class LockChoice(val box: CheckBox, val isPage: Boolean, val id: String)

    private fun showLockedMenuPicker(onSaved: () -> Unit = {}) {
        val pages = lockablePages()
        val lockedPages = securitySettings.lockedPages()
        val choices = mutableListOf<LockChoice>()
        val primary = ContextCompat.getColor(this, R.color.text_primary)
        val secondary = ContextCompat.getColor(this, R.color.text_secondary)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(4), dp(20), dp(8))
        }
        fun note(text: String) = panel.addView(TextView(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(secondary)
            setPadding(0, 0, 0, dp(6))
        })
        fun header(text: String) = panel.addView(TextView(this).apply {
            this.text = text
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(this@MainActivity, R.color.brand))
            setPadding(0, dp(14), 0, dp(2))
        })
        fun row(title: String, isPage: Boolean, id: String, locked: Boolean) {
            val cb = com.google.android.material.checkbox.MaterialCheckBox(this).apply {
                text = title
                textSize = 15f
                setTextColor(primary)
                isChecked = locked
            }
            choices += LockChoice(cb, isPage, id)
            panel.addView(cb, LinearLayout.LayoutParams(-1, -2))
        }

        note("Secara bawaan tidak ada yang dikunci. Centang menu atau tindakan yang ingin dikunci (minta fingerprint/PIN); yang tidak dicentang bisa dibuka langsung tanpa PIN.")

        // Pilihan cepat
        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun preset(label: String, rule: (LockChoice) -> Boolean) {
            presets.addView(com.google.android.material.button.MaterialButton(
                this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = label
                isAllCaps = false
                textSize = 12f
                maxLines = 2
                insetTop = 0; insetBottom = 0
                setPadding(dp(4), 0, dp(4), 0)
                setOnClickListener { choices.forEach { it.box.isChecked = rule(it) } }
            }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { marginEnd = dp(4) })
        }
        val recommendedLocked = setOf(
            "loyalty", "activity_log", "telegram_settings", "cashier_mgmt", "archive", "backup"
        ) + lockActionFeatures.map { it.first }
        preset("Kunci semua") { !(it.isPage && it.id == Page.RECEIPT.name) }
        preset("Rekomendasi") { !it.isPage && it.id in recommendedLocked }
        preset("Tanpa kunci") { false }
        panel.addView(presets, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        note("Rekomendasi: halaman dibuka bebas, PIN hanya untuk pengaturan penting dan tindakan hapus/ubah data.")

        header("Halaman / menu")
        pages.forEach { row(pageTitle(it), true, it.name, it.name in lockedPages) }
        header("Menu yang bisa dikunci PIN")
        lockMenuFeatures.forEach { (key, title) -> row(title, false, key, securitySettings.isFeatureLocked(key)) }
        header("Tindakan penting")
        lockActionFeatures.forEach { (key, title) -> row(title, false, key, securitySettings.isFeatureLocked(key)) }

        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih menu yang dikunci")
            .setView(ScrollView(this).apply { addView(panel) })
            .setPositiveButton("Simpan pilihan") { _, _ ->
                securitySettings.setLockedPages(choices.filter { it.isPage && it.box.isChecked }.map { it.id }.toSet())
                securitySettings.setLockedFeatures(choices.filter { !it.isPage && it.box.isChecked }.map { it.id }.toSet())
                updateSecurityStatus()
                onSaved()
                toast("Pilihan kunci menu disimpan.")
            }
            .showWithTopClose()
    }

    private fun updateSecurityStatus() {
        if (!::securitySettings.isInitialized) return
        val count = lockedItemCount()
        binding.sectionMore.txtMoreSecurity.text = buildString {
            append(if (securitySettings.biometricEnabled) "Fingerprint aktif" else "Fingerprint nonaktif")
            append(" · $count menu dikunci")
            if (securitySettings.lockAppOnReturn) append(" · kunci aplikasi aktif")
        }
    }

    private fun updatePinStatus() {
        if (ownerPin.isSet) {
            binding.sectionMore.txtMorePin.text = "Aktif · pilih menu terkunci di Keamanan & Kunci Menu"
        } else {
            binding.sectionMore.txtMorePin.text = "Belum dibuat · ketuk untuk membuat"
        }
    }

    private fun printRecap() {
        val list = historyShown
        if (list.isEmpty()) {
            toast("Tidak ada penjualan pada periode ini.")
            return
        }
        saveReceiptSettings()
        val currentPaper = paper
        val tz = TimeZone.getDefault()
        val days = SalesRecap.byDay(list, tz)
        val dayLabel = SimpleDateFormat("EEE dd/MM/yy", localeId)
        val lines = RecapFormatter.format(
            storeName = prefs.storeName,
            periodLabel = periodLabel(currentPeriod()),
            recap = SalesRecap.summarize(list),
            top = SalesRecap.topProducts(list, 10),
            days = if (days.size <= 31) days else emptyList(),  // terlalu panjang untuk dicetak per hari
            dayLabel = { dayLabel.format(Date(it)) },
            printedAt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date()),
            cols = currentPaper.columns
        )
        printJob("Rekap") { PrintJobs.receipt(lines, null, null, currentPaper) }
    }

    // ---------- Halaman Cetak Teks ----------

    private fun setupText() {
        val t = binding.sectionText
        t.btnPrintText.setOnClickListener {
            val text = t.inputFreeText.text?.toString().orEmpty()
            if (text.isBlank()) {
                toast("Ketik teks terlebih dahulu.")
                return@setOnClickListener
            }
            val align = when (t.toggleAlign.checkedButtonId) {
                R.id.btnAlignCenter -> Align.CENTER
                R.id.btnAlignRight -> Align.RIGHT
                else -> Align.LEFT
            }
            val size = when (t.toggleSize.checkedButtonId) {
                R.id.btnSizeTall -> TextSize.TALL
                R.id.btnSizeLarge -> TextSize.LARGE
                else -> TextSize.NORMAL
            }
            val bold = t.checkBold.isChecked
            val currentPaper = paper
            printJob("Teks") { PrintJobs.text(text, align, size, bold, currentPaper) }
        }
    }

    // ---------- Halaman Cetak Gambar ----------

    private fun setupImage() {
        val g = binding.sectionImage
        g.btnPickImage.setOnClickListener {
            try {
                pickImageLauncher.launch("image/*")
            } catch (e: ActivityNotFoundException) {
                toast("Tidak ada aplikasi galeri.")
            }
        }
        g.sliderImageWidth.addOnChangeListener { _, value, _ ->
            g.txtImageWidth.text = "Lebar: ${value.toInt()}%"
            updateImagePreview()
        }
        g.sliderBrightness.addOnChangeListener { _, value, _ ->
            g.txtBrightness.text = "Kecerahan: ${value.toInt()}"
            updateImagePreview()
        }
        g.switchDither.setOnCheckedChangeListener { _, _ -> updateImagePreview() }
        g.switchImageCompat.isChecked = prefs.imageCompat
        g.switchImageCompat.setOnCheckedChangeListener { _, checked -> prefs.imageCompat = checked }

        g.btnPrintImage.setOnClickListener {
            val img = processedImage
            if (img == null) {
                toast("Pilih gambar terlebih dahulu.")
                return@setOnClickListener
            }
            val currentPaper = paper
            val compat = g.switchImageCompat.isChecked
            printJob("Gambar") { PrintJobs.image(img, currentPaper, compat) }
        }

        g.btnSaveLogo.setOnClickListener {
            val img = processedImage
            if (img == null) {
                toast("Pilih gambar terlebih dahulu.")
                return@setOnClickListener
            }
            try {
                ImageUtils.saveLogo(this, img)
                logo = img
                binding.sectionReceipt.checkPrintLogo.isChecked = true
                updateLogoInfo()
                toast("Logo disimpan. Logo akan tercetak di atas struk.")
            } catch (e: Exception) {
                showError("Gagal menyimpan logo.")
            }
        }
    }

    private fun onImagePicked(uri: Uri) {
        lifecycleScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                try {
                    ImageUtils.loadBitmap(this@MainActivity, uri)
                } catch (e: Exception) {
                    null
                } catch (e: OutOfMemoryError) {
                    null
                }
            }
            if (bmp == null) {
                showError("Gambar tidak bisa dibuka. Coba gambar lain (JPG/PNG).")
                return@launch
            }
            sourceBitmap = bmp
            updateImagePreview()
        }
    }

    private fun updateImagePreview() {
        val src = sourceBitmap ?: return
        val g = binding.sectionImage
        val percent = g.sliderImageWidth.value.toInt()
        val brightness = g.sliderBrightness.value.toInt()
        val dither = g.switchDither.isChecked
        // Lebar dibulatkan ke kelipatan 8 titik (1 byte) agar rapi di printer.
        val width = (paper.dots * percent / 100 / 8 * 8).coerceAtLeast(8)

        imageJob?.cancel()
        imageJob = lifecycleScope.launch {
            val mono = withContext(Dispatchers.Default) { ImageUtils.toMono(src, width, dither, brightness) }
            processedImage = mono
            ImageUtils.show(g.imgPreview, mono)
            g.imgPreview.isVisible = true
            g.txtImageHint.isVisible = false
        }
    }

    // ---------- Tab QR / Barcode ----------

    private fun setupCode() {
        val c = binding.sectionCode
        c.toggleCodeType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            c.txtCodeHint.text = when (checkedId) {
                R.id.btnTypeCode128 -> "Barcode (Code 128) untuk kode barang: huruf dan angka, sebaiknya pendek."
                R.id.btnTypeEan13 -> "EAN-13 untuk barcode produk retail: isi 12 atau 13 digit angka."
                else -> "QR code bisa berisi link, teks, atau nomor WhatsApp."
            }
            c.imgCodePreview.isVisible = false
        }
        c.sliderCodeSize.addOnChangeListener { _, value, _ ->
            c.txtCodeSize.text = "Ukuran: ${value.toInt()}%"
        }
        c.btnPreviewCode.setOnClickListener {
            val img = buildCodeImage() ?: return@setOnClickListener
            val copies = c.inputCodeCopies.text?.toString()?.trim()?.toIntOrNull()?.coerceIn(1, 200) ?: 1
            val columns = if (c.toggleCodeColumns.checkedButtonId == R.id.btnCodeTwoColumns) 2 else 1
            val preview = PrintJobs.codeCopiesPreview(img, paper, copies.coerceAtMost(12), columns)
            ImageUtils.show(c.imgCodePreview, preview)
            c.imgCodePreview.isVisible = true
        }
        c.btnPrintCode.setOnClickListener {
            val img = buildCodeImage() ?: return@setOnClickListener
            val copiesText = c.inputCodeCopies.text?.toString()?.trim().orEmpty()
            val copies = copiesText.toIntOrNull()
            if (copies == null || copies !in 1..200) {
                c.inputCodeCopies.error = "Masukkan jumlah 1 sampai 200."
                return@setOnClickListener
            }
            c.inputCodeCopies.error = null
            val columns = if (c.toggleCodeColumns.checkedButtonId == R.id.btnCodeTwoColumns) 2 else 1
            val caption = if (c.checkCodeText.isChecked) c.inputCodeContent.text?.toString() else null
            val currentPaper = paper
            val preview = PrintJobs.codeCopiesPreview(img, currentPaper, copies.coerceAtMost(12), columns)
            ImageUtils.show(c.imgCodePreview, preview)
            c.imgCodePreview.isVisible = true
            printJob("$copies salinan kode (${columns} kolom)") {
                PrintJobs.codeCopies(img, caption, currentPaper, copies, columns)
            }
        }
    }

    private fun buildCodeImage(): MonoImage? {
        val c = binding.sectionCode
        val type = when (c.toggleCodeType.checkedButtonId) {
            R.id.btnTypeCode128 -> CodeType.CODE128
            R.id.btnTypeEan13 -> CodeType.EAN13
            else -> CodeType.QR
        }
        val content = c.inputCodeContent.text?.toString().orEmpty()
        return try {
            CodeGenerator.generate(type, content, paper, c.sliderCodeSize.value.toInt())
        } catch (e: IllegalArgumentException) {
            showError(e.message ?: "Isi kode tidak valid.")
            null
        }
    }

    // ---------- Tab Chrome (layanan cetak Android) ----------

    // ---------- Upload dokumen PDF / TXT ----------

    private fun setupDocument() {
        binding.sectionDocument.btnPickDocument.setOnClickListener {
            pickDocumentLauncher.launch(arrayOf("application/pdf", "text/plain"))
        }
    }

    private fun onDocumentPicked(uri: Uri) {
        val mime = contentResolver.getType(uri).orEmpty().lowercase(Locale.ROOT)
        val name = queryDocumentName(uri)
        binding.sectionDocument.txtDocumentInfo.text = "Dokumen dipilih: $name"
        if (mime == "text/plain" || name.endsWith(".txt", true)) {
            val content = runCatching {
                contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            if (content.isNullOrBlank()) {
                showError("File TXT kosong atau tidak dapat dibaca.")
                return
            }
            if (content.length > 200_000) {
                showError("File TXT terlalu besar. Maksimal 200 KB agar dapat diproses dengan lancar.")
                return
            }
            binding.sectionText.inputFreeText.setText(content)
            openPage(Page.TEXT)
            toast("Isi TXT dimuat ke halaman Cetak Teks. Periksa lalu tekan Cetak Teks.")
        } else if (mime == "application/pdf" || name.endsWith(".pdf", true)) {
            printPdfDocument(uri, name)
        } else {
            showError("Format tidak didukung. Pilih file PDF atau TXT.")
        }
    }


    /**
     * Kirim PDF asli ke Android Print Framework. Dengan demikian pengguna dapat memilih
     * layanan printer yang aktif (termasuk layanan printer thermal KasPin) tanpa membuka
     * aplikasi pembaca PDF eksternal terlebih dahulu.
     */
    private fun printPdfDocument(uri: Uri, displayName: String) {
        val printManager = getSystemService(Context.PRINT_SERVICE) as? android.print.PrintManager
        if (printManager == null) {
            showError("Layanan cetak Android tidak tersedia di HP ini.")
            return
        }

        val adapter = object : android.print.PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: android.print.PrintAttributes?,
                newAttributes: android.print.PrintAttributes?,
                cancellationSignal: android.os.CancellationSignal,
                callback: LayoutResultCallback,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal.isCanceled) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = android.print.PrintDocumentInfo.Builder(displayName)
                    .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(android.print.PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out android.print.PageRange>,
                destination: android.os.ParcelFileDescriptor,
                cancellationSignal: android.os.CancellationSignal,
                callback: WriteResultCallback
            ) {
                Thread {
                    try {
                        contentResolver.openInputStream(uri).use { input ->
                            requireNotNull(input) { "File PDF tidak dapat dibaca." }
                            android.os.ParcelFileDescriptor.AutoCloseOutputStream(
                                android.os.ParcelFileDescriptor.dup(destination.fileDescriptor)
                            ).use { output ->
                                val buffer = ByteArray(16 * 1024)
                                while (true) {
                                    if (cancellationSignal.isCanceled) {
                                        callback.onWriteCancelled()
                                        return@Thread
                                    }
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    output.write(buffer, 0, count)
                                }
                                output.flush()
                            }
                        }
                        callback.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                    } catch (error: Exception) {
                        callback.onWriteFailed(error.message ?: "Gagal membaca file PDF.")
                    }
                }.start()
            }
        }

        try {
            printManager.print(
                "KasPin - $displayName",
                adapter,
                android.print.PrintAttributes.Builder()
                    .setColorMode(android.print.PrintAttributes.COLOR_MODE_MONOCHROME)
                    .build()
            )
        } catch (error: Exception) {
            showError("Tidak dapat membuka layanan cetak: ${error.message}")
        }
    }

    private fun queryDocumentName(uri: Uri): String {
        var name = "Dokumen"
        val cursor: Cursor? = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) name = it.getString(index) ?: name
            }
        }
        return name
    }

    private fun setupChrome() {
        val ch = binding.sectionChrome
        ch.switchAutoCrop.isChecked = prefs.chromeAutoCrop
        ch.switchChromeDither.isChecked = prefs.chromeDither
        ch.switchAutoCrop.setOnCheckedChangeListener { _, checked -> prefs.chromeAutoCrop = checked }
        ch.switchChromeDither.setOnCheckedChangeListener { _, checked -> prefs.chromeDither = checked }

        ch.btnOpenPrintSettings.setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_PRINT_SETTINGS))
            } catch (e: ActivityNotFoundException) {
                toast("Buka Pengaturan > Koneksi > Pencetakan secara manual.")
            }
        }
        ch.btnTestSystemPrint.setOnClickListener {
            if (selectedDevice() == null) {
                toast("Pilih printer di bagian atas terlebih dahulu.")
                return@setOnClickListener
            }
            testSystemPrint()
        }
        updateChromeInfo()
    }

    private fun updateChromeInfo() {
        val device = selectedDevice()
        binding.sectionChrome.txtChromePrinter.text = if (device == null) {
            "Printer: belum dipilih"
        } else {
            "Printer: ${BluetoothUtils.displayName(device)}"
        }
    }

    /** Membuka menu Cetak Android dengan halaman contoh, persis seperti mencetak dari Chrome. */
    private fun testSystemPrint() {
        val webView = try {
            WebView(this)
        } catch (e: Exception) {
            showError("Komponen Android System WebView tidak tersedia. Perbarui lewat Play Store, lalu coba lagi.")
            return
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val manager = getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val jobName = "Tes KasIm Kasir Pintar"
                manager.print(jobName, view.createPrintDocumentAdapter(jobName), null)
            }
        }
        webView.loadDataWithBaseURL(null, testHtml(), "text/html", "UTF-8", null)
        printWebView = webView
    }

    private fun testHtml(): String {
        val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date())
        return """
            <html><head><meta charset="utf-8"><style>
            @page { margin: 0; }
            body { font-family: sans-serif; font-size: 13px; margin: 0; padding: 6px; color: #000; }
            h1 { font-size: 20px; text-align: center; margin: 4px 0; }
            p { margin: 4px 0; }
            .c { text-align: center; }
            table { width: 100%; border-collapse: collapse; }
            td.r { text-align: right; }
            hr { border: 0; border-top: 1px dashed #000; }
            </style></head><body>
            <h1>TES CHROME</h1>
            <p class="c">Dicetak lewat menu Cetak Android</p>
            <hr>
            <table>
            <tr><td>Kopi Susu x2</td><td class="r">36.000</td></tr>
            <tr><td>Roti Bakar x1</td><td class="r">22.000</td></tr>
            <tr><td><b>TOTAL</b></td><td class="r"><b>58.000</b></td></tr>
            </table>
            <hr>
            <p class="c">$now</p>
            <p class="c">Jika tulisan ini tercetak rapi, printer siap dipakai dari Chrome.</p>
            </body></html>
        """.trimIndent()
    }

    // ---------- Bantuan ----------

    private fun parseNumber(text: String?): Long? =
        text?.filter { it.isDigit() }?.takeIf { it.isNotEmpty() }?.take(15)?.toLongOrNull()

    private fun toast(message: String) {
        Motion.banner(this, message) // notifikasi meluncur dari atas
    }

    private fun showError(message: String) {
        if (isFinishing) return
        MaterialAlertDialogBuilder(this)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        // Tombol tengah menu bawah (Transaksi): ubah di sini bila ingin lebih besar / kecil.

        /** Tangkapan layar sementara untuk transisi halus saat berganti mode siang/malam. */
        private var themeSwitchSnapshot: Bitmap? = null

        /**
         * Data yang sudah dimuat Activity lama, dibawa ke Activity baru saat berganti siang/malam
         * agar tidak membaca ulang berkas dan mengurai JSON di thread utama (penyebab jeda).
         */
        private class ThemeCarry(
            val products: List<Product>,
            val customers: List<Customer>,
            val debts: List<Debt>,
            val loyalty: LoyaltySettings,
        )
        private var themeCarry: ThemeCarry? = null

        private const val STATE_PAGES = "pages"
        private const val RECENT_ROWS = 3
        private const val MAX_SALE_ROWS = 300
        private const val MAX_PRODUCT_ROWS = 300
        private const val MAX_CUSTOMER_ROWS = 300
    }
}
