package com.ringan.launcher

import android.content.Context
import org.json.JSONObject

/**
 * Anggota tambahan (pilihan pengguna) untuk folder otomatis hasil auto kolek.
 * Disimpan per-id folder, mis. "a:Sosial & Chat" atau "a:w:google".
 * Aplikasi yang ditambahkan ke sebuah folder otomatis otomatis dikeluarkan dari daftar
 * tambahan folder otomatis lain, supaya tidak muncul dua kali.
 */
object AutoExtraStore {

    private const val KEY = "auto_extra"

    fun all(ctx: Context): Map<String, List<String>> {
        val raw = Prefs.get(ctx).getString(KEY, null) ?: return emptyMap()
        return try {
            val o = JSONObject(raw)
            val out = LinkedHashMap<String, List<String>>()
            val keys = o.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val a = o.optJSONArray(k) ?: continue
                val list = (0 until a.length()).map { a.getString(it) }
                if (list.isNotEmpty()) out[k] = list
            }
            out
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun of(ctx: Context, folderId: String): List<String> = all(ctx)[folderId] ?: emptyList()

    /** Tambahkan [pkgs] ke folder [folderId]; anggota yang sama di folder lain dipindahkan ke sini. */
    fun add(ctx: Context, folderId: String, pkgs: List<String>): List<String> {
        val map = LinkedHashMap<String, List<String>>()
        for ((id, list) in all(ctx)) {
            val rest = if (id == folderId) list else list.filter { it !in pkgs }
            if (rest.isNotEmpty()) map[id] = rest
        }
        val cur = LinkedHashSet(map[folderId] ?: emptyList())
        cur.addAll(pkgs)
        map[folderId] = cur.toList()
        save(ctx, map)
        return map[folderId] ?: emptyList()
    }

    fun remove(ctx: Context, folderId: String, pkg: String) {
        val map = LinkedHashMap<String, List<String>>()
        for ((id, list) in all(ctx)) {
            val rest = if (id == folderId) list.filter { it != pkg } else list
            if (rest.isNotEmpty()) map[id] = rest
        }
        save(ctx, map)
    }

    fun clear(ctx: Context, folderId: String) {
        val map = LinkedHashMap(all(ctx))
        map.remove(folderId)
        save(ctx, map)
    }

    /** Buang [pkg] dari semua folder otomatis (dipakai saat aplikasi dikeluarkan dari auto kolek). */
    fun removeFromAll(ctx: Context, pkg: String) {
        val map = LinkedHashMap<String, List<String>>()
        for ((id, list) in all(ctx)) {
            val rest = list.filter { it != pkg }
            if (rest.isNotEmpty()) map[id] = rest
        }
        save(ctx, map)
    }

    private fun save(ctx: Context, map: Map<String, List<String>>) {
        val o = JSONObject()
        for ((k, v) in map) if (v.isNotEmpty()) o.put(k, org.json.JSONArray(v))
        Prefs.get(ctx).edit().putString(KEY, o.toString()).apply()
    }
}
