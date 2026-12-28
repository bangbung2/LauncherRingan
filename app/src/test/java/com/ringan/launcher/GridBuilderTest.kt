package com.ringan.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GridBuilderTest {

    private fun app(label: String, pkg: String, install: Long = 0L) =
        AppEntry(pkg, "$pkg.MainActivity", label, install)

    private val sample = listOf(
        app("WhatsApp", "com.whatsapp", 10),
        app("Telegram", "org.telegram.messenger", 20),
        app("Mobile Legends: Bang Bang", "com.mobile.legends", 30),
        app("Free Fire MAX", "com.dts.freefiremax", 40),
        app("YouTube", "com.google.android.youtube", 50),
        app("YouTube Music", "com.google.android.apps.youtube.music", 60),
        app("Google Maps", "com.google.android.apps.maps", 70),
        app("Gojek", "com.gojek.app", 80),
        app("Grab", "com.grab.taxi", 90),
        app("Gmail", "com.google.android.gm", 100),
        app("Google", "com.google.android.googlequicksearchbox", 110),
        app("Google Drive", "com.google.android.apps.docs", 120),
        app("Google Translate", "com.google.android.apps.translate", 130),
        app("Google Opinion Rewards", "com.google.android.apps.paidtasks", 140),
        app("Google Authenticator", "com.google.android.apps.authenticator2", 150),
        app("Kamera", "com.sec.android.app.camera", 160),
        app("Galeri", "com.sec.android.gallery3d", 170),
        app("Pengaturan", "com.android.settings", 180),
        app("Kalkulator", "com.android.calculator2", 190),
        app("Spotify", "com.spotify.music", 200),
        app("Netflix", "com.netflix.mediaclient", 210),
        app("myBCA", "com.bca.mybca", 220),
        app("BRImo", "id.co.bri.brimo", 230),
        app("Tokopedia", "com.tokopedia.tokopedia", 240),
        app("Shopee", "com.shopee.id", 250),
        app("WhatsApp Business", "com.whatsapp.w4b", 260),
        app("Telepon", "com.android.dialer", 270),
        app("Kontak", "com.android.contacts", 280)
    )

    @Test
    fun categoriesAreSensible() {
        val byLabel = sample.associateBy { it.label }
        assertEquals("Sosial & Chat", AutoCollect.categoryOf(byLabel["WhatsApp"]!!))
        assertEquals("Sosial & Chat", AutoCollect.categoryOf(byLabel["Telegram"]!!))
        assertEquals("Game", AutoCollect.categoryOf(byLabel["Mobile Legends: Bang Bang"]!!))
        assertEquals("Game", AutoCollect.categoryOf(byLabel["Free Fire MAX"]!!))
        assertEquals("Streaming & TV", AutoCollect.categoryOf(byLabel["YouTube"]!!))
        assertEquals("Musik & Audio", AutoCollect.categoryOf(byLabel["YouTube Music"]!!))
        assertEquals("Transportasi", AutoCollect.categoryOf(byLabel["Google Maps"]!!))
        assertEquals("Transportasi", AutoCollect.categoryOf(byLabel["Gojek"]!!))
        assertEquals("Produktivitas", AutoCollect.categoryOf(byLabel["Gmail"]!!))
        assertEquals("Foto & Video", AutoCollect.categoryOf(byLabel["Kamera"]!!))
        assertEquals("Foto & Video", AutoCollect.categoryOf(byLabel["Galeri"]!!))
        assertEquals("Keuangan", AutoCollect.categoryOf(byLabel["myBCA"]!!))
        assertEquals("Keuangan", AutoCollect.categoryOf(byLabel["BRImo"]!!))
        assertEquals("Belanja", AutoCollect.categoryOf(byLabel["Tokopedia"]!!))
        assertEquals("Belanja", AutoCollect.categoryOf(byLabel["Shopee"]!!))
        assertEquals("Musik & Audio", AutoCollect.categoryOf(byLabel["Spotify"]!!))
        assertEquals("Streaming & TV", AutoCollect.categoryOf(byLabel["Netflix"]!!))
        assertEquals("Utilitas", AutoCollect.categoryOf(byLabel["Kalkulator"]!!))
        assertEquals("Utilitas", AutoCollect.categoryOf(byLabel["Pengaturan"]!!))
        // Tidak boleh asal cocok: "Play Store" bukan Game, "Online" bukan "Line"
        assertNull(AutoCollect.categoryOf(app("Google Play Store", "com.android.vending")))
        assertEquals("Sosial & Chat", AutoCollect.categoryOf(app("Line", "jp.naver.line.android")))
        assertEquals("Belanja", AutoCollect.categoryOf(app("Online Shop", "com.example.onlineshop")))
    }

    @Test
    fun autoCollectMakesFoldersAndNoEmptyPages() {
        val items = GridBuilder.build(sample, emptySet(), autoCollect = true, autoSort = true, collections = emptyList(), query = "")
        val folders = items.filterIsInstance<GridItem.Folder>()
        val names = folders.map { it.name }.toSet()
        assertTrue("Sosial & Chat" in names)
        assertTrue("Game" in names)
        assertTrue("Transportasi" in names)
        assertTrue("Keuangan" in names)
        assertTrue("Belanja" in names)
        assertTrue("Google" in names) // sisa aplikasi Google yang tidak masuk kategori

        // Anggota folder tidak muncul dua kali sebagai aplikasi lepas
        val loose = items.filterIsInstance<GridItem.App>().map { it.app.pkg }.toSet()
        for (f in folders) for (a in f.apps) assertFalse(a.pkg in loose)

        // Setiap aplikasi terlihat tepat satu kali (di folder atau lepas)
        val all = (loose + folders.flatMap { f -> f.apps.map { it.pkg } })
        assertEquals(sample.size, all.size)
        assertEquals(sample.size, all.toSet().size)

        // Urut abjad: folder A-Z di depan, lalu aplikasi A-Z
        val folderNames = items.filterIsInstance<GridItem.Folder>().map { it.name.lowercase() }
        assertEquals(folderNames.sorted(), folderNames)
        val appNames = items.filterIsInstance<GridItem.App>().map { it.name.lowercase() }
        assertEquals(appNames.sorted(), appNames)
        val firstAppIdx = items.indexOfFirst { it is GridItem.App }
        val lastFolderIdx = items.indexOfLast { it is GridItem.Folder }
        assertTrue(lastFolderIdx < firstAppIdx)

        // Halaman: chunk(pageSize) tidak pernah berisi halaman kosong
        for (pageSize in listOf(4, 5, 8, 12, 20, 35)) {
            val pages = items.chunked(pageSize)
            assertEquals((items.size + pageSize - 1) / pageSize, pages.size)
            assertTrue(pages.all { it.isNotEmpty() })
        }
    }

    @Test
    fun sortOffPutsFoldersFirstThenNewestInstalled() {
        val items = GridBuilder.build(sample, emptySet(), autoCollect = true, autoSort = false, collections = emptyList(), query = "")
        val firstAppIdx = items.indexOfFirst { it is GridItem.App }
        val lastFolderIdx = items.indexOfLast { it is GridItem.Folder }
        assertTrue(lastFolderIdx < firstAppIdx)
        val apps = items.filterIsInstance<GridItem.App>().map { it.app.firstInstall }
        assertEquals(apps.sortedDescending(), apps)
    }

    @Test
    fun hiddenAppsDisappearEverywhere() {
        val items = GridBuilder.build(sample, setOf("com.whatsapp"), true, true, emptyList(), "")
        val pkgs = items.flatMap { it -> if (it is GridItem.Folder) it.apps.map { a -> a.pkg } else listOf((it as GridItem.App).app.pkg) }
        assertFalse("com.whatsapp" in pkgs)
        assertEquals(sample.size - 1, pkgs.size)
    }

    @Test
    fun searchIsFlatAndIncludesAppsInsideFolders() {
        val items = GridBuilder.build(sample, emptySet(), true, true, emptyList(), "go")
        assertTrue(items.all { it is GridItem.App })
        val labels = items.map { it.name }
        assertTrue(labels.any { it.contains("Google", ignoreCase = true) })
        assertTrue(labels.any { it.contains("Gojek", ignoreCase = true) })
        // "Google" muncul di hasil walau di layar utama dia ada di folder
        assertTrue(labels.contains("Google"))
    }

    @Test
    fun manualCollectionWinsOverAutoCollect() {
        val manual = listOf(Collection("c_1", "Kerja", listOf("com.whatsapp", "com.google.android.gm")))
        val items = GridBuilder.build(sample, emptySet(), true, true, manual, "")
        val kerja = items.filterIsInstance<GridItem.Folder>().first { it.name == "Kerja" }
        assertEquals(setOf("com.whatsapp", "com.google.android.gm"), kerja.apps.map { it.pkg }.toSet())
        assertFalse(kerja.auto)
        // WhatsApp tidak ikut folder Sosial & Chat lagi
        val sosial = items.filterIsInstance<GridItem.Folder>().firstOrNull { it.name == "Sosial & Chat" }
        assertNotNull(sosial)
        assertFalse(sosial!!.apps.any { it.pkg == "com.whatsapp" })
        assertTrue(sosial.apps.any { it.pkg == "org.telegram.messenger" })
    }

    @Test
    fun autoExcludedAppsBecomeStandalone() {
        val excluded = setOf("com.whatsapp", "com.spotify.music")
        val items = GridBuilder.build(sample, emptySet(), true, true, emptyList(), "", excluded)
        val loose = items.filterIsInstance<GridItem.App>().map { it.app.pkg }
        assertTrue("com.whatsapp" in loose)
        assertTrue("com.spotify.music" in loose)
        val folders = items.filterIsInstance<GridItem.Folder>()
        assertTrue(folders.none { f -> f.apps.any { it.pkg in excluded } })
        // Setiap aplikasi tetap tampil tepat satu kali (di folder atau lepas)
        val all = loose + folders.flatMap { f -> f.apps.map { it.pkg } }
        assertEquals(sample.size, all.size)
        assertEquals(sample.size, all.toSet().size)
    }

    @Test
    fun autoExcludedAppAlsoLeavesWordGroup() {
        val items = GridBuilder.build(
            sample, emptySet(), true, true, emptyList(), "",
            setOf("com.google.android.googlequicksearchbox")
        )
        val loose = items.filterIsInstance<GridItem.App>().map { it.app.pkg }
        assertTrue("com.google.android.googlequicksearchbox" in loose)
        assertNull(items.filterIsInstance<GridItem.Folder>().firstOrNull { it.name == "Google" })
    }

    @Test
    fun autoExcludedIgnoredWhenAutoCollectOff() {
        val items = GridBuilder.build(sample, emptySet(), false, true, emptyList(), "", setOf("com.whatsapp"))
        assertTrue(items.all { it is GridItem.App })
        assertEquals(sample.size, items.size)
    }

    // ---------- anggota tambahan pilihan pengguna (auto_extra) ----------

    private fun allVisiblePkgs(items: List<GridItem>): List<String> =
        items.filterIsInstance<GridItem.App>().map { it.app.pkg } +
            items.filterIsInstance<GridItem.Folder>().flatMap { f -> f.apps.map { it.pkg } }

    @Test
    fun extraAppJoinsAutoFolderAndAppearsOnce() {
        val items = GridBuilder.build(
            sample, emptySet(), true, true, emptyList(), "", emptySet(),
            mapOf("a:Sosial & Chat" to listOf("com.android.dialer"))
        )
        val sosial = items.filterIsInstance<GridItem.Folder>().first { it.id == "a:Sosial & Chat" }
        assertTrue(sosial.apps.any { it.pkg == "com.android.dialer" })
        assertTrue(items.filterIsInstance<GridItem.App>().none { it.app.pkg == "com.android.dialer" })
        val all = allVisiblePkgs(items)
        assertEquals(sample.size, all.size)
        assertEquals(sample.size, all.toSet().size)
    }

    @Test
    fun extraAppMovesOutOfItsNaturalFolder() {
        val items = GridBuilder.build(
            sample, emptySet(), true, true, emptyList(), "", emptySet(),
            mapOf("a:Game" to listOf("com.spotify.music"))
        )
        val game = items.filterIsInstance<GridItem.Folder>().first { it.name == "Game" }
        assertTrue(game.apps.any { it.pkg == "com.spotify.music" })
        val musik = items.filterIsInstance<GridItem.Folder>().firstOrNull { it.name == "Musik & Audio" }
        assertTrue(musik == null || musik.apps.none { it.pkg == "com.spotify.music" })
    }

    @Test
    fun extraCreatesFolderWhenMissingAndNameIsReadable() {
        val items = GridBuilder.build(
            sample, emptySet(), true, true, emptyList(), "", emptySet(),
            mapOf("a:Hiburan" to listOf("com.android.dialer"))
        )
        val f = items.filterIsInstance<GridItem.Folder>().firstOrNull { it.id == "a:Hiburan" }
        assertNotNull(f)
        assertEquals("Hiburan", f!!.name)
        assertTrue(f.auto)
        assertEquals(listOf("com.android.dialer"), f.apps.map { it.pkg })
        assertEquals("Google", GridBuilder.autoFolderName("a:w:google"))
    }

    @Test
    fun manualCollectionStillWinsOverExtra() {
        val manual = listOf(Collection("c_1", "Kerja", listOf("com.android.dialer")))
        val items = GridBuilder.build(
            sample, emptySet(), true, true, manual, "", emptySet(),
            mapOf("a:Sosial & Chat" to listOf("com.android.dialer"))
        )
        val kerja = items.filterIsInstance<GridItem.Folder>().first { it.id == "m:c_1" }
        assertTrue(kerja.apps.any { it.pkg == "com.android.dialer" })
        val sosial = items.filterIsInstance<GridItem.Folder>().first { it.id == "a:Sosial & Chat" }
        assertTrue(sosial.apps.none { it.pkg == "com.android.dialer" })
    }

    @Test
    fun autoSortKeepsFoldersOnTheFirstPage() {
        val items = GridBuilder.build(sample, emptySet(), true, true, emptyList(), "")
        // Semua folder harus mendahului aplikasi lepas...
        val firstAppIdx = items.indexOfFirst { it is GridItem.App }
        val lastFolderIdx = items.indexOfLast { it is GridItem.Folder }
        assertTrue(lastFolderIdx < firstAppIdx)
        // ...dan semuanya muat di halaman pertama (20 sel = 4x5)
        val pageSize = 20
        val firstPage = items.take(pageSize)
        val totalFolders = items.count { it is GridItem.Folder }
        assertTrue(totalFolders <= pageSize)
        assertEquals(totalFolders, firstPage.count { it is GridItem.Folder })
    }
}
