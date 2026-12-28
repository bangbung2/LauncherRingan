package com.ringan.launcher

import android.app.WallpaperManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log

/**
 * Wallpaper TIDAK PERNAH disentuh kecuali pengguna menyalakan opsi "Ganti wallpaper"
 * dan memilih gambar sendiri. Semua akses dibungkus try/catch supaya launcher tetap jalan
 * walau gambar hilang / izin dicabut.
 */
object WallpaperHelper {

    private const val TAG = "LauncherRingan"

    fun applyIfNeeded(context: Context, force: Boolean = false) {
        val appCtx = context.applicationContext
        val prefs = Prefs.get(appCtx)
        if (!prefs.getBoolean("wallpaper_enabled", false)) return
        val uri = prefs.getString("wallpaper_uri", null) ?: return
        val applied = prefs.getString("wallpaper_applied", null)
        if (!force && uri == applied) return
        Thread {
            try {
                val wm = WallpaperManager.getInstance(appCtx)
                appCtx.contentResolver.openInputStream(Uri.parse(uri))?.use { input ->
                    if (Build.VERSION.SDK_INT >= 24) {
                        wm.setStream(input, null, true, WallpaperManager.FLAG_SYSTEM)
                    } else {
                        @Suppress("DEPRECATION")
                        wm.setStream(input)
                    }
                }
                prefs.edit().putString("wallpaper_applied", uri).apply()
            } catch (e: Exception) {
                Log.w(TAG, "wallpaper gagal diterapkan: " + e.message)
            }
        }.start()
    }
}
