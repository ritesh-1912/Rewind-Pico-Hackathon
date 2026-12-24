package dev.rewind

import org.junit.Assert.*
import org.junit.Test

class RecapTest {
    private val desk = Desk.sample()
    @Test fun ignoresFutureSavesAndDuplicateNames() {
        val entries = (4L downTo 1L).map { Checkpoint(it, "Same", 0, 3) }
        assertEquals(2L, History(entries, 3, null).previous()?.id)
        assertNull(History(entries, 1, null).previous())
        assertNull(History(entries, null, null).previous())
    }
    @Test fun distinguishesChangesFromRearrangement() {
        val updated = desk.remove(1).front(desk.panels.last().copy(body = "Call today"))
        val result = recap(updated, desk)
        assertEquals(listOf("Edited note “Apartment shortlist”", "Removed “Riverside”"), result.changes)
        assertTrue(result.sources.none { it.title == "Riverside" })
        assertTrue(recap(desk, updated).changes.any { it.startsWith("Added document") })
        assertTrue(recap(desk.cycle(), desk).changes.single().startsWith("Only the layout"))
    }
    @Test fun retainsQuestionAndRejectsUncitedClaims() {
        val r = recap(desk, null)
        assertEquals(desk.panels.last().body, r.question)
        val good = Brief("Comparing apartments", "Check the $75 threshold", listOf(1))
        assertEquals(good, r.checked(good))
        assertEquals(good, r.checked(good.copy(next = good.next + " (ref:1)")))
        assertNull(r.checked(good.copy(next = "Pay $1 (ref:1)")))
        assertNull(r.checked(good.copy(refs = listOf(45))))
        assertNull(r.checked(good.copy(next = "Pay $99")))
        assertNull(r.checked(good.copy(refs = emptyList())))
    }
    @Test fun legacyIdReuseAcrossPanelTypesIsAddAndRemove() {
        val previous = desk.front(desk.panels.first().copy(note = true, title = "Old note"))
        val changes = recap(desk, previous).changes
        assertEquals(listOf("Added document “Riverside”", "Removed “Old note”"), changes)
    }
    @Test fun laterFeeCannotLeakIntoEarlierSummary() {
        val confirmed = desk.front(desk.panels[1].copy(body = "Parking confirmed at $85"))
        val earlier = recap(desk, null)
        val later = recap(confirmed, desk)
        assertFalse(earlier.sources.any { "$85" in it.text })
        assertTrue(later.sources.any { "$85" in it.text })
        assertEquals(listOf("Edited document “Oak Court”"), later.changes)
    }
    @Test fun limitsContextAndHandlesEmptyDesk() {
        assertTrue(recap(Desk(emptyList()), null).sources.isEmpty())
        val panels = (1..20).map { desk.panels.first().copy(id = it, body = "x".repeat(1000)) }
        val r = recap(Desk(panels), null)
        assertEquals(8, r.sources.size)
        assertTrue(r.sources.all { it.text.length <= 400 })
    }
}
