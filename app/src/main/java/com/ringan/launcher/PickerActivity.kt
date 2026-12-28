package com.ringan.launcher

import android.app.Activity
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

/**
 * Pemilih aplikasi: ikon kecil, tandai dulu (bisa banyak), baru masukkan ke koleksi.
 * - Tanpa extra "collection_id": pilih aplikasi -> pilih koleksi tujuan / buat koleksi baru.
 * - Dengan extra "collection_id": edit isi koleksi (anggota lama sudah tercentang) -> Simpan.
 */
class PickerActivity : Activity() {

    private lateinit var store: CollectionStore
    private lateinit var grid: RecyclerView
    private lateinit var adapter: PickerAdapter
    private lateinit var countView: TextView
    private lateinit var actionBtn: Button
    private lateinit var btnAll: TextView

    private var editId: String? = null
    private var apps: List<AppEntry> = emptyList()
    private val selected = LinkedHashSet<String>()
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_picker)

        store = CollectionStore(this)
        editId = intent.getStringExtra("collection_id")
        val pre = intent.getStringArrayListExtra("preselect") ?: emptyList()
        editId?.let { selected.addAll(store.find(it)?.apps ?: emptyList()) }
        selected.addAll(pre)

        grid = findViewById(R.id.grid)
        countView = findViewById(R.id.count)
        actionBtn = findViewById(R.id.btnAction)
        btnAll = findViewById(R.id.btnAll)

        val span = (resources.displayMetrics.widthPixels / dp(62)).coerceIn(5, 8)
        adapter = PickerAdapter(this, selected) { updateBar() }
        grid.layoutManager = GridLayoutManager(this, span)
        grid.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        btnAll.setOnClickListener {
            if (apps.isNotEmpty() && selected.size >= apps.size) {
                selected.clear()
            } else {
                for (a in apps) selected.add(a.pkg)
            }
            adapter.notifyDataSetChanged()
            updateBar()
        }
        actionBtn.setOnClickListener { onConfirm() }

        actionBtn.text = if (editId != null) "Simpan" else "Tambah ke koleksi"
        updateBar()
        loadApps()
    }

    override fun onDestroy() {
        super.onDestroy()
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
    }

    private fun loadApps() {
        val ctx = applicationContext
        executor.execute {
            val all = AppLoader.load(ctx)
            val hidden = Prefs.get(ctx).getStringSet("hidden", emptySet()) ?: emptySet()
            val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }
            val list = all.filter { it.pkg !in hidden }.sortedWith(compareBy(collator) { it.label })
            main.post {
                if (isFinishing || isDestroyed) return@post
                apps = list
                adapter.items = list
                updateBar()
            }
        }
    }

    private fun updateBar() {
        countView.text = "${selected.size} ditandai"
        val enabled = editId != null || selected.isNotEmpty()
        actionBtn.isEnabled = enabled
        actionBtn.alpha = if (enabled) 1f else 0.4f
        btnAll.text = if (apps.isNotEmpty() && selected.size >= apps.size) "Kosongkan" else "Pilih semua"
    }

    private fun onConfirm() {
        val id = editId
        if (id != null) {
            store.setApps(id, selected.toList())
            toast("Koleksi disimpan")
            finish()
            return
        }
        if (selected.isEmpty()) {
            toast("Tandai minimal satu aplikasi dulu")
            return
        }
        val cols = store.all()
        if (cols.isEmpty()) {
            askNewCollection()
            return
        }
        val names = cols.map { it.name }.toMutableList()
        names.add("＋ Koleksi baru…")
        alertBuilder(this).setTitle("Tambah ke koleksi").setItems(names.toTypedArray()) { _, which ->
            if (which == cols.size) {
                askNewCollection()
            } else {
                store.addApps(cols[which].id, selected.toList())
                toast("Ditambahkan ke ${cols[which].name}")
                finish()
            }
        }.show()
    }

    private fun askNewCollection() {
        askName(this, "Koleksi baru", "", "Nama koleksi") { n ->
            val c = store.create(n, selected.toList())
            toast("Koleksi \"${c.name}\" dibuat")
            finish()
        }
    }
}
