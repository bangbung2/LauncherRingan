package com.ringan.launcher

import android.content.ComponentName
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import java.util.concurrent.Executors

/** Memuat ikon di latar belakang + cache memori. Tidak ada bitmap besar yang disimpan. */
object IconLoader {

    private val cache = LruCache<String, Drawable>(400)
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    private fun keyOf(app: AppEntry) = app.pkg + "/" + app.activity

    fun load(view: ImageView, app: AppEntry) {
        val key = keyOf(app)
        view.tag = key
        val cached = cache.get(key)
        if (cached != null) {
            view.setImageDrawable(cached)
            return
        }
        view.setImageResource(R.drawable.ic_app_placeholder)
        val appCtx = view.context.applicationContext
        val pm = appCtx.packageManager
        executor.execute {
            var d: Drawable? = null
            try {
                d = pm.getActivityIcon(ComponentName(app.pkg, app.activity))
            } catch (e: Throwable) {
                // paket mungkin sudah dihapus
            }
            if (d == null) {
                try {
                    d = pm.defaultActivityIcon
                } catch (e: Throwable) {
                }
            }
            if (d != null) {
                cache.put(key, d)
                main.post { if (view.tag == key) view.setImageDrawable(d) }
            }
        }
    }
}
