package com.printerstruk.app

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Filter
import android.widget.Filterable
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

/**
 * Adapter saran untuk AutoCompleteTextView: mencari di data toko (pelanggan, produk) dengan [search],
 * bukan sekadar awalan kata, sehingga mengetik sebagian nama saja sudah cukup.
 * [sub] = keterangan kecil di bawah nama (mis. nomor HP atau barcode).
 */
class SuggestAdapter<T : Any>(
    private val context: Context,
    private val source: () -> List<T>,
    private val search: (List<T>, String) -> List<T>,
    private val label: (T) -> String,
    private val sub: (T) -> String = { "" },
    private val limit: Int = 40
) : BaseAdapter(), Filterable {

    private var shown: List<T> = emptyList()

    override fun getCount(): Int = shown.size
    override fun getItem(position: Int): T = shown[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val item = shown[position]
        val d = context.resources.displayMetrics.density
        val row = (convertView as? LinearLayout) ?: LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((14 * d).toInt(), (8 * d).toInt(), (14 * d).toInt(), (8 * d).toInt())
            addView(TextView(context).apply {
                id = View.generateViewId(); tag = "title"; textSize = 15f
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            })
            addView(TextView(context).apply {
                tag = "sub"; textSize = 12f
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            })
        }
        row.findViewWithTag<TextView>("title").text = label(item)
        val subView = row.findViewWithTag<TextView>("sub")
        val subText = sub(item)
        subView.text = subText
        subView.visibility = if (subText.isBlank()) View.GONE else View.VISIBLE
        return row
    }

    override fun getFilter(): Filter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val found = search(source(), constraint?.toString().orEmpty()).take(limit)
            return FilterResults().apply { values = found; count = found.size }
        }

        @Suppress("UNCHECKED_CAST")
        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            shown = (results?.values as? List<T>) ?: emptyList()
            notifyDataSetChanged()
        }

        // Teks yang masuk ke kolom saat saran dipilih.
        @Suppress("UNCHECKED_CAST")
        override fun convertResultToString(resultValue: Any?): CharSequence =
            if (resultValue == null) "" else label(resultValue as T)
    }
}
