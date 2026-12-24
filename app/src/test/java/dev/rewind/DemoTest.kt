package dev.rewind

import org.junit.Assert.*
import org.junit.Test

class DemoTest {
    @Test fun comparisonGivesTheRecapRealEvidence() {
        val saves = demoCheckpoints()
        assertEquals(listOf(2, 4, 3), saves.map { it.second.panels.size })
        val recap = recap(saves.last().second, saves[1].second)
        assertTrue(recap.changes.any { "Removed" in it && "Maple House" in it })
        assertTrue(recap.changes.any { "Edited note" in it })
        assertTrue(recap.question!!.contains("$75"))
        assertEquals(3, recap.sources.size)
        assertEquals(saves.last().second, saves.last().second.arrange())
    }
}
