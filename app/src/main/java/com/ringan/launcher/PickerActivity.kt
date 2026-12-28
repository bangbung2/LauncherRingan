package com.ringan.launcher

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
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
 * - Dengan extra "collection_id": edit isi koleksi -> Simpan.
 *   Aplikasi yang sudah ada di koleksi itu tidak ditampilkan lagi (tidak bisa ditandai ulang).
 * Kedua mode punya kolom pencarian di atas daftar.
 */
class PickerActivity : Activity() {

    private lateinit var store: CollectionStore
    private lateinit var grid: RecyclerView
    private lateinit var adapter: PickerAdapter
    private lateinit var countView: TextView
    private lateinit var actionBtn: Button
    private lateinit var btnAll: TextView
    private lateinit var search: EditText
    private lateinit var emptyView: TextView
    private lateinit var hintView: TextView

    private var editId: String? = null
    private var autoFolderId: String? = null
    private var autoFolderName = ""
    private var autoFolderPkgs: List<String> = emptyList()
    private var allApps: List<AppEntry> = emptyList()
    private var visible: List<AppEntry> = emptyList()
    private var excludePkgs: Set<String> = emptySet()
    private var query = ""
    private val selected = LinkedHashSet<String>()
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_picker)

        store = CollectionStore(this)
        editId = intent.getStringExtra("collection_id")
        autoFolderId = intent.getStringExtra("auto_folder_id")
        autoFolderName = intent.getStringExtra("auto_folder_name") ?: ""
        autoFolderPkgs = intent.getStringArrayListExtra("auto_folder_pkgs") ?: emptyList()
        val pre = intent.getStringArrayListExtra("preselect") ?: emptyList()
        editId?.let { selected.addAll(store.find(it)?.apps ?: emptyList()) }
        selected.addAll(pre)

        grid = findViewById(R.id.grid)
        countView = findViewById(R.id.count)
        actionBtn = findViewById(R.id.btnAction)
        btnAll = findViewById(R.id.btnAll)
        search = findViewById(R.id.search)
        emptyView = findViewById(R.id.empty)
        hintView = findViewById(R.id.hint)

        val span = (resources.displayMetrics.widthPixels / dp(62)).coerceIn(5, 8)
        adapter = PickerAdapter(this, selected) { updateBar() }
        grid.layoutManager = GridLayoutManager(this, span)
        grid.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        btnAll.setOnClickListener {
            val markedHere = visible.count { selected.contains(it.pkg) }
            if (visible.isNotEmpty() && markedHere >= visible.size) {
                for (a in visible) selected.remove(a.pkg)
            } else {
                for (a in visible) selected.add(a.pkg)
            }
            adapter.notifyDataSetChanged()
            updateBar()
        }
        actionBtn.setOnClickListener { onConfirm() }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString() ?: ""
                applyFilter()
            }
        })

        if (editId != null) {
            hintView.text = "Aplikasi yang sudah ada di koleksi ini tidak ditampilkan lagi. Ketuk ikon untuk menandai yang mau ditambahkan."
            findViewById<TextView>(R.id.pickerTitle).text = "Tambah aplikasi"
        } else if (autoFolderId != null) {
            hintView.text = "Ketuk ikon untuk menandai aplikasi yang mau ditambahkan ke folder ini. Aplikasi yang sudah ada di folder ini tidak ditampilkan lagi."
            findViewById<TextView>(R.id.pickerTitle).text = "Tambah ke $autoFolderName"
        }

        actionBtn.text = when {
            editId != null -> "Simpan"
            autoFolderId != null -> "Tambah ke folder"
            else -> "Tambah ke koleksi"
        }
        updateBar()
        loadApps()
    }

    override fun onDestroy() {
        super.onDestroy()
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
    }

    /** True kalau layar ini dipakai untuk menambah aplikasi ke sebuah folder otomatis (auto kolek). */
    private val autoMode: Boolean get() = editId == null && autoFolderId != null

    private fun loadApps() {
        val ctx = applicationContext
        val id = editId
        val fid = autoFolderId
        val already = autoFolderPkgs
        executor.execute {
            val all = AppLoader.load(ctx)
            val hidden = Prefs.get(ctx).getStringSet("hidden", emptySet()) ?: emptySet()
            val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }
            val list = all.filter { it.pkg !in hidden }.sortedWith(compareBy(collator) { it.label })
            val exclude: Set<String> = when {
                id != null -> (store.find(id)?.apps ?: emptyList()).toSet()
                fid != null -> {
                    // Anggota folder otomatis saat ini + anggota tambahan + aplikasi yang sudah ada di koleksi manual.
                    val manual = store.all().flatMap { it.apps }
                    (already + AutoExtraStore.of(ctx, fid) + manual).toSet()
                }
                else -> emptySet()
            }
            main.post {
                if (isFinishing || isDestroyed) return@post
                allApps = list
                excludePkgs = exclude
                applyFilter()
            }
        }
    }

    private fun applyFilter() {
        visible = PickerFilter.apply(allApps, query, excludePkgs)
        adapter.items = visible
        updateBar()
        updateEmpty()
    }

    private fun updateEmpty() {
        if (visible.isNotEmpty()) {
            emptyView.visibility = View.GONE
            grid.visibility = View.VISIBLE
            return
        }
        grid.visibility = View.INVISIBLE
        emptyView.visibility = View.VISIBLE
        val available = PickerFilter.apply(allApps, "", excludePkgs)
        val allTaken = if (autoMode) "Semua aplikasi sudah ada di folder ini." else "Semua aplikasi sudah ada di koleksi ini."
        emptyView.text = when {
            allApps.isEmpty() -> "Belum ada aplikasi yang bisa ditambahkan."
            available.isEmpty() -> if (editId != null || autoMode) allTaken else "Tidak ada aplikasi."
            query.isNotBlank() -> "Tidak ada aplikasi yang cocok dengan \"${query.trim()}\"."
            else -> if (editId != null || autoMode) allTaken else "Tidak ada aplikasi."
        }
    }

    private fun updateBar() {
        val markedNew = selected.count { it !in excludePkgs }
        countView.text = "$markedNew ditandai"
        val enabled = editId != null || selected.isNotEmpty()
        actionBtn.isEnabled = enabled
        actionBtn.alpha = if (enabled) 1f else 0.4f
        val markedHere = visible.count { selected.contains(it.pkg) }
        btnAll.text = if (visible.isNotEmpty() && markedHere >= visible.size) "Kosongkan" else "Pilih semua"
    }

    private fun onConfirm() {
        val af = autoFolderId
        if (af != null && editId == null) {
            if (selected.isEmpty()) {
                toast("Tandai minimal satu aplikasi dulu")
                return
            }
            AutoExtraStore.add(this, af, selected.toList())
            toast("${selected.size} aplikasi ditambahkan ke $autoFolderName")
            finish()
            return
        }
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
