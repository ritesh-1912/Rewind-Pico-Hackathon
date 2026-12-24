package dev.rewind

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionTest {
    @Test fun bothDirectionsKeepContentVisible() {
        assertEquals(0f, surfaceOpacity(0f), 0f)
        assertEquals(1f, surfaceOpacity(1f), 0f)
        for (frame in 0..1000) {
            val progress = frame / 1000f
            val incoming = surfaceOpacity(progress)
            val outgoing = surfaceOpacity(1f - progress)
            // Alpha compositing leaves at most 12% of the room behind overlapping surfaces.
            assertTrue((1f - incoming) * (1f - outgoing) <= .12f)
        }
    }
}
