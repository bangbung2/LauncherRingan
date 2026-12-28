package com.ringan.launcher

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.Collator
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Pemilih untuk satu slot aplikasi utama (dock bawah): daftar koleksi (manual + folder otomatis)
 * dan semua aplikasi, dengan kolom pencarian. Hasil dikirim balik lewat extra "dock_key".
 */
class DockPickActivity : Activity() {

    private lateinit var adapter: DockPickAdapter
    private lateinit var emptyView: TextView
    private lateinit var titleView: TextView

    private var all: List<DockPickItem> = emptyList()
    private var query = ""
    private var slot = 0

    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dock_pick)

        slot = intent.getIntExtra("dock_slot", 0)
        titleView = findViewById(R.id.dockPickTitle)
        titleView.text = "Pilih untuk slot ${slot + 1}"

        adapter = DockPickAdapter { item -> pick(item) }
        findViewById<RecyclerView>(R.id.list).apply {
            layoutManager = LinearLayoutManager(this@DockPickActivity)
            adapter = this@DockPickActivity.adapter
        }
        emptyView = findViewById(R.id.empty)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val search = findViewById<EditText>(R.id.search)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                query = s?.toString() ?: ""
                applyFilter()
            }
        })

        load()
    }

    override fun onDestroy() {
        super.onDestroy()
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
    }

    private fun pick(item: DockPickItem) {
        val data = Intent()
            .putExtra("dock_slot", slot)
            .putExtra("dock_key", item.key)
        setResult(RESULT_OK, data)
        finish()
    }

    private fun load() {
        val ctx = applicationContext
        executor.execute {
            val apps = AppLoader.load(ctx)
            val prefs = Prefs.get(ctx)
            val hidden = prefs.getStringSet("hidden", emptySet()) ?: emptySet()
            val collections = CollectionStore(ctx).all()
            val autoCollect = prefs.getBoolean("auto_collect", true)
            val autoSort = prefs.getBoolean("auto_sort", true)
            val autoExcluded = prefs.getStringSet("auto_excluded", emptySet()) ?: emptySet()
            val autoExtra = AutoExtraStore.all(ctx)
            val grid = GridBuilder.build(apps, hidden, autoCollect, autoSort, collections, "", autoExcluded, autoExtra)
            val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }

            val out = ArrayList<DockPickItem>()
            // Koleksi manual
            val manual = grid.filterIsInstance<GridItem.Folder>().filter { !it.auto }
                .sortedWith(compareBy(collator) { it.name })
            for (f in manual) out.add(DockPickItem(f.key, f.name, "Koleksi", folder = f))
            // Folder otomatis
            val auto = grid.filterIsInstance<GridItem.Folder>().filter { it.auto }
                .sortedWith(compareBy(collator) { it.name })
            for (f in auto) out.add(DockPickItem(f.key, f.name, "Folder otomatis (auto kolek)", folder = f))
            // Aplikasi
            val appItems = apps.filter { it.pkg !in hidden }
                .sortedWith(compareBy(collator) { it.label })
            for (a in appItems) out.add(DockPickItem(DockStore.APP_PREFIX + a.pkg, a.label, "Aplikasi", app = a))

            main.post {
                if (isFinishing || isDestroyed) return@post
                all = out
                applyFilter()
            }
        }
    }

    private fun applyFilter() {
        val q = query.trim().lowercase()
        val list = if (q.isEmpty()) all else all.filter { it.label.lowercase().contains(q) }
        adapter.items = list
        if (list.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            emptyView.text = if (all.isEmpty()) "Belum ada aplikasi atau koleksi."
            else "Tidak ada aplikasi atau koleksi yang cocok dengan \"${query.trim()}\"."
        } else {
            emptyView.visibility = View.GONE
        }
    }
}

data class DockPickItem(
    val key: String,
    val label: String,
    val subtitle: String,
    val app: AppEntry? = null,
    val folder: GridItem.Folder? = null
)

class DockPickAdapter(private val onClick: (DockPickItem) -> Unit) :
    RecyclerView.Adapter<DockPickAdapter.H>() {

    var items: List<DockPickItem> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): H =
        H(LayoutInflater.from(parent.context).inflate(R.layout.item_dock_pick, parent, false))

    override fun onBindViewHolder(h: H, position: Int) {
        val item = items[position]
        h.label.text = item.label
        h.sub.text = item.subtitle
        val app = item.app
        when {
            app != null -> IconLoader.load(h.icon, app)
            item.folder != null && item.folder.apps.isNotEmpty() -> IconLoader.load(h.icon, item.folder.apps[0])
            else -> {
                h.icon.tag = null
                h.icon.setImageResource(R.drawable.ic_folder)
            }
        }
        h.itemView.setOnClickListener { onClick(item) }
    }

    class H(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.dIcon)
        val label: TextView = v.findViewById(R.id.dLabel)
        val sub: TextView = v.findViewById(R.id.dSub)
    }
}
