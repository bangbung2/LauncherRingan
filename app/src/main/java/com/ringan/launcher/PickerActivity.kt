package com.ringan.launcher

import android.app.Activity
import android.content.Intent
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
 * - Dengan extra "uninstall": mode uninstall — tandai satu atau banyak aplikasi, lalu
 *   sistem diminta menghapus satu per satu (dengan konfirmasi bawaan sistem).
 *   Extra "only_pkgs" (opsional) membatasi daftar ke aplikasi tertentu, mis. isi sebuah koleksi.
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
    private var uninstallMode = false
    private var onlyPkgs: Set<String>? = null
    private val uninstallQueue = ArrayDeque<String>()
    private var uninstallingPkg: String? = null
    private var uninstallOk = 0
    private var uninstallSkip = 0
    private val uninstalledPkgs = ArrayList<String>()
    private var batchRunning = false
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
        uninstallMode = intent.getBooleanExtra("uninstall", false)
        onlyPkgs = intent.getStringArrayListExtra("only_pkgs")?.toSet()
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

        if (uninstallMode) {
            hintView.text = "Ketuk ikon untuk menandai aplikasi yang mau di-uninstall (bisa banyak), lalu tekan Uninstall. Sistem tetap minta konfirmasi untuk tiap aplikasi."
            findViewById<TextView>(R.id.pickerTitle).text = "Uninstall aplikasi"
        } else if (editId != null) {
            hintView.text = "Aplikasi yang sudah ada di koleksi ini tidak ditampilkan lagi. Ketuk ikon untuk menandai yang mau ditambahkan."
            findViewById<TextView>(R.id.pickerTitle).text = "Tambah aplikasi"
        } else if (autoFolderId != null) {
            hintView.text = "Ketuk ikon untuk menandai aplikasi yang mau ditambahkan ke folder ini. Aplikasi yang sudah ada di folder ini tidak ditampilkan lagi."
            findViewById<TextView>(R.id.pickerTitle).text = "Tambah ke $autoFolderName"
        }

        actionBtn.text = when {
            uninstallMode -> "Uninstall"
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
            val list = if (uninstallMode) {
                val only = onlyPkgs
                all.filter { only == null || it.pkg in only }.sortedWith(compareBy(collator) { it.label })
            } else {
                all.filter { it.pkg !in hidden }.sortedWith(compareBy(collator) { it.label })
            }
            val exclude: Set<String> = when {
                uninstallMode -> emptySet()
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
                if (uninstallMode) {
                    hintView.text = "${list.size} aplikasi terpasang. Ketuk ikon untuk menandai yang mau di-uninstall (bisa banyak), lalu tekan Uninstall. Sistem minta konfirmasi untuk tiap aplikasi."
                }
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
        if (uninstallMode) {
            emptyView.text = when {
                allApps.isEmpty() -> "Tidak ada aplikasi yang bisa di-uninstall."
                query.isNotBlank() -> "Tidak ada aplikasi yang cocok dengan \"${query.trim()}\"."
                else -> "Tidak ada aplikasi."
            }
            return
        }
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
        val markedNew = if (uninstallMode) selected.size else selected.count { it !in excludePkgs }
        countView.text = if (uninstallMode) "$markedNew dipilih" else "$markedNew ditandai"
        val enabled = (editId != null || selected.isNotEmpty()) && !batchRunning
        actionBtn.isEnabled = enabled
        actionBtn.alpha = if (enabled) 1f else 0.4f
        val markedHere = visible.count { selected.contains(it.pkg) }
        btnAll.text = if (visible.isNotEmpty() && markedHere >= visible.size) "Kosongkan" else "Pilih semua"
        if (uninstallMode) actionBtn.text = if (markedNew > 0) "Uninstall ($markedNew)" else "Uninstall"
    }

    private fun onConfirm() {
        if (uninstallMode) {
            askUninstall()
            return
        }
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

    // ---------- Mode uninstall (satu atau banyak aplikasi) ----------

    private fun askUninstall() {
        if (batchRunning) return
        if (selected.isEmpty()) {
            toast("Tandai minimal satu aplikasi dulu")
            return
        }
        val n = selected.size
        alertBuilder(this)
            .setTitle("Uninstall $n aplikasi?")
            .setMessage("Aplikasi yang ditandai akan dihapus dari HP. Sistem minta konfirmasi untuk tiap aplikasi; yang kamu batalkan tetap terpasang.")
            .setPositiveButton("Uninstall") { _, _ -> startUninstallBatch() }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun startUninstallBatch() {
        uninstallQueue.clear()
        uninstallQueue.addAll(selected.toList())
        uninstallOk = 0
        uninstallSkip = 0
        uninstalledPkgs.clear()
        batchRunning = true
        updateBar()
        nextUninstall()
    }

    private fun nextUninstall() {
        if (isFinishing || isDestroyed) return
        val pkg = uninstallQueue.removeFirstOrNull()
        if (pkg == null) {
            batchRunning = false
            val msg = when {
                uninstallOk > 0 && uninstallSkip > 0 -> "$uninstallOk aplikasi di-uninstall, $uninstallSkip dibatalkan/gagal"
                uninstallOk > 0 -> "$uninstallOk aplikasi di-uninstall"
                else -> "Tidak ada aplikasi yang di-uninstall"
            }
            toast(msg)
            if (uninstalledPkgs.isNotEmpty()) {
                AppCleanup.purge(applicationContext, uninstalledPkgs)
                uninstalledPkgs.clear()
            }
            selected.clear()
            loadApps()
            return
        }
        uninstallingPkg = pkg
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(uninstallIntent(pkg), REQ_UNINSTALL)
        } catch (e: Exception) {
            uninstallSkip++
            uninstallingPkg = null
            nextUninstall()
        }
    }

    @Deprecated("Activity result API lama, tetap dipakai agar tanpa dependensi tambahan")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQ_UNINSTALL || !batchRunning) return
        val pkg = uninstallingPkg
        uninstallingPkg = null
        if (pkg != null) {
            if (isInstalled(pkg)) {
                uninstallSkip++
            } else {
                uninstallOk++
                uninstalledPkgs.add(pkg)
            }
            selected.remove(pkg)
            allApps = allApps.filter { it.pkg != pkg }
            applyFilter()
        }
        main.postDelayed({ if (!isFinishing && !isDestroyed) nextUninstall() }, 150)
    }

    private fun isInstalled(pkg: String): Boolean = try {
        packageManager.getPackageInfo(pkg, 0)
        true
    } catch (e: Exception) {
        false
    }

    companion object {
        private const val REQ_UNINSTALL = 77
    }

    private fun askNewCollection() {
        askName(this, "Koleksi baru", "", "Nama koleksi") { n ->
            val c = store.create(n, selected.toList())
            toast("Koleksi \"${c.name}\" dibuat")
            finish()
        }
    }
}
