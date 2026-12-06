package com.printerstruk.app

import android.content.Context
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Ikon 3D untuk tombol yang dibuat lewat kode (bukan XML) dan untuk tombol dialog.
 * Ikon dipilih dari tulisan pada tombol agar selalu sesuai fungsinya.
 */
object ButtonIcons {

    /** Pasang ikon 3D berwarna di sisi kiri teks tombol (tanpa tint, supaya warna asli tampil). */
    fun setIcon(view: TextView, res: Int, sizeDp: Int = 22, gapDp: Int = 8) {
        val density = view.context.resources.displayMetrics.density
        val px = (sizeDp * density).toInt()
        val gap = (gapDp * density).toInt()
        if (view is MaterialButton) {
            view.setIconTint(null)
            view.icon = ContextCompat.getDrawable(view.context, res)
            view.iconSize = px
            view.iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
            view.iconPadding = gap
        } else {
            val d = ContextCompat.getDrawable(view.context, res)?.mutate() ?: return
            d.setBounds(0, 0, px, px)
            view.setCompoundDrawablesRelative(d, null, null, null)
            view.compoundDrawablePadding = gap
        }
    }

    /** Pilih ikon berdasarkan tulisan tombol; null bila tidak ada ikon yang cocok. */
    fun iconFor(label: CharSequence?): Int? {
        val t = label?.toString()?.trim()?.lowercase() ?: return null
        if (t.isEmpty()) return null
        return when {
            t.contains("batal") || t.contains("tutup") || t.contains("nanti") || t.contains("jangan") -> R.drawable.btn3d_close
            t.contains("lewati") -> R.drawable.btn3d_chevron_right
            t.contains("hapus") -> R.drawable.btn3d_trash
            Regex("\\bpin\\b").containsMatchIn(t) -> R.drawable.btn3d_lock
            t.contains("cetak") -> R.drawable.btn3d_print
            t.contains("simpan") -> R.drawable.btn3d_save
            t.contains("download") -> R.drawable.btn3d_download
            t.contains("upload") || t.contains("restore") || t.contains("pulihkan") -> R.drawable.btn3d_upload
            t.contains("tandai cocok") || t.contains("batalkan centang") -> R.drawable.btn3d_check
            t.contains("scan") -> R.drawable.btn3d_scan
            t.contains("pilih produk") -> R.drawable.btn3d_box
            t.contains("pelanggan") -> R.drawable.btn3d_user_add
            t.contains("daftarkan") -> R.drawable.btn3d_box_add
            t.contains("tambah") || t.contains("mulai") -> R.drawable.btn3d_plus
            t.contains("cari") -> R.drawable.btn3d_search
            t.contains("ubah") -> R.drawable.btn3d_edit
            t.contains("isi modal") || t.contains("catat") || t.contains("angsuran") -> R.drawable.btn3d_wallet
            t.contains("kirim") -> R.drawable.btn3d_send
            t.contains("buka") -> R.drawable.btn3d_chevron_right
            t == "ok" || t.contains("selesai") || t.contains("lunasi") || t.contains("pakai") || t.contains("tetap") -> R.drawable.btn3d_check
            else -> null
        }
    }

    /** Beri ikon pada tombol Positif / Negatif / Netral sebuah dialog. */
    fun decorateDialog(dialog: AlertDialog) {
        val which = intArrayOf(AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL)
        for (w in which) {
            val b = dialog.getButton(w) ?: continue
            val res = iconFor(b.text) ?: continue
            setIcon(b, res, 20, 6)
        }
    }
}

/**
 * Pembuat dialog yang otomatis memberi ikon 3D pada tombol-tombolnya.
 * Di MainActivity dipakai lewat `import ... IconAlertDialogBuilder as MaterialAlertDialogBuilder`.
 */
class IconAlertDialogBuilder : MaterialAlertDialogBuilder {
    constructor(context: Context) : super(context)
    constructor(context: Context, overrideThemeResId: Int) : super(context, overrideThemeResId)

    override fun create(): AlertDialog {
        val dialog = super.create()
        dialog.setOnShowListener { ButtonIcons.decorateDialog(dialog) }
        return dialog
    }
}
