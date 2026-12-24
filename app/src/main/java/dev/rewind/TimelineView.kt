package dev.rewind

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth().background(ink, RoundedCornerShape(30.dp)).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("◀◀  Timeline", color = mint, fontSize = 29.sp)
            Text("${index+1} of ${saves.size}", color = muted, fontSize = 22.sp)
            Spacer(Modifier.weight(1f))
            if (history.undo != null) Action("Undo restore", enabled = !busy) { submit(Operation.Undo) }
            Action("List", enabled = !busy, onClick = list)
            Action("Back to desk", enabled = !busy, onClick = close)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            for (slot in -1..1) {
                val item = saves.getOrNull(index + slot)
                val main = slot == 0
                val width = if (main) 526.dp else 302.dp
                if (item == null) {
                    Spacer(Modifier.width(width))
                } else {
                    val shape = RoundedCornerShape(26.dp)
                    Column(Modifier.width(width)
                        .zOffset { if (main) 86.dp.toPx() else 52.dp.toPx() }
                        .rotate3D(degree = slot * -17f, axis = RotationAxis3D.Y)
                        .background(ink, shape)
                        .border(2.dp, if (main) mint else Color(0xff406070), shape)
                        .clickable(enabled = !busy && !main) { index += slot }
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
        Column(Modifier.background(ink, RoundedCornerShape(32.dp)).padding(16.dp),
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
                Row {
                    for (i in timeline.markers(index)) {
                        val chosen = i == index
                        Box(Modifier.size(52.dp).clickable(enabled = !busy) { index = i },
                            contentAlignment = Alignment.Center) {
                            Box(Modifier.size(if (chosen) 40.dp else 32.dp)
                                .background(if (chosen) mint else Color(0xff294552), RoundedCornerShape(50)),
                                contentAlignment = Alignment.Center) {
                                Text("${i+1}", color = if (chosen) ink else muted, fontSize = 18.sp)
                            }
                        }
                    }
                }
                Action("Later →", enabled = !busy && index < saves.lastIndex) { index = timeline.step(index, 1) }
                Action(if (current) "Current desk" else "Restore", true,
                    !busy && !current && previews[selected.id] != null) { submit(Operation.Restore(selected.id)) }
            }
        }
    }
}

@Composable
private fun Miniature(desk: Desk?, loaded: Boolean, main: Boolean) {
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1.84f)
        .background(Color(0xff091a22), RoundedCornerShape(14.dp))) {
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
                    .background(if (panel.note) Color(0xff533d29) else Color(0xff234050), shape)
                    .border(1.dp, if (panel == desk.panels.last()) accent else Color(0xff45606b), shape)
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
