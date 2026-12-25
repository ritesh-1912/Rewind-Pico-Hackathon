package dev.rewind

import org.junit.Assert.*
import org.junit.Test

class HistoryTest : Archive {
    private val a = Desk.sample()
    private val b = a.cycle()
    private val desks = mutableListOf(a, b)
    private val entries = mutableListOf(Checkpoint(0, "A", 10, 3), Checkpoint(1, "B", 20, 3))
    private val current = Session(History(entries.toList(), 1, null), b)
    override fun delete(id: Long) { entries.removeAll { it.id == id } }

    @Test fun deletionProtectsRecoveryAndLeavesSavedBaselineAlone() {
        val restored = change(current, b, Operation.Restore(0))
        for (id in listOf(0L, 1L, 99L)) {
            assertTrue(runCatching { change(restored, a, Operation.Delete(id)) }.isFailure)
        }
        val after = change(current, a, Operation.Delete(0))
        assertEquals(b, after.desk)
        assertEquals(listOf(1L), after.history.entries.map { it.id })
    }

    @Test fun centerKeepsSizeAndOtherPanels() {
        val centered = a.recenter()
        assertEquals(a.panels.dropLast(1), centered.panels.dropLast(1))
        val frame = centered.panels.last().frame
        assertEquals(.5f, frame.y + frame.h / 2, .0001f)
        assertEquals(.5f, frame.x + frame.w / 2, .0001f)
        assertEquals(a.panels.last().frame.h, frame.h)
        assertEquals(centered, centered.recenter())
    }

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

    @Test fun failedRecoveryWriteAbortsRestore() {
        val unavailable = object : Archive by this {
            override fun append(name: String, desk: Desk): Long = throw java.io.IOException("Disk full")
        }
        val working = b.remove(2)
        val result = runCatching { unavailable.change(current, working, Operation.Restore(0)) }
        assertTrue(result.exceptionOrNull() is java.io.IOException)
        assertEquals(b, current.desk)
        assertEquals(2, desks.size)
    }

    @Test fun corruptDestinationIsRejectedBeforeRecoveryWrite() {
        val corrupt = object : Archive by this {
            override fun read(id: Long): Desk = throw IllegalArgumentException("Invalid frame")
        }
        assertTrue(runCatching { corrupt.change(current, b.remove(1), Operation.Restore(0)) }.isFailure)
        assertEquals(2, desks.size)
    }

    @Test fun savingAfterRestoreKeepsUndoAndBothVersions() {
        val restored = change(current, b, Operation.Restore(0))
        val newDesk = a.remove(3)
        val saved = change(restored, newDesk, Operation.Save("Shortlist"))
        assertEquals(b, change(saved, newDesk, Operation.Undo).desk)
        assertEquals(newDesk, read(2))
        assertEquals(a, read(0))
    }
}
