package com.printerstruk.app.product

import com.printerstruk.app.store.StoreType

import com.printerstruk.app.sales.Sale
import kotlin.math.ceil

/**
 * Saran belanja ulang untuk satu produk.
 * [perDay] = rata-rata renceng terjual per hari, [daysLeft] = perkiraan stok habis dalam berapa hari,
 * [qty] = jumlah renceng yang disarankan dibeli.
 */
data class RestockSuggestion(
    val product: Product,
    val perDay: Double,
    val daysLeft: Int,
    val qty: Int
)

/** Menghitung saran restok dari kecepatan terjual dan sisa stok (hanya produk yang stoknya dihitung). */
object RestockAdvisor {

    /** Penjualan yang dilihat: sekian hari terakhir. */
    const val WINDOW_DAYS = 14

    /** Perkiraan lama barang datang dari supplier. */
    const val LEAD_DAYS = 3

    /** Stok setelah belanja diusahakan cukup untuk sekian hari penjualan. */
    const val COVER_DAYS = 14

    private const val DAY_MS = 24L * 60 * 60 * 1000

    /** Peringatan bila stok diperkirakan habis dalam waktu sebesar ini. */
    private const val ALERT_DAYS = LEAD_DAYS + 7

    fun suggest(products: List<Product>, sales: List<Sale>, now: Long): List<RestockSuggestion> {
        val from = now - WINDOW_DAYS * DAY_MS
        val recent = sales.filter { it.time in from..now }
        if (recent.isEmpty()) return emptyList()

        // Hari yang benar-benar teramati: bila penjualan baru dimulai 4 hari lalu, bagi 4 (bukan 14).
        val firstSale = sales.minOf { it.time }
        val observedDays = ceil((now - maxOf(firstSale, from)) / DAY_MS.toDouble()).toInt().coerceIn(3, WINDOW_DAYS)

        val soldByProduct = mutableMapOf<Long, Long>()
        for (sale in recent) for (item in sale.items) {
            if (item.productId <= 0L) continue
            soldByProduct[item.productId] = (soldByProduct[item.productId] ?: 0L) +
                item.qty.toLong() * item.unitQty.coerceAtLeast(1)
        }

        return products.mapNotNull { p ->
            if (!p.trackStock) return@mapNotNull null
            val sold = soldByProduct[p.id] ?: return@mapNotNull null
            val perDay = sold.toDouble() / observedDays
            if (perDay <= 0.0) return@mapNotNull null
            val stock = p.stock.coerceAtLeast(0)
            val daysLeft = (stock / perDay).toInt()
            if (daysLeft > ALERT_DAYS && !StockOps.isLow(p)) return@mapNotNull null
            val target = ceil(perDay * (LEAD_DAYS + COVER_DAYS)).toInt()
            val qty = (target - stock).coerceAtLeast(0)
            if (qty <= 0) return@mapNotNull null
            RestockSuggestion(p, perDay, daysLeft, qty)
        }.sortedWith(compareBy<RestockSuggestion> { it.daysLeft }.thenBy { it.product.name })
    }

    /** Teks jumlah: renceng, dan setara dus/pack bila produk dijual per dus/pack. */
    fun qtyLabel(s: RestockSuggestion): String {
        val p = s.product
        val extra = when {
            !StoreType.isGrosir -> ""
            p.dusQty >= 2 && s.qty >= p.dusQty -> " (± ${ceil(s.qty / p.dusQty.toDouble()).toInt()} dus)"
            p.packQty >= 2 && s.qty >= p.packQty -> " (± ${ceil(s.qty / p.packQty.toDouble()).toInt()} pack)"
            else -> ""
        }
        return "${s.qty} ${StoreType.baseWord}$extra"
    }

    fun daysLabel(s: RestockSuggestion): String = when {
        s.product.stock <= 0 -> "stok sudah habis"
        s.daysLeft <= 0 -> "habis hari ini"
        else -> "habis ± ${s.daysLeft} hari lagi"
    }
}
