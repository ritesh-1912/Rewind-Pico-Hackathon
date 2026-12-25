package dev.rewind

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.zIndex
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.graphicsLayer
import com.pico.spatial.ui.foundation.layout.zOffset
import com.pico.spatial.ui.foundation.effect3d.rotate3D
import com.pico.spatial.ui.foundation.geometry.RotationAxis3D
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Workspace(store: DeskStore) {
    var initial by remember { mutableStateOf<Session?>(null) }
    var failed by remember { mutableStateOf(false) }
    var available by remember { mutableStateOf(false) }
    var recover by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(failed) {
        if (!failed) {
            try {
                initial = withContext(Dispatchers.IO) { if (recover) store.recover() else store.load() }
            } catch (_: Exception) {
                available = withContext(Dispatchers.IO) { store.recoveryAvailable() }
                recover = false
                confirm = false
                failed = true
            }
        }
    }
    val loaded = initial
    if (loaded == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (failed) Column(Modifier.width(900.dp).glass().padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("Couldn’t open this desk", color = amber, fontSize = 32.sp)
                Text(if (available) "A verified local copy is available. Newer work may be missing. The original file will be kept."
                    else "Check free space and retry. No verified recovery copy is available.",
                    color = Color.White, fontSize = 24.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    if (confirm) {
                        Action("Cancel") { confirm = false }
                        Action("Confirm recovery", true) { recover = true; failed = false }
                    } else {
                        Action("Retry") { failed = false }
                        if (available) Action("Recover local copy") { confirm = true }
                    }
                }
            }
            else Text("Opening desk…", color = Color.White, fontSize = 26.sp)
        }
        return
    }
    Box(Modifier.fillMaxSize()) {
        DeskScreen(store, loaded)
    }
}

