package com.ringan.launcher

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.Collator
import java.util.Locale
import java.util.concurrent.Executors

/** Isi sebuah folder koleksi (manual atau hasil auto kolek). */
class CollectionActivity : Activity() {

    private lateinit var store: CollectionStore
    private lateinit var grid: RecyclerView
    private lateinit var adapter: AppGridAdapter
    private lateinit var titleView: TextView
    private lateinit var subtitleView: TextView
    private lateinit var emptyView: TextView
    private lateinit var btnAdd: Button
    private lateinit var btnMenu: ImageButton

    private var collectionId: String? = null
    private var readOnly = false
    private var autoName = ""
    private var autoPkgs: List<String> = emptyList()
    private var apps: List<AppEntry> = emptyList()
    private var signature = ""
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_collection)

        store = CollectionStore(this)
        collectionId = intent.getStringExtra("collection_id")
        readOnly = intent.getBooleanExtra("auto", false)
        autoName = intent.getStringExtra("auto_name") ?: ""
        autoPkgs = intent.getStringArrayListExtra("auto_pkgs") ?: emptyList()

        titleView = findViewById(R.id.title)
        subtitleView = findViewById(R.id.subtitle)
        emptyView = findViewById(R.id.empty)
        btnAdd = findViewById(R.id.btnAdd)
        btnMenu = findViewById(R.id.btnMenu)
        grid = findViewById(R.id.grid)

        adapter = AppGridAdapter(this, { openApp(this, it) }, { onAppLong(it) })
        grid.layoutManager = GridLayoutManager(this, 4)
        grid.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        if (readOnly) {
            btnAdd.visibility = View.GONE
            btnMenu.visibility = View.GONE
        } else {
            btnAdd.setOnClickListener {
                startActivity(Intent(this, PickerActivity::class.java).putExtra("collection_id", collectionId))
            }
            btnMenu.setOnClickListener { showMenu() }
        }
    }

    override fun onResume() {
        super.onResume()
        load()
    }

    override fun onDestroy() {
        super.onDestroy()
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
    }

    private fun showMenu() {
        val id = collectionId ?: return
        val options = arrayOf("Kelola isi koleksi", "Ubah nama", "Hapus koleksi")
        alertBuilder(this).setTitle(titleView.text).setItems(options) { _, which ->
            when (which) {
                0 -> startActivity(Intent(this, PickerActivity::class.java).putExtra("collection_id", id))
                1 -> askName(this, "Ubah nama koleksi", titleView.text.toString()) { n ->
                    store.rename(id, n)
                    load()
                }
                2 -> alertBuilder(this)
                    .setTitle("Hapus koleksi?")
                    .setMessage("Koleksi \"${titleView.text}\" akan dihapus. Aplikasi di dalamnya tidak ikut terhapus.")
                    .setPositiveButton("Hapus") { _, _ ->
                        store.delete(id)
                        finish()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }.show()
    }

    private fun onAppLong(app: AppEntry) {
        if (readOnly) {
            alertBuilder(this).setTitle(app.label).setItems(arrayOf("Buka")) { _, _ -> openApp(this, app) }.show()
            return
        }
        val id = collectionId ?: return
        alertBuilder(this).setTitle(app.label).setItems(arrayOf("Buka", "Keluarkan dari koleksi")) { _, which ->
            when (which) {
                0 -> openApp(this, app)
                1 -> {
                    store.removeApp(id, app.pkg)
                    toast("${app.label} dikeluarkan dari koleksi")
                    load()
                }
            }
        }.show()
    }

    private fun load() {
        val id = collectionId
        val ctx = applicationContext
        executor.execute {
            val all = AppLoader.load(ctx)
            val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }
            val title: String
            val target: List<AppEntry>
            if (id != null) {
                val c = store.find(id)
                if (c == null) {
                    main.post { if (!isFinishing) finish() }
                    return@execute
                }
                title = c.name
                target = c.apps.mapNotNull { p -> all.firstOrNull { it.pkg == p } }
                    .sortedWith(compareBy(collator) { it.label })
            } else {
                title = autoName
                target = autoPkgs.mapNotNull { p -> all.firstOrNull { it.pkg == p } }
                    .sortedWith(compareBy(collator) { it.label })
            }
            val sig = buildString {
                append(title).append('|')
                for (a in target) append(a.pkg).append('/').append(a.label).append(';')
            }
            main.post {
                if (isFinishing || isDestroyed) return@post
                if (sig == signature) return@post
                signature = sig
                apps = target
                titleView.text = title
                subtitleView.text = "${target.size} aplikasi"
                adapter.submit(target)
                emptyView.visibility = if (target.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }
}
