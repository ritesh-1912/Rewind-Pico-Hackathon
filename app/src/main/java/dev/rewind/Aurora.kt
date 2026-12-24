package dev.rewind

import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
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
    val surface = if (note) listOf(Color(0xee886443), Color(0xf4453025), Color(0xf2533a2b))
        else listOf(Color(0xf348505e), Color(0xf0161c27), Color(0xf0222332))
    val rim = if (note) amber else violet
    val edge = Brush.linearGradient(listOf(Color.White, accent, rim.copy(alpha = .58f), accent, rim))
    return drawWithCache {
        val curve = CornerRadius(radius.dp.toPx())
        val light = Brush.linearGradient(listOf(rim, Color.Transparent, accent))
        val shine = Brush.verticalGradient(listOf(Color(0x31ffffff), Color.Transparent),
            endY = minOf(size.height / 3, 54.dp.toPx()))
        val halo = Stroke((if (focus) 17 else 10).dp.toPx())
        val bevel = Stroke(6.dp.toPx())
        onDrawWithContent {
            drawRoundRect(light, cornerRadius = curve, style = halo, alpha = if (focus) .32f else .14f)
            drawRoundRect(light, cornerRadius = curve, style = bevel, alpha = .36f)
            drawContent()
            drawRoundRect(shine, cornerRadius = curve)
        }
    }.background(Brush.linearGradient(surface), shape)
        .border(if (focus) 3.dp else 1.8.dp, edge, shape)
}

@Composable
internal fun PanelIcon(note: Boolean, tint: Color, large: Boolean = false) {
    Canvas(Modifier.size(if (large) 42.dp else 28.dp)) {
        val u = size.width / 28
        drawRoundRect(tint, Offset(4*u, 2*u), Size(20*u, 24*u),
            androidx.compose.ui.geometry.CornerRadius(4*u), style = Stroke(2*u))
        for (y in listOf(9, 14, 19)) {
            drawLine(tint, Offset(8*u, y*u), Offset((if (y == 19) 15 else 20)*u, y*u), 2*u)
        }
        if (note) for (x in listOf(9, 19)) drawLine(tint, Offset(x*u, 0f), Offset(x*u, 5*u), 2*u)
    }
}

// Illustration for the built-in apartment examples. Other documents use the page icon.
@Composable
internal fun ApartmentMark() {
    Canvas(Modifier.size(90.dp)) {
        val u = size.width / 90
        fun line(x: Int, y: Int, a: Int, b: Int, color: Color = muted) =
            drawLine(color, Offset(x*u, y*u), Offset(a*u, b*u), 1.8f*u)
        line(3, 80, 87, 80, mint)
        line(13, 80, 13, 38)
        line(13, 38, 40, 28)
        line(40, 80, 40, 17)
        line(40, 17, 60, 9)
        line(60, 9, 79, 18)
        line(60, 9, 60, 80)
        line(79, 18, 79, 80)
        for (y in 27..67 step 13) {
            line(46, y, 54, y-3, mint)
            line(66, y-3, 73, y, violet)
            if (y > 38) line(20, y+6, 32, y+2)
        }
    }
}
