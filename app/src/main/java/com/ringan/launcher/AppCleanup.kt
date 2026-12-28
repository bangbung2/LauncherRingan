package com.ringan.launcher

import android.content.Context

/**
 * Bersih-bersih data setelah aplikasi di-uninstall: koleksi manual, daftar aplikasi tersembunyi,
 * pengecualian auto kolek, anggota tambahan folder otomatis, dan slot dock yang berisi aplikasi itu.
 * Tanpa ini, paket yang sudah tidak ada hanya jadi "sisa" yang tidak terpakai di penyimpanan.
 */
object AppCleanup {

    fun purge(ctx: Context, pkgs: List<String>) {
        if (pkgs.isEmpty()) return
        val set = pkgs.toSet()

        CollectionStore(ctx).removeApps(set)

        val prefs = Prefs.get(ctx)
        val hidden = HashSet(prefs.getStringSet("hidden", emptySet()) ?: emptySet())
        if (hidden.removeAll(set)) prefs.edit().putStringSet("hidden", hidden).apply()

        val excluded = HashSet(prefs.getStringSet("auto_excluded", emptySet()) ?: emptySet())
        if (excluded.removeAll(set)) prefs.edit().putStringSet("auto_excluded", excluded).apply()

        for (p in set) AutoExtraStore.removeFromAll(ctx, p)

        val slots = DockStore.get(ctx)
        for (i in slots.indices) {
            val key = slots[i]
            if (key.startsWith(DockStore.APP_PREFIX) && key.removePrefix(DockStore.APP_PREFIX) in set) {
                DockStore.set(ctx, i, "")
            }
        }
    }
}
