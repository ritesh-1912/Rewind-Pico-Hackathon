package dev.rewind

import androidx.compose.runtime.withFrameNanos

// One clock for position, depth and rotation so the surfaces travel together.
internal suspend fun travel(durationMs: Int, update: (Float) -> Unit) {
    val start = withFrameNanos { it }
    do {
        val t = ((withFrameNanos { it } - start) / (durationMs * 1_000_000f)).coerceIn(0f, 1f)
        update(t * t * (3 - 2 * t))
    } while (t < 1f)
}
