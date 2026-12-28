package com.ringan.launcher

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.Executors

/** Layar utama launcher: grid berhalaman, pencarian, folder koleksi. */
class MainActivity : Activity() {

    private lateinit var pager: RecyclerView
    private lateinit var dots: LinearLayout
    private lateinit var dock: LinearLayout
    private lateinit var search: EditText
    private lateinit var adapter: PageAdapter
    private lateinit var layoutManager: LinearLayoutManager
    private lateinit var snapHelper: PagerSnapHelper

    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    private var allApps: List<AppEntry> = emptyList()
    private var signature: String = ""
    private var query: String = ""
    private var currentPage: Int = 0
    private var columns = 4
    private var rows = 5
    private var pageSize = 20
    private var lastW = 0
    private var lastH = 0
    private var loaded = false
    private var pkgReceiver: BroadcastReceiver? = null

    private val reloadRunnable = Runnable { refresh(true) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        pager = findViewById(R.id.pager)
        dots = findViewById(R.id.dots)
        dock = findViewById(R.id.dock)
        search = findViewById(R.id.search)

        adapter = PageAdapter(this, { app -> openApp(this, app) }, ::onAppLongClick, ::openFolder, ::onFolderLongClick)
        layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        snapHelper = PagerSnapHelper()
        pager.layoutManager = layoutManager
        pager.adapter = adapter
        snapHelper.attachToRecyclerView(pager)

        pager.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val v = snapHelper.findSnapView(layoutManager) ?: return
                val pos = layoutManager.getPosition(v)
                if (pos != RecyclerView.NO_POSITION && pos != currentPage) {
                    currentPage = pos
                    updateDots(adapter.pageCount(), currentPage)
                }
            }
        })

        pager.addOnLayoutChangeListener { _, l, t, r, b, _, _, _, _ ->
            val w = r - l
            val h = b - t
            if (w > 0 && h > 0 && (w != lastW || h != lastH)) {
                lastW = w
                lastH = h
                pager.post { computeGrid(w, h) }
            }
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString()?.trim()?.lowercase() ?: ""
                currentPage = 0
                if (loaded) render()
            }
        })

        findViewById<ImageButton>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        maybeOnboard()
    }

    private fun maybeOnboard() {
        val prefs = Prefs.get(this)
        if (prefs.getBoolean("onboarded", false)) return
        prefs.edit().putBoolean("onboarded", true).apply()
        alertBuilder(this)
            .setTitle("Aktifkan Launcher Ringan?")
            .setMessage("Supaya tombol Home membuka Launcher Ringan, jadikan launcher default.\n\nWallpaper kamu tidak akan diubah — kecuali kamu menyalakan opsi \"Ganti wallpaper\" di Pengaturan.")
            .setPositiveButton("Atur sekarang") { _, _ -> requestDefaultLauncher(this) }
            .setNegativeButton("Nanti", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        refresh(false)
        WallpaperHelper.applyIfNeeded(applicationContext)
    }

    override fun onStart() {
        super.onStart()
        if (pkgReceiver == null) {
            pkgReceiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    main.removeCallbacks(reloadRunnable)
                    main.postDelayed(reloadRunnable, 400)
                }
            }
            val f = IntentFilter().apply {
                addAction(Intent.ACTION_PACKAGE_ADDED)
                addAction(Intent.ACTION_PACKAGE_REMOVED)
                addAction(Intent.ACTION_PACKAGE_CHANGED)
                addAction(Intent.ACTION_PACKAGE_REPLACED)
                addDataScheme("package")
            }
            try {
                registerReceiver(pkgReceiver, f)
            } catch (e: Exception) {
                pkgReceiver = null
            }
        }
    }

    override fun onStop() {
        super.onStop()
        pkgReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (e: Exception) {
            }
        }
        pkgReceiver = null
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        search.setText("")
        query = ""
        currentPage = 0
        if (loaded) render()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (search.text.isNotEmpty()) {
            search.setText("")
            return
        }
        if (search.hasFocus()) {
            search.clearFocus()
            val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.hideSoftInputFromWindow(search.windowToken, 0)
            return
        }
        if (currentPage > 0) {
            currentPage = 0
            layoutManager.scrollToPositionWithOffset(0, 0)
            return
        }
        // Di halaman pertama: tombol back tidak melakukan apa-apa (launcher tetap terbuka).
    }

    override fun onDestroy() {
        super.onDestroy()
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
    }

    private fun computeGrid(w: Int, h: Int) {
        columns = (w / dp(78)).coerceIn(4, 5)
        rows = (h / dp(92)).coerceIn(4, 6)
        pageSize = columns * rows
        adapter.columns = columns
        adapter.rows = rows
        render()
    }

    /** Muat ulang daftar aplikasi + koleksi di latar belakang; render hanya kalau ada perubahan. */
    private fun refresh(force: Boolean) {
        val appCtx = applicationContext
        executor.execute {
            val apps = AppLoader.load(appCtx)
            val prefs = Prefs.get(appCtx)
            val hidden = prefs.getStringSet("hidden", emptySet()) ?: emptySet()
            val ac = prefs.getBoolean("auto_collect", true)
            val asort = prefs.getBoolean("auto_sort", true)
            val autoEx = prefs.getStringSet("auto_excluded", emptySet()) ?: emptySet()
            val autoExtra = AutoExtraStore.all(appCtx)
            val cols = CollectionStore(appCtx).all()
            val sig = buildString {
                append(ac).append('|').append(asort).append('|')
                append(hidden.sorted().joinToString(",")).append('|')
                append(autoEx.sorted().joinToString(",")).append('|')
                for ((fid, m) in autoExtra.entries.sortedBy { it.key }) {
                    append(fid).append('=').append(m.joinToString(",")).append(';')
                }
                append('|')
                for (c in cols) {
                    append(c.id).append(':').append(c.name).append(':')
                        .append(c.apps.joinToString(",")).append(';')
                }
                append('|')
                for (a in apps) {
                    append(a.pkg).append('/').append(a.activity).append('/')
                        .append(a.label).append('/').append(a.firstInstall).append(';')
                }
            }
            main.post {
                if (isFinishing || isDestroyed) return@post
                allApps = apps
                loaded = true
                if (force || sig != signature) {
                    signature = sig
                    render()
                }
            }
        }
    }

    private fun render() {
        val prefs = Prefs.get(this)
        val hidden = prefs.getStringSet("hidden", emptySet()) ?: emptySet()
        val autoCollect = prefs.getBoolean("auto_collect", true)
        val autoSort = prefs.getBoolean("auto_sort", true)
        val autoExcluded = prefs.getStringSet("auto_excluded", emptySet()) ?: emptySet()
        val autoExtra = AutoExtraStore.all(this)
        val collections = CollectionStore(this).all()
        val list = GridBuilder.build(
            allApps, hidden, autoCollect, autoSort, collections, query, autoExcluded, autoExtra
        )
        val fullList = if (query.isBlank()) list else GridBuilder.build(
            allApps, hidden, autoCollect, autoSort, collections, "", autoExcluded, autoExtra
        )

        val pages = if (pageSize > 0) (list.size + pageSize - 1) / pageSize else 0
        currentPage = if (pages == 0) 0 else currentPage.coerceIn(0, pages - 1)
        adapter.setItems(list, pageSize)
        updateDots(pages, currentPage)
        renderDock(fullList)
        if (pages > 0) layoutManager.scrollToPositionWithOffset(currentPage, 0)
    }

    // ---------- Dock: 5 aplikasi utama di bagian bawah ----------

    private fun renderDock(items: List<GridItem>) {
        dock.removeAllViews()
        val hidden = Prefs.get(this).getStringSet("hidden", emptySet()) ?: emptySet()
        val foldersByKey = HashMap<String, GridItem.Folder>()
        for (i in items) if (i is GridItem.Folder) foldersByKey[i.key] = i
        val appsByPkg = HashMap<String, AppEntry>()
        for (a in allApps) if (a.pkg !in hidden) appsByPkg[a.pkg] = a

        val slots = DockStore.get(this)
        for (idx in 0 until DockStore.SLOTS) {
            val cell = layoutInflater.inflate(R.layout.item_cell, dock, false)
            dock.addView(cell, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
            val slot = idx
            val key = slots[idx]
            val item: GridItem? = when {
                key.startsWith(DockStore.APP_PREFIX) ->
                    appsByPkg[key.removePrefix(DockStore.APP_PREFIX)]?.let { GridItem.App(it) }
                key.startsWith(DockStore.FOLDER_PREFIX) -> foldersByKey[key]
                else -> null
            }
            if (item == null) {
                val icon = cell.findViewById<ImageView>(R.id.icon)
                val preview = cell.findViewById<LinearLayout>(R.id.folderPreview)
                val label = cell.findViewById<TextView>(R.id.label)
                preview.visibility = View.GONE
                icon.visibility = View.VISIBLE
                icon.tag = null
                icon.alpha = 0.55f
                icon.setImageResource(R.drawable.ic_add)
                label.text = ""
                cell.setOnClickListener { pickDockSlot(slot) }
                cell.setOnLongClickListener {
                    showDockMenu(slot, null)
                    true
                }
            } else {
                CellBinder.bind(
                    cell, item,
                    onClick = { it ->
                        when (it) {
                            is GridItem.App -> openApp(this, it.app)
                            is GridItem.Folder -> openFolder(it)
                        }
                    },
                    onLongClick = { showDockMenu(slot, it) }
                )
            }
        }
    }

    private fun pickDockSlot(slot: Int) {
        startActivityForResult(
            Intent(this, DockPickActivity::class.java).putExtra("dock_slot", slot),
            REQ_DOCK
        )
    }

    private fun showDockMenu(slot: Int, item: GridItem?) {
        val options = if (item == null) arrayOf("Pilih aplikasi atau koleksi…")
        else arrayOf("Pilih aplikasi atau koleksi…", "Kosongkan slot")
        val title = "Slot aplikasi utama ${slot + 1}" + (item?.let { " · ${it.name}" } ?: "")
        alertBuilder(this).setTitle(title).setItems(options) { _, which ->
            if (which == 0) {
                pickDockSlot(slot)
            } else {
                DockStore.set(this, slot, "")
                toast("Slot ${slot + 1} dikosongkan")
                render()
            }
        }.show()
    }

    @Deprecated("Activity result API lama, tetap dipakai agar tanpa dependensi tambahan")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_DOCK && resultCode == RESULT_OK && data != null) {
            val slot = data.getIntExtra("dock_slot", -1)
            val key = data.getStringExtra("dock_key") ?: ""
            if (slot in 0 until DockStore.SLOTS && key.isNotEmpty()) {
                DockStore.set(this, slot, key)
                toast("Slot ${slot + 1} diatur")
                render()
            }
        }
    }

    private fun updateDots(count: Int, selected: Int) {
        dots.removeAllViews()
        if (count <= 1) return

        // Titik halaman bisa diketik: tiap titik punya area sentuh ±32dp,
        // dotnya sendiri kecil (7dp) dan melebar jadi pil untuk halaman aktif.
        val avail = resources.displayMetrics.widthPixels - dp(20)
        val gap = dp(2)
        val cellW = ((avail - gap * 2 * count) / count).coerceIn(dp(18), dp(32))
        val cellH = dp(32)
        val dotH = dp(7)
        val activeW = dp(20)
        val tv = TypedValue()
        val rippleRes = if (theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true)) tv.resourceId else 0

        for (i in 0 until count) {
            val cell = FrameLayout(this)
            cell.layoutParams = LinearLayout.LayoutParams(cellW, cellH).apply { setMargins(gap, 0, gap, 0) }
            if (rippleRes != 0) cell.setBackgroundResource(rippleRes)
            cell.isClickable = true
            cell.contentDescription = "Halaman ${i + 1}"
            if (i == selected) cell.isSelected = true

            val on = i == selected
            val dot = View(this)
            dot.layoutParams = FrameLayout.LayoutParams(
                if (on) minOf(activeW, cellW - dp(4)) else dotH,
                dotH,
                Gravity.CENTER
            )
            val gd = GradientDrawable()
            gd.shape = GradientDrawable.RECTANGLE
            gd.cornerRadius = dotH / 2f
            gd.setColor(if (on) 0xFFFFFFFF.toInt() else 0x66FFFFFF)
            dot.background = gd
            cell.addView(dot)

            cell.setOnClickListener { goToPage(i) }
            dots.addView(cell)
        }
    }

    private fun goToPage(index: Int) {
        val count = adapter.pageCount()
        if (index !in 0 until count || index == currentPage) return
        if (index == currentPage + 1 || index == currentPage - 1) {
            pager.smoothScrollToPosition(index)
        } else {
            layoutManager.scrollToPositionWithOffset(index, 0)
        }
        currentPage = index
        updateDots(count, index)
    }

    private fun onAppLongClick(app: AppEntry, anchor: View) {
        val options = arrayOf("Buka", "Sembunyikan aplikasi", "Info aplikasi", "Uninstall aplikasi")
        alertBuilder(this).setTitle(app.label).setItems(options) { _, which ->
            when (which) {
                0 -> openApp(this, app)
                1 -> hideApp(app)
                2 -> openAppInfo(this, app)
                3 -> confirmUninstall(this, app)
            }
        }.show()
    }

    private fun hideApp(app: AppEntry) {
        val prefs = Prefs.get(this)
        val set = HashSet(prefs.getStringSet("hidden", emptySet()) ?: emptySet())
        set.add(app.pkg)
        prefs.edit().putStringSet("hidden", set).apply()
        toast("${app.label} disembunyikan. Tampilkan lagi di Pengaturan → Aplikasi tersembunyi.")
        refresh(true)
    }

    private fun onFolderLongClick(folder: GridItem.Folder, anchor: View) {
        if (folder.auto) {
            val options = arrayOf("Buka", "Matikan auto kolek")
            alertBuilder(this).setTitle(folder.name).setItems(options) { _, which ->
                when (which) {
                    0 -> openFolder(folder)
                    1 -> {
                        Prefs.get(this).edit().putBoolean("auto_collect", false).apply()
                        toast("Auto kolek dimatikan")
                        refresh(true)
                    }
                }
            }.show()
            return
        }
        val id = folder.id.removePrefix("m:")
        val options = arrayOf("Buka", "Ubah nama", "Hapus koleksi")
        alertBuilder(this).setTitle(folder.name).setItems(options) { _, which ->
            when (which) {
                0 -> openFolder(folder)
                1 -> askName(this, "Ubah nama koleksi", folder.name) { n ->
                    CollectionStore(this).rename(id, n)
                    refresh(true)
                }
                2 -> confirmDeleteCollection(id, folder.name)
            }
        }.show()
    }

    private fun confirmDeleteCollection(id: String, name: String) {
        alertBuilder(this)
            .setTitle("Hapus koleksi?")
            .setMessage("Koleksi \"$name\" akan dihapus. Aplikasi di dalamnya tidak ikut terhapus.")
            .setPositiveButton("Hapus") { _, _ ->
                CollectionStore(this).delete(id)
                toast("Koleksi \"$name\" dihapus")
                refresh(true)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun openFolder(folder: GridItem.Folder) {
        val i = Intent(this, CollectionActivity::class.java)
        if (folder.auto) {
            i.putExtra("auto", true)
            i.putExtra("auto_id", folder.id)
            i.putExtra("auto_name", folder.name)
            i.putStringArrayListExtra("auto_pkgs", ArrayList(folder.apps.map { it.pkg }))
        } else {
            i.putExtra("collection_id", folder.id.removePrefix("m:"))
        }
        startActivity(i)
    }

    companion object {
        private const val REQ_DOCK = 91
    }
}
