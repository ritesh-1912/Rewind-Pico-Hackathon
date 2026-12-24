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

// Give the incoming content a head start before dimming the outgoing layer.
internal fun surfaceOpacity(amount: Float) = (amount * 1.32f).coerceIn(0f, 1f)

internal fun insideTarget(x: Float, y: Float, width: Int, height: Int) =
    x >= 0f && y >= 0f && x < width && y < height
