package com.ringan.launcher

import android.app.Activity
import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.Executors

/** Mencari file .apk di folder Download lewat MediaStore, lalu bisa langsung dipasang. */
class ApkFinderActivity : Activity() {

    data class ApkFile(val name: String, val size: Long, val uri: Uri)

    private lateinit var adapter: ApkAdapter
    private lateinit var emptyView: TextView
    private lateinit var search: EditText
    private var all: List<ApkFile> = emptyList()
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_apk_finder)

        emptyView = findViewById(R.id.apkEmpty)
        search = findViewById(R.id.apkSearch)
        val list = findViewById<RecyclerView>(R.id.apkList)
        adapter = ApkAdapter(this) { install(it) }
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filter(s?.toString() ?: "")
            }
        })
    }

    override fun onResume() {
        super.onResume()
        scan()
    }

    override fun onDestroy() {
        super.onDestroy()
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
    }

    private fun scan() {
        val ctx = applicationContext
        executor.execute {
            val found = ArrayList<ApkFile>()
            try {
                queryInto(ctx, MediaStore.Files.getContentUri("external"), found)
                if (found.isEmpty() && Build.VERSION.SDK_INT >= 29) {
                    queryInto(ctx, MediaStore.Downloads.EXTERNAL_CONTENT_URI, found)
                }
            } catch (e: Exception) {
                // MediaStore bisa menolak di sebagian perangkat; tampilkan kosong saja.
            }
            main.post {
                if (isFinishing || isDestroyed) return@post
                all = found
                filter(search.text?.toString() ?: "")
            }
        }
    }

    private fun queryInto(ctx: android.content.Context, collection: Uri, out: MutableList<ApkFile>) {
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE
        )
        val selection = MediaStore.Files.FileColumns.DISPLAY_NAME + " LIKE ?"
        ctx.contentResolver.query(
            collection, projection, selection, arrayOf("%.apk"),
            MediaStore.Files.FileColumns.DATE_MODIFIED + " DESC"
        )?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val nameCol = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val sizeCol = c.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
            while (c.moveToNext() && out.size < 200) {
                val id = c.getLong(idCol)
                val name = c.getString(nameCol) ?: continue
                if (!name.lowercase().endsWith(".apk")) continue
                out.add(ApkFile(name, c.getLong(sizeCol), ContentUris.withAppendedId(collection, id)))
            }
        }
    }

    private fun filter(q: String) {
        val key = q.trim().lowercase()
        val list = if (key.isEmpty()) all else all.filter { it.name.lowercase().contains(key) }
        adapter.submit(list)
        if (list.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            emptyView.text = if (all.isEmpty()) "Tidak ada file .apk di folder Download."
            else "Tidak ada file .apk yang cocok dengan \"$q\"."
        } else {
            emptyView.visibility = View.GONE
        }
    }

    private fun install(f: ApkFile) {
        try {
            if (Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
                toast("Izinkan Launcher Ringan memasang aplikasi, lalu coba lagi")
                startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))
                )
                return
            }
            val i = Intent(Intent.ACTION_VIEW)
                .setDataAndType(f.uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(i)
        } catch (e: Exception) {
            toast("Tidak bisa membuka file APK: ${e.message}")
        }
    }
}
