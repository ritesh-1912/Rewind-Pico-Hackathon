package dev.rewind

import org.junit.Assert.*
import org.junit.Test

class TimelineTest {
    private fun history(n: Int, active: Long?) = History(
        (n downTo 1).map { Checkpoint(it.toLong(), "Same name", 1L, 3) }, active, null
    )

    @Test fun selectsByIdAndLeavesHistoryUntouched() {
        val source = history(6, 2)
        val timeline = Timeline(source)
        assertEquals(1, timeline.start)
        assertEquals(3L, timeline.saves[timeline.step(timeline.start, 1)].id)
        assertEquals(1L, timeline.saves[timeline.step(timeline.start, -1)].id)
        assertEquals(history(6, 2), source)
    }

    @Test fun emptyAndSingleSaveHaveNoNeighbors() {
        for (count in 0..1) {
            val t = Timeline(history(count, null))
            assertEquals(count - 1, t.start)
            assertEquals(t.start, t.step(t.start, 1))
            assertEquals(t.start, t.step(t.start, -1))
            assertEquals(count, t.markers(t.start).count())
        }
    }

    @Test fun longHistoryKeepsSelectedMarkerVisibleAtBothEnds() {
        val t = Timeline(history(100, null))
        assertEquals(99, t.start)
        for (i in t.saves.indices) {
            val marks = t.markers(i)
            assertTrue(i in marks)
            assertEquals(9, marks.count())
            assertTrue(marks.all { it in t.saves.indices })
        }
        assertEquals(0, t.step(0, -1))
        assertEquals(99, t.step(99, 1))
    }
}
