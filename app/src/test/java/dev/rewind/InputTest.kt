package dev.rewind

import org.junit.Assert.*
import org.junit.Test

class InputTest {
    @Test fun adjacentTargetsDoNotShareAnEdge() {
        assertTrue(insideTarget(0f, 0f, 64, 64))
        assertTrue(insideTarget(63.9f, 63.9f, 64, 64))
        assertFalse(insideTarget(64f, 28f, 64, 64))
        assertFalse(insideTarget(28f, 64f, 64, 64))
        assertFalse(insideTarget(-1f, 1f, 64, 64))
        assertFalse(insideTarget(Float.NaN, 1f, 64, 64))
    }
}
