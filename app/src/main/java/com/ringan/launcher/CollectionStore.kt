package com.ringan.launcher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Collection(val id: String, val name: String, val apps: List<String>)

/** Koleksi buatan pengguna, disimpan lokal sebagai JSON kecil di SharedPreferences. */
class CollectionStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("collections", Context.MODE_PRIVATE)

    fun all(): List<Collection> {
        val raw = prefs.getString("data", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val a = o.optJSONArray("apps") ?: JSONArray()
                val apps = (0 until a.length()).map { a.getString(it) }
                Collection(o.getString("id"), o.getString("name"), apps)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun find(id: String): Collection? = all().firstOrNull { it.id == id }

    private fun save(list: List<Collection>) {
        val arr = JSONArray()
        for (c in list) {
            val o = JSONObject()
            o.put("id", c.id)
            o.put("name", c.name)
            o.put("apps", JSONArray(c.apps))
            arr.put(o)
        }
        prefs.edit().putString("data", arr.toString()).apply()
    }

    fun create(name: String, apps: List<String>): Collection {
        val c = Collection("c_" + UUID.randomUUID().toString().take(8), name.trim(), apps.distinct())
        save(all() + c)
        return c
    }

    fun addApps(id: String, apps: List<String>) {
        save(all().map { if (it.id == id) it.copy(apps = (it.apps + apps).distinct()) else it })
    }

    fun setApps(id: String, apps: List<String>) {
        save(all().map { if (it.id == id) it.copy(apps = apps.distinct()) else it })
    }

    fun rename(id: String, name: String) {
        save(all().map { if (it.id == id) it.copy(name = name.trim()) else it })
    }

    fun delete(id: String) {
        save(all().filter { it.id != id })
    }

    fun removeApp(id: String, pkg: String) {
        save(all().map { if (it.id == id) it.copy(apps = it.apps - pkg) else it })
    }

    /** Buang beberapa paket dari semua koleksi (dipakai setelah aplikasi di-uninstall). */
    fun removeApps(pkgs: Set<String>) {
        if (pkgs.isEmpty()) return
        val cur = all()
        if (cur.none { c -> c.apps.any { it in pkgs } }) return
        save(cur.map { c -> c.copy(apps = c.apps.filter { it !in pkgs }) })
    }
}
