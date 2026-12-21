package com.printerstruk.app.activation

import android.content.ContentProvider
import android.content.ContentValues
import android.net.Uri
import android.os.Bundle

/** Membagikan kode aktivasi ke edisi KasIm lain yang ditandatangani dengan kunci yang sama. */
class LicenseProvider : ContentProvider() {
    override fun onCreate() = true
    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        val ctx = context ?: return null
        if (method != "getLicense") return null
        return Bundle().apply { putString("code", LicenseManager.storedCode(ctx)) }
    }
    override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?) = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
}
