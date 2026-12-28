package com.ringan.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class DockStoreTest {

    @Test
    fun emptyBecomesFiveBlankSlots() {
        assertEquals(listOf("", "", "", "", ""), DockStore.parse(null))
        assertEquals(listOf("", "", "", "", ""), DockStore.parse(""))
    }

    @Test
    fun roundTripKeepsKeys() {
        val slots = listOf(
            "app:com.whatsapp", "", "folder:m:c_123", "folder:a:Sosial & Chat", "folder:a:w:google"
        )
        assertEquals(slots, DockStore.parse(DockStore.serialize(slots)))
    }

    @Test
    fun alwaysFiveSlotsPadAndTruncate() {
        assertEquals(5, DockStore.parse("app:a\napp:b").size)
        val more = DockStore.parse("app:1\napp:2\napp:3\napp:4\napp:5\napp:6\napp:7")
        assertEquals(5, more.size)
        assertEquals("app:5", more.last())
    }

    @Test
    fun prefixWithoutValueIsBlank() {
        assertEquals(listOf("", "", "", "", ""), DockStore.parse("app:\nfolder:\n\n\n"))
    }

    @Test
    fun serializeAlwaysFiveLines() {
        assertEquals("app:x\n\n\n\n", DockStore.serialize(listOf("app:x")))
    }
}
