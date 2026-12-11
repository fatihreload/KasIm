package com.printerstruk.app.product

import kotlin.math.max
import kotlin.math.min

/**
 * Mencocokkan tulisan yang terbaca dari foto kemasan (OCR) dengan daftar produk.
 * Tahan salah baca kecil (mis. "Teajus" terbaca "Teajvs") dan tulisan yang menyatu/terpisah
 * ("Teh Jus" vs "Tehjus"). Hasilnya hanya kandidat: kasir tetap yang memilih.
 */
object ProductTextMatch {

    data class Candidate(val product: Product, val score: Double)

    private const val MIN_SCORE = 0.5
    private const val MAX_RESULTS = 5

    fun find(products: List<Product>, ocrText: String): List<Candidate> {
        if (ocrText.isBlank() || products.isEmpty()) return emptyList()
        val tokens = tokenize(ocrText)
        val pieces = buildSet {
            addAll(tokens)
            for (i in 0 until tokens.size - 1) {
                add(tokens[i] + tokens[i + 1])
                if (i + 2 < tokens.size) add(tokens[i] + tokens[i + 1] + tokens[i + 2])
            }
        }.filter { it.length in 2..24 }
        val digitRuns = Regex("\\d{8,14}").findAll(ocrText.filter { it.isDigit() || it.isWhitespace() }.replace(Regex("\\s+"), " "))
            .map { it.value }.toList()

        return products.mapNotNull { p ->
            var score = scoreName(p.name, pieces)
            if (p.barcode.isNotEmpty() && digitRuns.any { ProductList.sameBarcode(p.barcode, it) }) score = 1.5
            if (score >= MIN_SCORE) Candidate(p, score) else null
        }.sortedWith(compareByDescending<Candidate> { it.score }.thenBy { it.product.name.lowercase() })
            .take(MAX_RESULTS)
    }

    private fun scoreName(name: String, pieces: List<String>): Double {
        val nameTokens = tokenize(name).filter { it.length >= 2 }
        if (nameTokens.isEmpty()) return 0.0
        val joined = nameTokens.joinToString("")
        // Seluruh nama (tanpa spasi) ada di kemasan -> cocok penuh.
        if (joined.length >= 5 && pieces.any { similar(it, joined) }) return 1.0
        val total = nameTokens.sumOf { it.length }.toDouble()
        val matched = nameTokens.filter { t -> pieces.any { similar(it, t) } }.sumOf { it.length }.toDouble()
        // Satu kata pendek yang cocok saja tidak cukup meyakinkan.
        if (matched < 3.0) return 0.0
        return matched / total
    }

    private fun similar(piece: String, token: String): Boolean {
        if (piece == token) return true
        if (token.length < 4) return false
        if (token.length >= 5 && piece.length > token.length && piece.contains(token)) return true
        val tol = when {
            token.length >= 8 -> 2
            token.length >= 5 -> 1
            else -> 0
        }
        if (tol == 0 || kotlin.math.abs(piece.length - token.length) > tol) return false
        return levenshtein(piece, token) <= tol
    }

    private fun tokenize(text: String): List<String> =
        text.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim().split(' ').filter { it.isNotEmpty() }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        var prev = IntArray(b.length + 1) { it }
        var cur = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = min(min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            val t = prev; prev = cur; cur = t
        }
        return max(prev[b.length], 0)
    }
}
