package com.ringan.launcher

/** Isi satu sel di layar utama: aplikasi tunggal atau folder koleksi. */
sealed class GridItem {
    abstract val name: String
    abstract val key: String

    data class App(val app: AppEntry) : GridItem() {
        override val name: String get() = app.label
        override val key: String get() = "app:" + app.pkg
    }

    data class Folder(
        val id: String,
        override val name: String,
        val apps: List<AppEntry>,
        val auto: Boolean
    ) : GridItem() {
        override val key: String get() = "folder:" + id
    }
}
