package com.ringan.launcher

import java.text.Collator
import java.util.Locale

/** Menyusun daftar sel layar utama dari aplikasi + koleksi + pengaturan. */
object GridBuilder {

    fun build(
        all: List<AppEntry>,
        hidden: Set<String>,
        autoCollect: Boolean,
        autoSort: Boolean,
        collections: List<Collection>,
        query: String,
        autoExcluded: Set<String> = emptySet(),
        autoExtra: Map<String, List<String>> = emptyMap()
    ): List<GridItem> {
        val visible = all.filter { it.pkg !in hidden }
        val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.PRIMARY }
        val byName = Comparator<GridItem> { a, b -> collator.compare(a.name, b.name) }

        // Mode pencarian: hasil datar (termasuk isi folder), diurutkan A-Z.
        if (query.isNotBlank()) {
            val q = query.lowercase()
            return visible
                .filter { it.labelLower.contains(q) || it.pkg.lowercase().contains(q) }
                .map { GridItem.App(it) }
                .sortedWith(byName)
        }

        val manualMembers = HashSet<String>()
        for (c in collections) manualMembers.addAll(c.apps)

        val folders = ArrayList<GridItem.Folder>()
        for (c in collections) {
            val members = visible.filter { it.pkg in c.apps }
                .sortedWith(compareBy(collator) { it.label })
            folders.add(GridItem.Folder("m:" + c.id, c.name, members, false))
        }

        val leftover = visible.filter { it.pkg !in manualMembers }
        val standalone = ArrayList<AppEntry>()

        if (autoCollect) {
            // Aplikasi yang ditambahkan pengguna ke sebuah folder otomatis (auto_extra): pkg -> id folder.
            val extraOwner = HashMap<String, String>()
            for ((fid, list) in autoExtra) for (p in list) extraOwner[p] = fid
            val extraMembers = LinkedHashMap<String, ArrayList<AppEntry>>()

            val byCat = LinkedHashMap<String, ArrayList<AppEntry>>()
            val rest = ArrayList<AppEntry>()
            for (a in leftover) {
                // Aplikasi yang sudah dikeluarkan pengguna dari folder otomatis tetap jadi aplikasi biasa.
                if (a.pkg in autoExcluded) {
                    standalone.add(a)
                    continue
                }
                val owner = extraOwner[a.pkg]
                if (owner != null) {
                    extraMembers.getOrPut(owner) { ArrayList() }.add(a)
                    continue
                }
                val cat = AutoCollect.categoryOf(a)
                if (cat != null) byCat.getOrPut(cat) { ArrayList() }.add(a) else rest.add(a)
            }
            for ((cat, list) in byCat) {
                if (list.size >= 2) {
                    list.sortWith(compareBy(collator) { it.label })
                    folders.add(GridItem.Folder("a:" + cat, cat, list, true))
                } else {
                    standalone.addAll(list)
                }
            }

            val byWord = LinkedHashMap<String, ArrayList<AppEntry>>()
            for (a in rest) {
                val w = AutoCollect.firstWord(a.label)
                if (w != null) byWord.getOrPut(w) { ArrayList() }.add(a) else standalone.add(a)
            }
            for ((w, list) in byWord) {
                if (list.size >= 3) {
                    list.sortWith(compareBy(collator) { it.label })
                    val name = w.substring(0, 1).uppercase(Locale.getDefault()) + w.substring(1)
                    folders.add(GridItem.Folder("a:w:" + w, name, list, true))
                } else {
                    standalone.addAll(list)
                }
            }

            // Gabungkan anggota tambahan pilihan pengguna ke folder otomatis tujuannya.
            for ((fid, extra) in extraMembers) {
                val idx = folders.indexOfFirst { it.id == fid && it.auto }
                if (idx >= 0) {
                    val f = folders[idx]
                    val merged = (f.apps + extra).distinctBy { it.pkg }
                        .sortedWith(compareBy(collator) { it.label })
                    folders[idx] = f.copy(apps = merged)
                } else {
                    val name = autoFolderName(fid)
                    folders.add(
                        GridItem.Folder(
                            fid, name,
                            extra.distinctBy { it.pkg }.sortedWith(compareBy(collator) { it.label }),
                            true
                        )
                    )
                }
            }
        } else {
            standalone.addAll(leftover)
        }

        return if (autoSort) {
            // Urut abjad: folder/koleksi selalu di depan (tetap di halaman awal), lalu aplikasi A-Z.
            folders.sortedWith(byName) + standalone.map { GridItem.App(it) }.sortedWith(byName)
        } else {
            // Urutan bawaan: folder di depan (A-Z), lalu aplikasi terbaru dipasang lebih dulu.
            folders.sortedWith(byName) + standalone.sortedByDescending { it.firstInstall }.map { GridItem.App(it) }
        }
    }

    /** Nama folder otomatis dari id-nya: "a:Sosial & Chat" -> "Sosial & Chat", "a:w:google" -> "Google". */
    fun autoFolderName(folderId: String): String {
        if (folderId.startsWith("a:w:")) {
            val w = folderId.removePrefix("a:w:")
            return if (w.isEmpty()) w else w.substring(0, 1).uppercase(Locale.getDefault()) + w.substring(1)
        }
        return folderId.removePrefix("a:")
    }
}
