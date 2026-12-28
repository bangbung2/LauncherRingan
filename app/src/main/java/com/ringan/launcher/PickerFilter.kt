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

    /** Saring pencarian di dalam koleksi: cocok nama aplikasi, dan opsional nama paket. */
    fun search(all: List<AppEntry>, query: String, byPackage: Boolean = false): List<AppEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter {
            it.labelLower.contains(q) || (byPackage && it.pkg.lowercase().contains(q))
        }
    }
}