@Composable
private fun DeskScreen(store: DeskStore, initial: Session) {
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf(initial) }
    var desk by remember { mutableStateOf(initial.desk) }
    // Keep reading positions while previewing. Another desk can reuse these panel IDs.
    val scrolls = remember { mutableStateMapOf<Int, ScrollState>() }
    var sheet by remember { mutableStateOf<Sheet?>(null) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf<String?>(null) }
    val workingDesk by remember(desk) { derivedStateOf {
        Desk(desk.panels.map { p ->
            val y = scrolls[p.id]?.value ?: p.reading.panelY
            if (y == p.reading.panelY) p else p.copy(reading = p.reading.copy(panelY = y))
        })
    } }
    val dirty = session.history.active == null || workingDesk != session.desk
    var reviewing by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf(false) }
    // Both surfaces share one progress value. Keep the outgoing surface alive
    // until the incoming one has reached full size, even on a slow first frame.
    var progress by remember { mutableFloatStateOf(0f) }
    suspend fun revealDesk() {
        moving = true
        travel(220) { progress = 1f - it }
        reviewing = false
        sheet = null
        failed = null
        moving = false
    }
    fun switch(to: Sheet?, recap: Boolean = false) {
        if (moving || saving) return
        moving = true
        scope.launch {
            if (to == null && !recap) revealDesk()
            else {
                reviewing = recap
                sheet = to
                travel(220) { progress = it }
                moving = false
            }
        }
    }
    if (moving) Box(Modifier.fillMaxSize().zIndex(10f).pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.forEach { it.consume() }
        }
    })
    val open = sheet
    if (reviewing || open != null) {
        // A successful restore changes the live session. Hold the chosen preview
        // steady while the restored panels grow into place underneath it.
        val displayed = remember { session }
        val wasDirty = remember { dirty }
        val naming = open == Sheet.NAME
        Box(Modifier.fillMaxSize().zIndex(1f).graphicsLayer {
            val amount = if (naming) 1f else progress
            alpha = surfaceOpacity(amount)
            scaleX = .86f + .14f * amount
            scaleY = scaleX
        }) {
            if (reviewing) RecoveryScreen(store, displayed, wasDirty, 1f - progress) { switch(null) }
            else if (open != null) Checkpoints(store, open, displayed, wasDirty, saving || moving, failed,
                close = { if (open == Sheet.NAME) { sheet = null; failed = null } else switch(null) }) { operation ->
                if (!saving && !moving) {
                    saving = true
                    failed = null
                    val working = workingDesk
                    val before = session
                    scope.launch {
                        try {
                            val next = withContext(Dispatchers.IO) { store.commit(before, working, operation) }
                            val restore = operation is Operation.Restore || operation == Operation.Undo
                            if (restore) scrolls.clear()
                            session = next
                            if (operation !is Operation.Delete) desk = next.desk
                            if (operation !is Operation.Save) revealDesk() else sheet = null
                        } catch (e: Exception) {
                            failed = if (e is android.database.sqlite.SQLiteFullException)
                                "Storage full. Free some space and retry. Your desk is unchanged."
                            else "Couldn’t finish. Your desk is unchanged. Please retry."
                        } finally {
                            saving = false
                            moving = false
                        }
                    }
                }
            }
        }
        if (!moving) return
    }
    var editing by remember { mutableStateOf<Panel?>(null) }
    val draft = editing
    if (draft != null) {
        Editor(draft, desk.panels.any { it.id == draft.id },
            onCancel = { editing = null },
            onApply = { desk = desk.front(it); editing = null },
            onRemove = { scrolls.remove(draft.id); desk = desk.remove(draft.id); editing = null })
        return
    }
    val examples = remember { Desk.sample().panels.filterNot { it.note } }
    val status = if (!store.backupReady && !dirty) "Saved · backup failed" else if (dirty) "Unsaved" else "✓  Saved"
    Column(Modifier.fillMaxSize().graphicsLayer {
        alpha = surfaceOpacity(1f - progress)
        scaleX = if (reviewing) 1f else 1f - .56f * progress
        scaleY = scaleX
    }.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.width(1020.dp).height(82.dp).glass(radius = 42)
            .padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("◀◀", color = mint, fontSize = 29.sp)
            Text("Rewind", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 32.sp)
            Spacer(Modifier.weight(1f))
            Text(status, color = if (dirty || !store.backupReady) amber else mint, fontSize = 22.sp)
            Spacer(Modifier.width(1.dp).height(38.dp).background(muted.copy(alpha = .45f)))
            Action("Timeline") { switch(Sheet.HISTORY) }
            Action("Where was I?") { switch(null, recap = true) }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(vertical = 6.dp)) {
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
                val illustrated = !panel.note && height * f.h >= 308.dp && width * f.w >= 480.dp &&
                    examples.any { it.id == panel.id && it.title == panel.title && it.body == panel.body }
                val side = if (f.x + f.w / 2 < .5f) -1f else 1f
                val drift = if (reviewing) progress * side else 0f
                Column(Modifier.offset(width * (f.x + .22f * drift), height * f.y)
                    .zOffset { (60.dp * abs(drift)).toPx() }
                    .rotate3D(degree = -10f * drift, axis = RotationAxis3D.Y).size(width * f.w, height * f.h)
                    .glass(accent, active, panel.note)
                    .clickable { desk = desk.front(panel) }) {
                    Row(Modifier.fillMaxWidth().height(54.dp).then(handle(false))
                        .padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!illustrated) {
                            PanelIcon(panel.note, accent, large = true)
                            Spacer(Modifier.width(12.dp))
                            Text(if (panel.note) "Note" else "Document", fontSize = 21.sp, color = accent)
                        }
                        Spacer(Modifier.weight(1f))
                        Text("⠿  Drag", fontSize = 20.sp, color = muted)
                    }
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scrolls.getOrPut(panel.id) { ScrollState(panel.reading.panelY) })
                        .padding(horizontal = 24.dp),
                        horizontalAlignment = if (illustrated) Alignment.CenterHorizontally else Alignment.Start) {
                        if (illustrated) ApartmentMark()
                        Text(panel.title, fontSize = if (panel.note) 29.sp else 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(5.dp))
                        Text(panel.body, textAlign = if (illustrated) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start, fontSize = 26.sp, color = if (panel.note) Color(0xffffebd2) else muted)
                    }
                    Row(Modifier.fillMaxWidth().height(54.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(108.dp).fillMaxHeight().deskTap { editing = panel },
                            contentAlignment = Alignment.Center) {
                            Text(if (panel.reading == Reading()) "Edit" else "Resume", color = Color.White, fontSize = 21.sp)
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
        Row(Modifier.glass(radius = 44).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Action("+ Doc") { editing = desk.draft(false) }
            Action("+ Note") { editing = desk.draft(true) }
            Action("Arrange", enabled = desk.panels.isNotEmpty()) { desk = desk.arrange() }
            Action("Recenter", enabled = desk.panels.isNotEmpty()) { desk = desk.recenter() }
            Action("Next", enabled = desk.panels.size > 1) { desk = desk.cycle() }
            Action("Save", primary = true) { sheet = Sheet.NAME }
        }
    }
}

@Composable
internal fun Action(label: String, primary: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(36.dp)
    val fill = when {
        !enabled -> ink
        primary -> mint
        else -> slate
    }
    val gradient = Brush.verticalGradient(listOf(when {
        !enabled -> ink
        primary -> Color(0xffc5ffeb)
        else -> Color(0xff505463)
    }, fill, if (primary && enabled) Color(0xff72edc6) else ink))
    Box(Modifier.background(gradient, shape)
        .border(1.5.dp, if (enabled) Color(0x85ffffff) else Color(0x44575870), shape)
        .deskTap(enabled, label, onClick)
        .padding(horizontal = if (primary) 36.dp else 22.dp, vertical = 14.dp)) {
        Text(label, fontWeight = if (primary) FontWeight.Bold else FontWeight.Medium, color = if (!enabled) Color(0xff9295a7) else if (primary) ink else Color.White, fontSize = 22.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}
