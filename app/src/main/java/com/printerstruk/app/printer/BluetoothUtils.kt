package com.printerstruk.app.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import java.util.Locale

/** Fungsi Bluetooth yang dipakai bersama oleh layar aplikasi dan layanan cetak. */
object BluetoothUtils {

    fun adapter(context: Context): BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun displayName(device: BluetoothDevice): String =
        try {
            device.name ?: device.address
        } catch (e: SecurityException) {
            device.address
        }

    /** Menebak apakah perangkat ini printer (dari jenis perangkat atau namanya). */
    @SuppressLint("MissingPermission")
    fun looksLikePrinter(device: BluetoothDevice): Boolean {
        val major = try {
            device.bluetoothClass?.majorDeviceClass
        } catch (e: SecurityException) {
            null
        }
        if (major == BluetoothClass.Device.Major.IMAGING) return true
        val name = displayName(device).lowercase(Locale.ROOT)
        return listOf("print", "pos", "mtp", "rpp", "pt-", "thermal", "58", "80").any { name.contains(it) }
    }

    /** Perangkat yang sudah dipasangkan, printer di urutan atas. Kosong bila tidak ada izin/Bluetooth mati. */
    @SuppressLint("MissingPermission")
    fun pairedDevices(context: Context): List<BluetoothDevice> {
        val adapter = adapter(context) ?: return emptyList()
        if (!hasPermission(context)) return emptyList()
        return try {
            if (!adapter.isEnabled) return emptyList()
            adapter.bondedDevices.orEmpty().sortedWith(
                compareByDescending<BluetoothDevice> { looksLikePrinter(it) }.thenBy { displayName(it) }
            )
        } catch (e: SecurityException) {
            emptyList()
        }
    }
}
