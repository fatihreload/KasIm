package com.printerstruk.app.security

import android.content.Context

/** Preferensi penguncian menu dan penggunaan biometrik; tidak menyimpan data sidik jari. */
class SecuritySettingsStore(context: Context) {
    private val sp = context.getSharedPreferences("kasim_security_settings", Context.MODE_PRIVATE)

    var biometricEnabled: Boolean
        get() = sp.getBoolean("biometric_enabled", false)
        set(value) { sp.edit().putBoolean("biometric_enabled", value).apply() }

    var lockAppOnReturn: Boolean
        get() = sp.getBoolean("lock_app_on_return", false)
        set(value) { sp.edit().putBoolean("lock_app_on_return", value).apply() }

    fun lockedPages(): Set<String> = sp.getStringSet("locked_pages", emptySet())?.toSet() ?: emptySet()

    fun setLockedPages(pages: Set<String>) {
        sp.edit().putStringSet("locked_pages", pages.toSet()).apply()
    }

    fun isLocked(pageName: String): Boolean = pageName in lockedPages()

    /**
     * Fitur yang punya verifikasi PIN (Cek stok, hapus produk, Telegram, dll.).
     * Secara bawaan TIDAK ADA yang terkunci; hanya yang sengaja dikunci pemilik di
     * Keamanan & Kunci Menu yang meminta PIN. (Kunci lama "unlocked_features" tidak dipakai lagi.)
     */
    fun lockedFeatures(): Set<String> = sp.getStringSet("locked_features", emptySet())?.toSet() ?: emptySet()

    fun setLockedFeatures(keys: Set<String>) {
        sp.edit().putStringSet("locked_features", keys.toSet()).apply()
    }

    fun isFeatureLocked(key: String): Boolean = key in lockedFeatures()
}
