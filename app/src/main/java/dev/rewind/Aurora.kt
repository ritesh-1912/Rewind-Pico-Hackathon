package dev.rewind

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

internal val mint = Color(0xff98ffda)
internal val ink = Color(0xff111520)
internal val muted = Color(0xffd0d6e6)
internal val amber = Color(0xffffd398)
internal val violet = Color(0xffd8baff)
internal val slate = Color(0xff353847)

internal fun Modifier.glass(accent: Color = violet, focus: Boolean = false,
                            note: Boolean = false, radius: Int = 34): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    val surface = if (note) listOf(Color(0xfa624833), Color(0xf23a2b25), Color(0xfa49342c))
        else listOf(Color(0xfa393c50), Color(0xf2191e2b), Color(0xfa252535))
    val edge = Brush.linearGradient(listOf(if (focus) Color.White else accent,
        accent.copy(alpha = if (focus) .95f else .32f), if (note) amber else violet))
    return background(Brush.linearGradient(surface), shape)
        .border(if (focus) 3.dp else 1.6.dp, edge, shape)
}

@Composable
internal fun PanelIcon(note: Boolean, tint: Color) {
    Canvas(Modifier.size(28.dp)) {
        val u = size.width / 28
        drawRoundRect(tint, Offset(4*u, 2*u), Size(20*u, 24*u),
            androidx.compose.ui.geometry.CornerRadius(4*u), style = Stroke(2*u))
        for (y in listOf(9, 14, 19)) {
            drawLine(tint, Offset(8*u, y*u), Offset((if (y == 19) 15 else 20)*u, y*u), 2*u)
        }
        if (note) for (x in listOf(9, 19)) drawLine(tint, Offset(x*u, 0f), Offset(x*u, 5*u), 2*u)
    }
}
