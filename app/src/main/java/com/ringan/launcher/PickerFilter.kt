package com.ringan.launcher

/**
 * Aturan daftar pemilih aplikasi:
 * - aplikasi yang sudah ada di koleksi tujuan tidak ditampilkan lagi,
 * - lalu disaring dengan kata kunci pencarian (huruf besar/kecil diabaikan).
 */
object PickerFilter {

    fun apply(all: List<AppEntry>, query: String, exclude: Set<String>): List<AppEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all.filter { it.pkg !in exclude }
        return all.filter { it.pkg !in exclude && it.labelLower.contains(q) }
    }
}
