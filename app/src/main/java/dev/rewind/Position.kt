package dev.rewind

// Fractions of the available travel keep the whole panel reachable on resize.
data class Position(val x: Float = .5f, val y: Float = .5f) {
    fun moved(dx: Float, dy: Float, travelX: Float, travelY: Float) = Position(
        axis(x, dx, travelX), axis(y, dy, travelY)
    )

    private fun axis(value: Float, delta: Float, travel: Float) =
        if (travel > 0f && delta.isFinite()) (value + delta / travel).coerceIn(0f, 1f)
        else value
}
