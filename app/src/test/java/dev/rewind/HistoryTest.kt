package dev.rewind

import org.junit.Assert.*
import org.junit.Test

class HistoryTest : Archive {
    private val a = Desk.sample()
    private val b = a.cycle()
    private val desks = mutableListOf(a, b)
    private val entries = mutableListOf(Checkpoint(0, "A", 10, 3), Checkpoint(1, "B", 20, 3))
    private val current = Session(History(entries.toList(), 1, null), b)
    override fun listEntries() = entries.toList()
    override fun read(id: Long) = desks[id.toInt()]
    override fun append(name: String, desk: Desk): Long {
        val id = desks.size.toLong()
        entries.add(Checkpoint(id, name, 30, desk.panels.size))
        desks.add(desk)
        return id
    }

    @Test fun repeatedNamesKeepBothVersions() {
        val saved = change(current, a, Operation.Save("  B  "))
        assertEquals("B", entries.last().name)
        assertEquals(2L, saved.history.active)
        assertEquals(b, read(1))
        assertEquals(a, read(2))
    }

    @Test fun restoreAndUndoReuseExistingSaves() {
        val restored = change(current, b, Operation.Restore(0))
        assertEquals(a, restored.desk)
        assertEquals(current, change(restored, a, Operation.Undo))
        assertEquals(2, desks.size)
    }

    @Test fun protectsUnsavedChangesOnBothSides() {
        val dirty = b.remove(1)
        val restored = change(current, dirty, Operation.Restore(0))
        val after = a.remove(2)
        val undone = change(restored, after, Operation.Undo)
        assertEquals(dirty, undone.desk)
        assertEquals(after, desks.last())
        assertNull(undone.history.undo)
    }

    @Test fun invalidActionsLeaveHistoryAlone() {
        for (bad in listOf(Operation.Restore(99), Operation.Undo, Operation.Save("  "))) {
            assertTrue(runCatching { change(current, a, bad) }.isFailure)
        }
        assertEquals(2, desks.size)
    }
}
