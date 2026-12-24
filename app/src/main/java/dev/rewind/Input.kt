package dev.rewind

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

// Keep Compose click semantics and scrolling. Reject a release that wandered
// outside the visible target, even if the pointer moved back before lifting.
internal fun Modifier.deskTap(enabled: Boolean = true, target: Any = Unit, onClick: () -> Unit) = composed {
    var pressed by remember { mutableStateOf(false) }
    this.drawWithContent {
        drawContent()
        if (pressed) drawRoundRect(mint.copy(alpha = .26f), cornerRadius = CornerRadius(28.dp.toPx()))
    }.pointerInput(enabled, target) {
        try {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                var valid = enabled && !down.isConsumed && insideTarget(down.position.x, down.position.y, size.width, size.height)
                pressed = valid
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val p = event.changes.firstOrNull { it.id == down.id } ?: break
                    valid = valid && !p.isConsumed && event.changes.size == 1 &&
                        insideTarget(p.position.x, p.position.y, size.width, size.height) &&
                        (p.position - down.position).getDistance() <= viewConfiguration.touchSlop
                    pressed = valid && p.pressed
                    if (!p.pressed && !valid) p.consume()
                } while (p.pressed)
                pressed = false
            }
        } finally {
            pressed = false
        }
    }.clickable(enabled = enabled, onClick = onClick)
}
