package dev.rewind

import org.junit.Assert.*
import org.junit.Test

class PositionTest {
    @Test fun dragUsesAvailableTravel() {
        assertEquals(Position(.75f, .25f), Position().moved(25f, -50f, 100f, 200f))
    }

    @Test fun dragCannotLosePanelBeyondEdges() {
        assertEquals(Position(0f, 1f), Position().moved(-900f, 300f, 100f, 100f))
        assertEquals(Position(1f, 0f), Position().moved(900f, -300f, 100f, 100f))
    }

    @Test fun noSpaceOrInvalidInputKeepsPosition() {
        val pos = Position(.1f, .9f)
        assertEquals(pos, pos.moved(12f, 10f, 0f, 0f))
        assertEquals(pos, pos.moved(Float.NaN, Float.POSITIVE_INFINITY, 100f, 100f))
    }

    @Test fun savedCoordinatesArePreserved() {
        assertEquals(Position(.15741818f, .17774162f), decodePosition("v1,0.15741818,0.17774162"))
        assertEquals(Position(1f, 0f), decodePosition("v1,1,0"))
    }

    @Test fun invalidSavesFallBackToCenter() {
        for (bad in listOf(null, "", "v2,1,0", "v1,0", "v1,NaN,0", "v1,1.01,0",
            "v1,0,-1", "v1,0,1,2", "v1,0,nope")) {
            assertNull(decodePosition(bad))
        }
    }
}
