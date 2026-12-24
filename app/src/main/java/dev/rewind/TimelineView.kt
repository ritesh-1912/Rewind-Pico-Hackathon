package dev.rewind

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.abs
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.effect3d.rotate3D
import com.pico.spatial.ui.foundation.geometry.RotationAxis3D
import com.pico.spatial.ui.foundation.layout.zOffset
import java.time.Instant
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun TimelineView(
    store: DeskStore, history: History, dirty: Boolean, busy: Boolean, error: Boolean,
    format: DateTimeFormatter, close: () -> Unit, list: () -> Unit,
    pending: Operation?, confirm: (Operation?) -> Unit, submit: (Operation) -> Unit
) {
    val timeline = remember(history) { Timeline(history) }
    var index by remember(timeline) { mutableIntStateOf(timeline.start) }
    var position by remember(timeline) { mutableFloatStateOf(index.toFloat()) }
    // Distant saves are outside the three decoded previews. Start them near
    // the center so the first frame never stacks every card on the same side.
    val visiblePosition = if (abs(position - index) > 1f)
        position.coerceIn(index - .28f, index + .28f) else position
    LaunchedEffect(index) {
        if (position != index.toFloat()) {
            val from = visiblePosition
            travel(145) { position = from + (index - from) * it }
            position = index.toFloat()
        }
    }
    val saves = timeline.saves
    val selected = saves[index]
    val current = !dirty && selected.id == history.active
    // Only the three visible cards need decoded panel content.
    val previews = remember(timeline) { mutableStateMapOf<Long, Desk?>() }
    LaunchedEffect(index) {
        val ids = listOf(index, index - 1, index + 1).mapNotNull { saves.getOrNull(it)?.id }
        previews.keys.toList().filterNot { it in ids }.forEach { previews.remove(it) }
        for (id in ids) if (id !in previews) {
            previews[id] = withContext(Dispatchers.IO) { runCatching { store.preview(id) }.getOrNull() }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.width(1120.dp).glass(radius = 44).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (pending != null) SwitchPrompt(history, pending, busy, { confirm(null) }, submit)
            else {
                Text("◀◀", color = mint, fontSize = 26.sp)
                Text("Rewind", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 29.sp)
                Spacer(Modifier.width(32.dp))
                if (history.undo != null) Action("Undo restore", enabled = !busy) { confirm(Operation.Undo) }
                Text("Timeline", color = Color.White, fontSize = 29.sp)
                Text("${index+1} of ${saves.size}", Modifier.background(slate, RoundedCornerShape(26.dp)).padding(horizontal = 15.dp, vertical = 6.dp), color = violet, fontSize = 22.sp)
                Spacer(Modifier.weight(1f))
                Action("List", enabled = !busy, onClick = list)
                Action("Back to desk", enabled = !busy, onClick = close)
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            Orbit(timeline.markers(index), index, visiblePosition, busy) { confirm(null); index = it }
            BoxWithConstraints(Modifier.fillMaxSize().padding(bottom = 106.dp), contentAlignment = Alignment.Center) {
                val span = maxWidth * .352f
                for (slot in listOf(-1, 1, 0)) {
                    val item = saves.getOrNull(index + slot) ?: continue
                    val main = slot == 0
                    key(item.id) {
                        val lane = index + slot - visiblePosition
                        val depth = (1f - abs(lane)).coerceAtLeast(0f)
                        // Size geometry and type together. PICO hit testing then uses
                        // the actual bounds of the tilted card at every point on the arc.
                        val scale = .56f + .44f * depth
                        Column(Modifier.offset(x = span * lane).width(maxWidth * (.42f * scale))
                            .zOffset { (64.dp + 24.dp * depth).toPx() }
                            .rotate3D(degree = lane.coerceIn(-1f, 1f) * -14f, axis = RotationAxis3D.Y)
                            .glass(violet, main)
                            .deskTap(!busy && !main && position == index.toFloat(), item.id) {
                                confirm(null)
                                index = timeline.step(index, slot)
                            }
                            .padding(20.dp * scale),
                            verticalArrangement = Arrangement.spacedBy(10.dp * scale)) {
                            val label = when {
                                item.id == history.active && !dirty -> "CURRENT"
                                main -> "PREVIEW"
                                slot < 0 -> "EARLIER"
                                else -> "LATER"
                            }
                            Text("$label   ·   #${item.id}", color = mint, fontSize = 20.sp * scale)
                            Text(item.name, color = Color.White, fontSize = 34.sp * scale, fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Miniature(previews[item.id], item.id in previews, scale)
                            Text(format.format(Instant.ofEpochMilli(item.savedAt)), color = muted,
                                fontSize = 22.sp * scale, maxLines = 1)
                        }
                    }
                }
            }
        }
        Column(Modifier.glass(radius = 46).padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            val message = when {
                error -> "Couldn’t restore. Your desk is unchanged."
                dirty -> "Switching will keep a copy of your unsaved work."
                else -> null
            }
            if (message != null) Text(message, color = amber, fontSize = 20.sp)
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Action("← Earlier", enabled = !busy && index > 0) { confirm(null); index = timeline.step(index, -1) }
                Action("Restore", true,
                    !busy && pending == null && position == index.toFloat() && !current && previews[selected.id] != null) { confirm(Operation.Restore(selected.id)) }
                Action("Later →", enabled = !busy && index < saves.lastIndex) { confirm(null); index = timeline.step(index, 1) }
            }
        }
    }
}

@Composable
private fun Miniature(desk: Desk?, loaded: Boolean, scale: Float) {
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(2.1f)
        .background(ink, RoundedCornerShape(14.dp))) {
        if (desk == null || desk.panels.isEmpty()) {
            Text(if (!loaded) "Loading…" else if (desk == null) "Preview unavailable" else "Empty desk",
                Modifier.align(Alignment.Center), color = muted, fontSize = 21.sp * scale)
        } else {
            val width = maxWidth
            val height = maxHeight
            for (panel in desk.panels) {
                val f = panel.frame
                val accent = if (panel.note) amber else mint
                val shape = RoundedCornerShape(9.dp)
                Column(Modifier.offset(width * f.x, height * f.y).size(width * f.w, height * f.h)
                    .background(if (panel.note) Color(0xff533d29) else slate, shape)
                    .border(1.dp, if (panel == desk.panels.last()) accent else violet.copy(alpha = .45f), shape)
                    .padding(9.dp * scale)) {
                    Box(Modifier.width(32.dp).height(4.dp * scale).background(accent))
                    Spacer(Modifier.height(4.dp * scale))
                    Text(panel.title, color = Color.White, fontSize = 20.sp * scale,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(panel.body.take(140), color = if (panel.note) amber else muted,
                        fontSize = 16.sp * scale, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun Orbit(range: IntRange, index: Int, position: Float, busy: Boolean, select: (Int) -> Unit) {
    // Quadratic arc. The hit targets follow the same curve as the luminous rail.
    fun fraction(i: Float) = .5f + (i - (range.first + range.last) / 2f) / 10f
    fun drop(x: Float) = 4 * x * (1 - x)
    BoxWithConstraints(Modifier.fillMaxWidth(.94f).height(232.dp)) {
        val width = maxWidth
        Canvas(Modifier.fillMaxSize()) {
            val top = 158.dp.toPx()
            val bend = 36.dp.toPx()
            val w = size.width
            val arc = Path().apply {
                moveTo(w * .5f, 16.dp.toPx())
                cubicTo(w * .14f, 0f, -w * .05f, top * .7f, 0f, top)
                quadraticBezierTo(w / 2, top + 2 * bend, w, top)
                cubicTo(w * 1.05f, top * .7f, w * .86f, 0f, w * .5f, 16.dp.toPx())
            }
            val light = Brush.verticalGradient(listOf(Color.Transparent, violet.copy(alpha = .35f),
                violet, Color(0xfff5e7ff)))
            for ((width, opacity) in listOf(38 to .10f, 24 to .19f, 14 to .38f, 4 to .95f)) {
                drawPath(arc, light, alpha = opacity, style = Stroke(width.dp.toPx()))
            }
            val x = fraction(position)
            val point = Offset(size.width * x, top + bend * drop(x))
            drawCircle(Brush.radialGradient(listOf(mint, Color.Transparent), point, 56.dp.toPx()),
                56.dp.toPx(), point)
            drawCircle(mint, 32.dp.toPx(), point, style = Stroke(2.dp.toPx()))
        }
        for (i in range) {
            val x = fraction(i.toFloat())
            val chosen = i == index
            Box(Modifier.offset(width * x - 32.dp, 126.dp + 36.dp * drop(x)).size(64.dp)
                .deskTap(!busy, i) { select(i) }, contentAlignment = Alignment.Center) {
                val circle = RoundedCornerShape(50)
                Box(Modifier.size(if (chosen) 52.dp else 43.dp)
                    .background(if (chosen) mint else ink, circle).border(2.dp, if (chosen) Color.White else violet, circle),
                    contentAlignment = Alignment.Center) {
                    Text("${i+1}", color = if (chosen) ink else Color.White, fontSize = 20.sp)
                }
            }
        }
    }
}
