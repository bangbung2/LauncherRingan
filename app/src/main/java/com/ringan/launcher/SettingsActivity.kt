package com.ringan.launcher

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.Switch
import android.widget.TextView
import java.util.concurrent.Executors

class SettingsActivity : Activity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var swCollect: Switch
    private lateinit var swSort: Switch
    private lateinit var swWall: Switch
    private lateinit var tvWall: TextView
    private lateinit var rowHiddenDesc: TextView
    private lateinit var rowAutoDesc: TextView
    private lateinit var rowUninstallDesc: TextView

    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = Prefs.get(this)
        swCollect = findViewById(R.id.swCollect)
        swSort = findViewById(R.id.swSort)
        swWall = findViewById(R.id.swWall)
        tvWall = findViewById(R.id.tvWallInfo)
        rowHiddenDesc = findViewById(R.id.rowHiddenDesc)
        rowAutoDesc = findViewById(R.id.rowAutoDesc)
        rowUninstallDesc = findViewById(R.id.rowUninstallDesc)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        swCollect.isChecked = prefs.getBoolean("auto_collect", true)
        swCollect.setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("auto_collect", v).apply() }

        swSort.isChecked = prefs.getBoolean("auto_sort", true)
        swSort.setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("auto_sort", v).apply() }

        swWall.isChecked = prefs.getBoolean("wallpaper_enabled", false)
        swWall.setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("wallpaper_enabled", v).apply() }

        findViewById<Button>(R.id.btnPickWall).setOnClickListener { pickWallpaper() }
        findViewById<Button>(R.id.btnApplyWall).setOnClickListener { applyWallpaperNow() }

        findViewById<View>(R.id.rowCollections).setOnClickListener { showCollections() }
        findViewById<View>(R.id.rowHidden).setOnClickListener { showHidden() }
        findViewById<View>(R.id.rowAutoExcluded).setOnClickListener { showAutoExcluded() }
        findViewById<View>(R.id.rowDefault).setOnClickListener { requestDefaultLauncher(this) }
        findViewById<View>(R.id.rowApk).setOnClickListener {
            startActivity(Intent(this, ApkFinderActivity::class.java))
        }
        findViewById<View>(R.id.rowUninstall).setOnClickListener {
            startActivity(Intent(this, PickerActivity::class.java).putExtra("uninstall", true))
        }

        updateWallInfo()
    }

    override fun onResume() {
        super.onResume()
        updateHiddenDesc()
        updateAutoDesc()
        updateUninstallDesc()
    }

    private fun updateUninstallDesc() {
        val appCtx = applicationContext
        executor.execute {
            val n = AppLoader.load(appCtx).size
            main.post {
                if (isFinishing || isDestroyed) return@post
                rowUninstallDesc.text = "$n aplikasi terpasang — hapus satu atau banyak sekaligus"
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
    }

    // ---------- Wallpaper ----------

    private fun pickWallpaper() {
        try {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/*")
            startActivityForResult(i, REQ_WALL)
        } catch (e: Exception) {
            toast("Tidak ada aplikasi pemilih gambar")
        }
    }

    @Deprecated("Activity result API lama, tetap dipakai agar tanpa dependensi tambahan")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_WALL && resultCode == RESULT_OK && data?.data != null) {
            val uri = data.data!!
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
            }
            prefs.edit().putString("wallpaper_uri", uri.toString()).remove("wallpaper_applied").apply()
            updateWallInfo()
            toast("Gambar dipilih. Nyalakan \"Ganti wallpaper\" lalu kembali ke layar utama.")
        }
    }

    private fun updateWallInfo() {
        val uri = prefs.getString("wallpaper_uri", null)
        tvWall.text = if (uri == null) {
            "Belum ada gambar dipilih. Wallpaper kamu tidak akan disentuh."
        } else {
            "Gambar dipilih: " + Uri.decode(uri).substringAfterLast('/')
        }
    }

    private fun applyWallpaperNow() {
        val uri = prefs.getString("wallpaper_uri", null)
        if (uri == null) {
            toast("Pilih gambar dulu")
            pickWallpaper()
            return
        }
        prefs.edit().putBoolean("wallpaper_enabled", true).apply()
        if (!swWall.isChecked) swWall.isChecked = true
        WallpaperHelper.applyIfNeeded(applicationContext, force = true)
        toast("Wallpaper sedang diterapkan…")
    }

    // ---------- Koleksi ----------

    private fun showCollections() {
        val cols = CollectionStore(this).all()
        val names = cols.map { it.name }.toMutableList()
        names.add("＋ Buat koleksi baru…")
        alertBuilder(this).setTitle("Kelola koleksi").setItems(names.toTypedArray()) { _, which ->
            if (which == cols.size) {
                startActivity(Intent(this, PickerActivity::class.java))
            } else {
                startActivity(
                    Intent(this, CollectionActivity::class.java)
                        .putExtra("collection_id", cols[which].id)
                )
            }
        }.show()
    }

    // ---------- Aplikasi tersembunyi ----------

    private fun updateHiddenDesc() {
        val n = prefs.getStringSet("hidden", emptySet())?.size ?: 0
        rowHiddenDesc.text = if (n == 0) "Tidak ada aplikasi yang disembunyikan"
        else "$n aplikasi disembunyikan — ketuk untuk menampilkan lagi"
    }

    private fun showHidden() {
        val hidden = prefs.getStringSet("hidden", emptySet())?.toList() ?: emptyList()
        if (hidden.isEmpty()) {
            toast("Tidak ada aplikasi tersembunyi")
            return
        }
        executor.execute {
            val all = AppLoader.load(applicationContext)
            val labels = hidden.map { p -> all.firstOrNull { it.pkg == p }?.label ?: p }
            main.post {
                if (isFinishing || isDestroyed) return@post
                val checked = BooleanArray(hidden.size) { true }
                alertBuilder(this)
                    .setTitle("Aplikasi tersembunyi")
                    .setMessage("Hapus centang untuk menampilkan aplikasi lagi.")
                    .setMultiChoiceItems(labels.toTypedArray(), checked) { _, i, isChecked -> checked[i] = isChecked }
                    .setPositiveButton("Simpan") { _, _ ->
                        val keep = HashSet<String>()
                        for (i in hidden.indices) if (checked[i]) keep.add(hidden[i])
                        prefs.edit().putStringSet("hidden", keep).apply()
                        updateHiddenDesc()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    // ---------- Pengecualian auto kolek ----------

    private fun updateAutoDesc() {
        val n = prefs.getStringSet("auto_excluded", emptySet())?.size ?: 0
        rowAutoDesc.text = if (n == 0) "Tidak ada aplikasi yang dikeluarkan dari folder otomatis"
        else "$n aplikasi dikeluarkan dari folder otomatis — ketuk untuk mengembalikan"
    }

    /** Tampilkan daftar aplikasi yang dikeluarkan dari folder otomatis; hapus centang = masukkan lagi. */
    private fun showAutoExcluded() {
        val excluded = prefs.getStringSet("auto_excluded", emptySet())?.toList() ?: emptyList()
        if (excluded.isEmpty()) {
            toast("Tidak ada aplikasi yang dikeluarkan dari folder otomatis")
            return
        }
        executor.execute {
            val all = AppLoader.load(applicationContext)
            val labels = excluded.map { p -> all.firstOrNull { it.pkg == p }?.label ?: p }
            main.post {
                if (isFinishing || isDestroyed) return@post
                val checked = BooleanArray(excluded.size) { true }
                alertBuilder(this)
                    .setTitle("Pengecualian auto kolek")
                    .setMessage("Hapus centang supaya aplikasi ikut masuk folder otomatis lagi.")
                    .setMultiChoiceItems(labels.toTypedArray(), checked) { _, i, isChecked -> checked[i] = isChecked }
                    .setPositiveButton("Simpan") { _, _ ->
                        val keep = HashSet<String>()
                        for (i in excluded.indices) if (checked[i]) keep.add(excluded[i])
                        prefs.edit().putStringSet("auto_excluded", keep).apply()
                        updateAutoDesc()
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    companion object {
        private const val REQ_WALL = 77
    }
}
