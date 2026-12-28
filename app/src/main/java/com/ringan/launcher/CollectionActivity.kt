package com.ringan.launcher

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.Collator
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Isi sebuah folder koleksi (manual atau hasil auto kolek).
 * - Koleksi manual: menu ⋮ → Tambah aplikasi / Ubah nama / Hapus koleksi.
 * - Folder otomatis (auto kolek): tiap aplikasi bisa dikeluarkan dari folder (jadi aplikasi biasa)
 *   atau dipindahkan ke koleksi manual; menu ⋮ bisa mengosongkan folder atau mematikan auto kolek.
 */
class CollectionActivity : Activity() {

    private lateinit var store: CollectionStore
    private lateinit var grid: RecyclerView
    private lateinit var adapter: AppGridAdapter
    private lateinit var titleView: TextView
    private lateinit var subtitleView: TextView
    private lateinit var emptyView: TextView
    private lateinit var btnMenu: ImageButton
    private lateinit var search: EditText

    private var collectionId: String? = null
    private var readOnly = false
    private var autoId: String? = null
    private var autoName = ""
    private var autoPkgs: List<String> = emptyList()
    private var apps: List<AppEntry> = emptyList()
    private var baseSubtitle = ""
    private var query = ""
    private var signature = ""
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_collection)

        store = CollectionStore(this)
        collectionId = intent.getStringExtra("collection_id")
        readOnly = intent.getBooleanExtra("auto", false)
        autoId = intent.getStringExtra("auto_id")
        autoName = intent.getStringExtra("auto_name") ?: ""
        autoPkgs = intent.getStringArrayListExtra("auto_pkgs") ?: emptyList()

        titleView = findViewById(R.id.title)
        subtitleView = findViewById(R.id.subtitle)
        emptyView = findViewById(R.id.empty)
        btnMenu = findViewById(R.id.btnMenu)
        search = findViewById(R.id.search)
        grid = findViewById(R.id.grid)

        adapter = AppGridAdapter(this, { openApp(this, it) }, { onAppLong(it) })
        grid.layoutManager = GridLayoutManager(this, 4)
        grid.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        btnMenu.setOnClickListener { if (readOnly) showAutoMenu() else showMenu() }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString() ?: ""
                applyFilter()
            }
        })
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

    // ---------- Menu koleksi manual ----------

    private fun showMenu() {
        val id = collectionId ?: return
        val options = arrayOf("Tambah aplikasi", "Uninstall aplikasi…", "Ubah nama", "Hapus koleksi")
        alertBuilder(this).setTitle(titleView.text).setItems(options) { _, which ->
            when (which) {
                0 -> startActivity(Intent(this, PickerActivity::class.java).putExtra("collection_id", id))
                1 -> openUninstallPicker()
                2 -> askName(this, "Ubah nama koleksi", titleView.text.toString()) { n ->
                    store.rename(id, n)
                    load()
                }
                3 -> alertBuilder(this)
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

    // ---------- Menu folder otomatis (auto kolek) ----------

    private fun showAutoMenu() {
        val options = arrayOf("Tambah aplikasi", "Uninstall aplikasi…", "Keluarkan semua dari folder ini", "Matikan auto kolek")
        alertBuilder(this).setTitle(titleView.text).setItems(options) { _, which ->
            when (which) {
                0 -> addAppsToAutoFolder()
                1 -> openUninstallPicker()
                2 -> alertBuilder(this)
                    .setTitle("Keluarkan semua?")
                    .setMessage("Semua aplikasi di folder otomatis ini akan dikeluarkan dan jadi aplikasi biasa di layar utama. Auto kolek tetap nyala untuk aplikasi lain.")
                    .setPositiveButton("Keluarkan semua") { _, _ ->
                        val prefs = Prefs.get(this)
                        val set = HashSet(prefs.getStringSet(KEY_AUTO_EXCLUDED, emptySet()) ?: emptySet())
                        set.addAll(apps.map { it.pkg })
                        prefs.edit().putStringSet(KEY_AUTO_EXCLUDED, set).apply()
                        autoId?.let { AutoExtraStore.clear(this, it) }
                        toast("Semua aplikasi dikeluarkan dari folder otomatis")
                        load()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
                3 -> {
                    Prefs.get(this).edit().putBoolean("auto_collect", false).apply()
                    toast("Auto kolek dimatikan")
                    finish()
                }
            }
        }.show()
    }

    /** Buka layar pemilih untuk menambah aplikasi ke folder otomatis ini. */
    private fun addAppsToAutoFolder() {
        val fid = autoId ?: return
        val i = Intent(this, PickerActivity::class.java)
        i.putExtra("auto_folder_id", fid)
        i.putExtra("auto_folder_name", autoName)
        i.putStringArrayListExtra("auto_folder_pkgs", ArrayList(apps.map { it.pkg }))
        startActivity(i)
    }

    // ---------- Aksi aplikasi ----------

    private fun onAppLong(app: AppEntry) {
        if (readOnly) {
            val options = arrayOf("Buka", "Keluarkan dari folder otomatis", "Pindahkan ke koleksi lain…", "Uninstall aplikasi")
            alertBuilder(this).setTitle(app.label).setItems(options) { _, which ->
                when (which) {
                    0 -> openApp(this, app)
                    1 -> excludeFromAuto(app)
                    2 -> moveToCollection(app)
                    3 -> confirmUninstall(this, app)
                }
            }.show()
            return
        }
        val id = collectionId ?: return
        alertBuilder(this).setTitle(app.label).setItems(arrayOf("Buka", "Keluarkan dari koleksi", "Uninstall aplikasi")) { _, which ->
            when (which) {
                0 -> openApp(this, app)
                1 -> {
                    store.removeApp(id, app.pkg)
                    toast("${app.label} dikeluarkan dari koleksi")
                    load()
                }
                2 -> confirmUninstall(this, app)
            }
        }.show()
    }

    /** Keluarkan aplikasi dari folder otomatis: dia jadi aplikasi biasa di layar utama. */
    private fun excludeFromAuto(app: AppEntry) {
        val prefs = Prefs.get(this)
        val set = HashSet(prefs.getStringSet(KEY_AUTO_EXCLUDED, emptySet()) ?: emptySet())
        set.add(app.pkg)
        prefs.edit().putStringSet(KEY_AUTO_EXCLUDED, set).apply()
        AutoExtraStore.removeFromAll(this, app.pkg)
        toast("${app.label} dikeluarkan dari folder otomatis — sekarang jadi aplikasi biasa")
        load()
    }

    /** Pindahkan aplikasi dari folder otomatis ke koleksi manual (atau buat koleksi baru). */
    private fun moveToCollection(app: AppEntry) {
        val cols = store.all()
        val names = cols.map { it.name }.toMutableList()
        names.add("＋ Koleksi baru…")
        alertBuilder(this).setTitle("Pindahkan ${app.label} ke…").setItems(names.toTypedArray()) { _, which ->
            if (which == cols.size) {
                askName(this, "Koleksi baru", "", "Nama koleksi") { n ->
                    val c = store.create(n, listOf(app.pkg))
                    AutoExtraStore.removeFromAll(this, app.pkg)
                    autoPkgs = autoPkgs.filter { it != app.pkg }
                    toast("${app.label} dipindahkan ke ${c.name}")
                    load()
                }
            } else {
                store.addApps(cols[which].id, listOf(app.pkg))
                AutoExtraStore.removeFromAll(this, app.pkg)
                autoPkgs = autoPkgs.filter { it != app.pkg }
                toast("${app.label} dipindahkan ke ${cols[which].name}")
                load()
            }
        }.show()
    }

    // ---------- Data ----------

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
                val excluded = Prefs.get(ctx).getStringSet(KEY_AUTO_EXCLUDED, emptySet()) ?: emptySet()
                val extra = autoId?.let { AutoExtraStore.of(ctx, it) } ?: emptyList()
                title = autoName
                target = (autoPkgs + extra).distinct().filter { it !in excluded }
                    .mapNotNull { p -> all.firstOrNull { it.pkg == p } }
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
                baseSubtitle = "${target.size} aplikasi" + if (readOnly) " · folder otomatis" else ""
                applyFilter()
            }
        }
    }

    /** Saring isi koleksi sesuai kolom cari (nama aplikasi atau nama paket). */
    private fun applyFilter() {
        val q = query.trim().lowercase()
        val shown = PickerFilter.search(apps, q, byPackage = true)
        adapter.submit(shown)
        subtitleView.text = baseSubtitle + if (q.isEmpty()) "" else " · ${shown.size} cocok"
        if (shown.isNotEmpty()) {
            grid.visibility = View.VISIBLE
            emptyView.visibility = View.GONE
            return
        }
        grid.visibility = View.INVISIBLE
        emptyView.visibility = View.VISIBLE
        emptyView.text = when {
            apps.isNotEmpty() -> "Tidak ada aplikasi yang cocok dengan \"${query.trim()}\"."
            readOnly -> "Folder otomatis ini sudah kosong.\n\nSemua aplikasinya sudah dikeluarkan dan jadi aplikasi biasa di layar utama. Tekan ⋮ lalu \"Tambah aplikasi\" untuk menambahkan aplikasi ke folder ini."
            else -> getString(R.string.empty_collection)
        }
    }

    /** Buka layar uninstall (bisa pilih banyak) hanya untuk aplikasi yang ada di koleksi ini. */
    private fun openUninstallPicker() {
        if (apps.isEmpty()) {
            toast("Belum ada aplikasi di koleksi ini")
            return
        }
        val i = Intent(this, PickerActivity::class.java)
        i.putExtra("uninstall", true)
        i.putStringArrayListExtra("only_pkgs", ArrayList(apps.map { it.pkg }))
        startActivity(i)
    }

    @Deprecated("Activity result API lama, tetap dipakai agar tanpa dependensi tambahan")
    override fun onBackPressed() {
        if (query.isNotEmpty()) {
            search.setText("")
            return
        }
        super.onBackPressed()
    }

    companion object {
        const val KEY_AUTO_EXCLUDED = "auto_excluded"
    }
}
