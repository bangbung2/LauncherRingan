package com.ringan.launcher

import android.content.Context

/**
 * 5 slot "aplikasi utama" di bagian bawah layar utama.
 * Isi tiap slot berupa kunci item: "app:<pkg>" untuk aplikasi, "folder:<id>" untuk koleksi
 * manual ("folder:m:<id>") atau folder otomatis ("folder:a:<kategori>" / "folder:a:w:<kata>").
 * Slot kosong = "".
 */
object DockStore {

    const val SLOTS = 5
    const val APP_PREFIX = "app:"
    const val FOLDER_PREFIX = "folder:"
    private const val KEY = "dock"

    /** Ubah isi mentah (teks dipisah baris) menjadi tepat [SLOTS] slot. */
    fun parse(raw: String?): List<String> {
        val parts = (raw ?: "").split('\n')
        return List(SLOTS) { i -> clean(parts.getOrElse(i) { "" }) }
    }

    fun serialize(values: List<String>): String =
        List(SLOTS) { i -> clean(values.getOrElse(i) { "" }) }.joinToString("\n")

    private fun clean(v: String): String {
        val s = v.trim()
        return if (s == APP_PREFIX || s == FOLDER_PREFIX) "" else s
    }

    fun get(ctx: Context): List<String> =
        parse(Prefs.get(ctx).getString(KEY, null))

    fun set(ctx: Context, index: Int, value: String) {
        if (index !in 0 until SLOTS) return
        val cur = get(ctx).toMutableList()
        cur[index] = value
        Prefs.get(ctx).edit().putString(KEY, serialize(cur)).apply()
    }

    fun filledCount(ctx: Context): Int = get(ctx).count { it.isNotEmpty() }
}
