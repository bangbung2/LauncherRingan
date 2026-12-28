package com.ringan.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class PickerFilterTest {

    private fun app(pkg: String, label: String) = AppEntry(pkg, "$pkg.Main", label, 0L)

    private val apps = listOf(
        app("com.whatsapp", "WhatsApp"),
        app("com.instagram.android", "Instagram"),
        app("com.gojek.app", "Gojek"),
        app("com.spotify.music", "Spotify")
    )

    @Test
    fun hidesAppsAlreadyInCollection() {
        val out = PickerFilter.apply(apps, "", setOf("com.whatsapp", "com.gojek.app"))
        assertEquals(listOf("com.instagram.android", "com.spotify.music"), out.map { it.pkg })
    }

    @Test
    fun searchIsCaseInsensitiveAndPartial() {
        assertEquals(listOf("com.instagram.android"), PickerFilter.apply(apps, "  INSTA ", emptySet()).map { it.pkg })
        assertEquals(listOf("com.gojek.app", "com.spotify.music"), PickerFilter.apply(apps, "o", emptySet()).map { it.pkg })
    }

    @Test
    fun searchAndExcludeCombine() {
        assertEquals(emptyList<String>(), PickerFilter.apply(apps, "whats", setOf("com.whatsapp")).map { it.pkg })
    }

    @Test
    fun blankSearchKeepsEverything() {
        assertEquals(apps.size, PickerFilter.apply(apps, "   ", emptySet()).size)
    }

    @Test
    fun collectionSearchMatchesLabelAndPackage() {
        assertEquals(listOf("com.spotify.music"), PickerFilter.search(apps, "SPOT", byPackage = true).map { it.pkg })
        assertEquals(listOf("com.gojek.app"), PickerFilter.search(apps, "gojek", byPackage = true).map { it.pkg })
        assertEquals(
            listOf("com.instagram.android"),
            PickerFilter.search(apps, "instagram.android", byPackage = true).map { it.pkg }
        )
        assertEquals(apps.size, PickerFilter.search(apps, "   ", byPackage = true).size)
    }

    @Test
    fun collectionSearchWithoutPackageFlagIgnoresPackageName() {
        assertEquals(emptyList<String>(), PickerFilter.search(apps, "spotify.music").map { it.pkg })
    }
}
