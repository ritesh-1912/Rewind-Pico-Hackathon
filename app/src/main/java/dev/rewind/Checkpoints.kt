package dev.rewind

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal enum class Sheet { NAME, HISTORY }

@Composable
internal fun Checkpoints(store: DeskStore, sheet: Sheet, session: Session, dirty: Boolean, busy: Boolean,
                         error: Boolean, close: () -> Unit, submit: (Operation) -> Unit) {
    val history = session.history
    var name by remember { mutableStateOf("") }
    val naming = sheet == Sheet.NAME
    val format = remember { DateTimeFormatter.ofPattern("MMM d, yyyy  ·  HH:mm:ss")
        .withZone(ZoneId.systemDefault()) }
    var pending by remember { mutableStateOf<Operation?>(null) }
    var list by remember { mutableStateOf(false) }
    if (!naming && !list && history.entries.isNotEmpty()) {
        TimelineView(store, history, dirty, busy, error, format, close, { list = true },
            pending, { pending = it }, submit)
        return
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.size(1040.dp, if (naming) 408.dp else 722.dp)
            .glass().padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (naming) "Save my place" else "Checkpoints", color = mint, fontSize = 34.sp)
                Spacer(Modifier.weight(1f))
                if (!naming && history.entries.isNotEmpty()) {
                    Action("Timeline", enabled = !busy) { pending = null; list = false }
                    Spacer(Modifier.width(12.dp))
                }
                Action(if (naming) "Cancel" else "Back", enabled = !busy, onClick = close)
            }
            if (error) Text("Couldn’t finish. Your desk is unchanged. Please retry.", color = amber, fontSize = 21.sp)
            if (naming) {
                Text("Each save keeps a separate copy, even with the same name.", color = muted, fontSize = 23.sp)
                Field(name, "Name this checkpoint", mint, Modifier.height(84.dp), true) {
                    if (!busy && it.length <= 64) name = it
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${name.length} / 64", color = muted, fontSize = 20.sp)
                    Spacer(Modifier.weight(1f))
                    Action(if (busy) "Saving…" else "Save", true, !busy && name.isNotBlank()) {
                        submit(Operation.Save(name))
                    }
                }
            } else {
                if (pending != null) SwitchPrompt(history, pending!!, busy, { pending = null }, submit)
                else if (history.undo != null) Action("Undo restore", enabled = !busy) { pending = Operation.Undo }
                if (dirty) Text("Unsaved changes will get a recovery copy before switching.",
                    color = muted, fontSize = 21.sp)
                if (history.entries.isEmpty()) Text("Use Save to create your first checkpoint.",
                    color = Color.White, fontSize = 26.sp)
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    history.entries.forEach { item ->
                        val current = item.id == history.active && !dirty
                        Row(Modifier.fillMaxWidth().background(slate, RoundedCornerShape(20.dp))
                            .padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name, color = Color.White, fontSize = 26.sp, maxLines = 2,
                                    overflow = TextOverflow.Ellipsis)
                                Text("#${item.id}   ·   ${format.format(Instant.ofEpochMilli(item.savedAt))}   ·   ${item.count} panels",
                                    color = muted, fontSize = 20.sp)
                            }
                            if (history.canDelete(item.id)) {
                                Action("Delete", enabled = !busy && pending == null) { pending = Operation.Delete(item.id) }
                                Spacer(Modifier.width(14.dp))
                            }
                            if (current) Text("Current", color = mint, fontSize = 23.sp)
                            else Action("Restore", true, !busy && pending == null) { pending = Operation.Restore(item.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SwitchPrompt(history: History, operation: Operation, busy: Boolean, cancel: () -> Unit, submit: (Operation) -> Unit) {
    val undo = operation == Operation.Undo
    val target = history.entry(when (operation) {
        Operation.Undo -> history.undo
        is Operation.Delete -> operation.id
        is Operation.Restore -> operation.id
        is Operation.Save -> return
    }) ?: return
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        val deleting = operation is Operation.Delete
        Text(if (deleting) "Permanently delete #${target.id} · ${target.name}?" else "Return to #${target.id} · ${target.name}?", Modifier.weight(1f),
            color = Color.White, fontSize = 24.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Action("Cancel", enabled = !busy, onClick = cancel)
        Action(if (deleting) "Delete forever" else if (undo) "Confirm undo" else "Confirm restore", primary = true, enabled = !busy) { submit(operation) }
    }
}
