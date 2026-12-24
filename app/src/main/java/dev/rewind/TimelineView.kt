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
    format: DateTimeFormatter, close: () -> Unit, list: () -> Unit, submit: (Operation) -> Unit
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
            travel(330) { position = from + (index - from) * it }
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
            Text("◀◀  Rewind     /     Timeline", color = mint, fontSize = 29.sp)
            Text("${index+1} of ${saves.size}", color = violet, fontSize = 22.sp)
            Spacer(Modifier.weight(1f))
            if (history.undo != null) Action("Undo restore", enabled = !busy) { submit(Operation.Undo) }
            Action("List", enabled = !busy, onClick = list)
            Action("Back to desk", enabled = !busy, onClick = close)
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val span = maxWidth * .352f
            for (slot in listOf(-1, 1, 0)) {
                val item = saves.getOrNull(index + slot) ?: continue
                val main = slot == 0
                key(item.id) {
                    val lane = (index + slot - visiblePosition).coerceIn(-1.16f, 1.16f)
                    val depth = (1f - abs(lane)).coerceAtLeast(0f)
                    Column(Modifier.offset(x = span * lane).width(maxWidth * (.236f + .184f * depth))
                        .zOffset { (64.dp + 24.dp * depth).toPx() }
                        .rotate3D(degree = lane * -16f, axis = RotationAxis3D.Y)
                        .glass(violet, main)
                        .clickable(enabled = !busy && !main) { index = timeline.step(index, slot) }
                        .padding(if (main) 20.dp else 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val label = when {
                            item.id == history.active && !dirty -> "CURRENT"
                            main -> "PREVIEW"
                            slot < 0 -> "EARLIER"
                            else -> "LATER"
                        }
                        Text("$label   ·   #${item.id}", color = mint, fontSize = 18.sp)
                        Text(item.name, color = Color.White, fontSize = if (main) 30.sp else 23.sp,
                            maxLines = if (main) 2 else 1, overflow = TextOverflow.Ellipsis)
                        Miniature(previews[item.id], item.id in previews, main)
                        Text(format.format(Instant.ofEpochMilli(item.savedAt)), color = muted,
                            fontSize = if (main) 21.sp else 18.sp, maxLines = 1)
                    }
                }
            }
        }
        Orbit(timeline.markers(index), index, visiblePosition, busy) { index = it }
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
                Action("← Earlier", enabled = !busy && index > 0) { index = timeline.step(index, -1) }
                Action("Restore", true,
                    !busy && position == index.toFloat() && !current && previews[selected.id] != null) { submit(Operation.Restore(selected.id)) }
                Action("Later →", enabled = !busy && index < saves.lastIndex) { index = timeline.step(index, 1) }
            }
        }
    }
}

@Composable
private fun Miniature(desk: Desk?, loaded: Boolean, main: Boolean) {
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(2.1f)
        .background(ink, RoundedCornerShape(14.dp))) {
        if (desk == null || desk.panels.isEmpty()) {
            Text(if (!loaded) "Loading…" else if (desk == null) "Preview unavailable" else "Empty desk",
                Modifier.align(Alignment.Center), color = muted, fontSize = 21.sp)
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
                    .padding(if (main) 9.dp else 5.dp)) {
                    Box(Modifier.width(if (main) 32.dp else 18.dp).height(4.dp).background(accent))
                    Spacer(Modifier.height(4.dp))
                    Text(panel.title, color = Color.White, fontSize = if (main) 19.sp else 14.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (main) Text(panel.body.take(140), color = if (panel.note) amber else muted,
                        fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
    BoxWithConstraints(Modifier.fillMaxWidth(.94f).height(106.dp)) {
        val width = maxWidth
        Canvas(Modifier.fillMaxSize()) {
            val top = 32.dp.toPx()
            val bend = 36.dp.toPx()
            val arc = Path().apply {
                moveTo(0f, top)
                quadraticBezierTo(size.width / 2, top + 2 * bend, size.width, top)
            }
            for (weight in listOf(24, 12, 4)) drawPath(arc,
                violet.copy(alpha = if (weight == 4) .96f else .19f), style = Stroke(weight.dp.toPx()))
            val x = fraction(position)
            drawCircle(mint.copy(alpha = .45f), 33.dp.toPx(), Offset(size.width * x, top + bend * drop(x)))
        }
        for (i in range) {
            val x = fraction(i.toFloat())
            val chosen = i == index
            Box(Modifier.offset(width * x - 32.dp, 36.dp * drop(x)).size(64.dp)
                .clickable(enabled = !busy) { select(i) }, contentAlignment = Alignment.Center) {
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
