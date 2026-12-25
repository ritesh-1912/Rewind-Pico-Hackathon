package dev.rewind

import org.junit.Assert.*
import org.junit.Test

class DeskTest {
    @Test fun passagePreservesDirectionAndParagraphBoundaries() {
        val text = "Intro\nPlan 🚀\nLast"
        assertEquals("Plan 🚀", text.substring(text.paragraphAt(8)))
        assertEquals("Last", text.substring(text.paragraphAt(text.length)))
        assertTrue("\n".paragraphAt(0).isEmpty())
        val p = Desk.sample().panels.first().copy(body = text, reading = Reading(13, 6, 90, 12, "Review"))
        assertEquals("Plan 🚀", p.passage)
        assertTrue(runCatching { p.copy(body = "short") }.isFailure)
        assertTrue(runCatching { Reading(editorY = -1) }.isFailure)
    }

    private val sample = Desk.sample()

    @Test fun draggingAndResizingOnlyChangeOnePanel() {
        val first = sample.panels.first()
        val moved = first.frame.drag(.1f, .2f, false)
        val size = moved.drag(.05f, -.05f, true)
        val desk = sample.front(first.copy(frame = size))
        assertEquals(moved.x, size.x)
        assertEquals(moved.y, size.y)
        assertEquals(first.frame.w, moved.w)
        assertEquals(sample.panels.drop(1), desk.panels.dropLast(1))
        assertEquals(first.id, desk.panels.last().id)
    }

    @Test fun movementAndSizeRespectLimits() {
        val f = Frame(.1f, .1f, .5f, .5f)
        assertEquals(Frame(0f, .5f, .5f, .5f), f.drag(-2f, 2f, false))
        assertEquals(Frame(.1f, .1f, .3f, .9f), f.drag(-2f, 2f, true))
        assertEquals(f, f.drag(Float.NaN, 1f, true))
    }

    @Test fun draftDoesNotMutateDeskAndAnEditPreservesGeometry() {
        val draft = sample.draft(true)
        val added = sample.front(draft.copy(body = "A"))
        assertEquals(3, sample.panels.size)
        assertEquals(4, added.panels.size)
        val edited = added.front(added.panels.last().copy(body = "B"))
        assertEquals(draft.frame, edited.panels.last().frame)
        assertEquals(sample, edited.remove(draft.id))
    }

    @Test fun arrangeUsesSeparateCellsAndKeepsEveryPanelReachable() {
        var desk = Desk(emptyList())
        assertEquals(desk, desk.cycle())
        repeat(9) {
            desk = desk.front(desk.draft(false))
            val tiled = desk.arrange()
            assertEquals(desk.panels.map { it.id }, tiled.panels.map { it.id })
            if (tiled.panels.size <= 6) for (a in tiled.panels) for (b in tiled.panels) {
                if (a.id == b.id) continue
                val x = a.frame
                val y = b.frame
                assertTrue(x.x + x.w <= y.x || y.x + y.w <= x.x ||
                    x.y + x.h <= y.y || y.y + y.h <= x.y)
            }
            var rotated = tiled
            repeat(tiled.panels.size) { rotated = rotated.cycle() }
            assertEquals(tiled, rotated)
        }
    }

    @Test fun compareTwoDocumentsAboveOneNoteInAnyStackOrder() {
        val desk = sample.cycle().arrange()
        val note = desk.panels.single { it.note }
        val docs = desk.panels.filterNot { it.note }
        assertTrue(docs.all { it.frame.y + it.frame.h < note.frame.y })
        assertTrue(docs[0].frame.x + docs[0].frame.w < docs[1].frame.x)
        assertTrue(note.frame.w > docs[0].frame.w)
        assertEquals(sample.cycle().panels.map { it.id }, desk.panels.map { it.id })
        assertEquals(desk, desk.arrange())
    }
}
