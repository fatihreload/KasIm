package com.printerstruk.app.activation

import android.content.Context
import android.provider.Settings
import android.util.Base64
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

object LicenseManager {
    private const val PREFS = "kasir_pintar_license"
    private const val KEY_ACTIVATED = "activated_license"
    private const val KEY_TRIAL_STARTED_AT = "trial_started_at"
    private const val KEY_TRIAL_LAST_SEEN = "trial_last_seen"
    // Tahap pengujian awal: 5 menit. Nanti dapat diganti menjadi 3 hari.
    const val TRIAL_DURATION_MS = 5L * 60L * 1000L
    private const val PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAuLbjFWWWZBgPx+5+NsM06Ut4DLu7rRcsYQr7YwElwKuUbCcZK/AKoDDCpy5D/hTGgq0jZTOZeWJfLkmhCIJtEupGXR6LbRsRZx9cCd8ZBTqybw3W3wGtO1Pi1u1jAgUMnjFNThZeZqqT96b3smXH7t/1cXZOGwaiHMZ3DWeOfkagoqv1laLZsrIrEMhr+1oJczXRPGSxT8Jc6HQkaKRvlJZ2OoiWIHCo2FgzMejh2UJaZ7iekjEz7dy2eO/9I7Zzjt/Z1hKidINlpn75w6rkXS464hNEeZSa2gatHnT3/pNhELS3KrbsOsvDSUfLDb1bBSzHZXjkUeXEyYjL2qBR9QIDAQAB"

    fun deviceId(context: Context): String {
        val raw = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
        return raw.uppercase().chunked(4).joinToString("-")
    }

    fun isActivated(context: Context): Boolean {
        val stored = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ACTIVATED, null) ?: return false
        return verify(stored, deviceId(context))
    }

    /** Trial hanya dapat dimulai satu kali dan tidak di-reset saat aplikasi dibuka ulang. */
    fun startTrial(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (isActivated(context)) return true
        if (prefs.getLong(KEY_TRIAL_STARTED_AT, 0L) > 0L) return false
        val now = System.currentTimeMillis()
        return prefs.edit()
            .putLong(KEY_TRIAL_STARTED_AT, now)
            .putLong(KEY_TRIAL_LAST_SEEN, now)
            .commit()
    }

    fun hasStartedTrial(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_TRIAL_STARTED_AT, 0L) > 0L

    /** Memajukan penanda waktu saja; perubahan jam mundur tidak mengulang trial. */
    fun isTrialActive(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val startedAt = prefs.getLong(KEY_TRIAL_STARTED_AT, 0L)
        if (startedAt <= 0L) return false
        val lastSeen = prefs.getLong(KEY_TRIAL_LAST_SEEN, startedAt)
        val now = maxOf(System.currentTimeMillis(), lastSeen, startedAt)
        // Hindari menulis ke penyimpanan setiap detik; cukup per 5 detik dan saat kedaluwarsa.
        if (now - lastSeen >= 5_000L || now - startedAt >= TRIAL_DURATION_MS) {
            prefs.edit().putLong(KEY_TRIAL_LAST_SEEN, now).apply()
        }
        return now - startedAt < TRIAL_DURATION_MS
    }

    fun hasAccess(context: Context): Boolean =
        isActivated(context) || isTrialActive(context)

    fun activate(context: Context, code: String): Boolean {
        val normalized = code.trim().replace("\\s".toRegex(), "")
        if (!verify(normalized, deviceId(context))) return false
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_ACTIVATED, normalized).apply()
        return true
    }

    private fun verify(code: String, expectedDevice: String): Boolean {
        return try {
        val parts = code.split(".")
        if (parts.size != 2) return false
        val payloadBytes = Base64.decode(parts[0], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val payload = String(payloadBytes, Charsets.UTF_8)
        val fields = payload.split("|")
        if (fields.size != 3 || fields[0] != expectedDevice || fields[1] != "LIFETIME") return false
        val keyBytes = Base64.decode(PUBLIC_KEY, Base64.DEFAULT)
        val key = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(keyBytes))
        val verifier = Signature.getInstance("SHA256withRSA")
        verifier.initVerify(key)
        verifier.update(payloadBytes)
        verifier.verify(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING))
    } catch (_: Exception) {
        false
    }
}
}
