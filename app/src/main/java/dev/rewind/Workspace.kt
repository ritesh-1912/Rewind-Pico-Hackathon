package dev.rewind

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal val mint = Color(0xff96efd0)
internal val ink = Color(0xff10242d)
internal val muted = Color(0xffb3c9d3)
internal val amber = Color(0xffffd18a)

@Composable
fun Workspace(store: DeskStore) {
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf(store.load()) }
    var desk by remember { mutableStateOf(saved ?: Desk.sample()) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Panel?>(null) }
    val draft = editing
    if (draft != null) {
        Editor(draft, desk.panels.any { it.id == draft.id },
            onCancel = { editing = null },
            onApply = { desk = desk.front(it); editing = null },
            onRemove = { desk = desk.remove(draft.id); editing = null })
        return
    }
    val status = when {
        saving -> "Saving…"
        failed -> "Save failed"
        desk == saved -> "Saved"
        else -> "Unsaved"
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth().height(92.dp).background(ink, RoundedCornerShape(32.dp))
            .padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("◀◀  Rewind", color = mint, fontSize = 26.sp)
            Text(status, color = if (failed) amber else muted, fontSize = 20.sp)
            Spacer(Modifier.weight(1f))
            Action("+ Document") { editing = desk.draft(false) }
            Action("+ Note") { editing = desk.draft(true) }
            Action("Arrange", enabled = desk.panels.isNotEmpty()) { desk = desk.arrange() }
            Action("Next panel", enabled = desk.panels.size > 1) { desk = desk.cycle() }
            Action("Save my place", primary = true, enabled = !saving) {
                val snapshot = desk
                saving = true
                scope.launch {
                    failed = !withContext(Dispatchers.IO) { store.save(snapshot) }
                    if (!failed) saved = snapshot
                    saving = false
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxSize().padding(top = 8.dp)) {
            val width = maxWidth
            val height = maxHeight
            if (desk.panels.isEmpty()) {
                Box(Modifier.align(Alignment.Center).background(ink, RoundedCornerShape(24.dp)).padding(32.dp)) {
                    Text("Add a document or note to start your desk.", color = mint, fontSize = 26.sp)
                }
            }
            for (panel in desk.panels) key(panel.id) {
                val f = panel.frame
                val active = panel == desk.panels.last()
                val accent = if (panel.note) amber else mint
                val shape = RoundedCornerShape(26.dp)
                fun handle(resize: Boolean) = Modifier.pointerInput(width, height) {
                    detectDragGestures(onDragStart = {
                        desk = desk.front(desk.panels.first { it.id == panel.id })
                    }) { change, delta ->
                        change.consume()
                        val current = desk.panels.first { it.id == panel.id }
                        val frame = current.frame.drag(delta.x / width.toPx(), delta.y / height.toPx(), resize)
                        desk = desk.front(current.copy(frame = frame))
                    }
                }
                Column(Modifier.offset(width * f.x, height * f.y).size(width * f.w, height * f.h)
                    .background(if (panel.note) Color(0xff352d26) else ink, shape)
                    .border(2.dp, if (active) accent else Color(0xff49606b), shape)
                    .clickable { desk = desk.front(panel) }) {
                    Row(Modifier.fillMaxWidth().height(68.dp).then(handle(false))
                        .padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (panel.note) "NOTE" else "DOCUMENT", fontSize = 18.sp, color = accent)
                        Spacer(Modifier.weight(1f))
                        Text("⠿  Drag", fontSize = 20.sp, color = muted)
                    }
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)) {
                        Text(panel.title, fontSize = 31.sp, color = Color.White)
                        Spacer(Modifier.height(10.dp))
                        Text(panel.body, fontSize = 24.sp, color = if (panel.note) Color(0xffffebd2) else muted)
                    }
                    Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(108.dp).fillMaxHeight().clickable { editing = panel },
                            contentAlignment = Alignment.Center) {
                            Text("Edit", color = Color.White, fontSize = 21.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Box(Modifier.width(128.dp).fillMaxHeight().then(handle(true)),
                            contentAlignment = Alignment.Center) {
                            Text("Resize  ↘", fontSize = 20.sp, color = accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun Action(label: String, primary: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    Box(Modifier.background(if (primary) mint else Color(0xff253f4a), RoundedCornerShape(32.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 14.dp)) {
        Text(label, color = if (!enabled) muted else if (primary) ink else Color.White, fontSize = 22.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}
