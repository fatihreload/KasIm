package com.printerstruk.app.security

import android.content.Context

/** Data PIN disimpan di SharedPreferences tersendiri (hanya hash, bukan PIN aslinya). */
class PrefsKeyValueStore(context: Context) : KeyValueStore {

    private val sp = context.getSharedPreferences("owner_pin", Context.MODE_PRIVATE)

    override fun getString(key: String): String? = sp.getString(key, null)

    override fun getLong(key: String): Long = sp.getLong(key, 0L)

    override fun write(strings: Map<String, String?>, longs: Map<String, Long>) {
        val editor = sp.edit()
        strings.forEach { (k, v) -> if (v == null) editor.remove(k) else editor.putString(k, v) }
        longs.forEach { (k, v) -> editor.putLong(k, v) }
        // commit (bukan apply): langsung tersimpan, jadi hitungan PIN salah tidak hilang
        // walaupun aplikasi ditutup paksa.
        editor.commit()
    }
}
