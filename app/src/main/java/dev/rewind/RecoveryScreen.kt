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
import com.pico.spatial.ui.foundation.layout.zOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun RecoveryScreen(store: DeskStore, session: Session, dirty: Boolean, close: () -> Unit) {
    val active = session.history.entry(session.history.active)
    val previous = session.history.previous()
    var data by remember { mutableStateOf<Recap?>(null) }
    var missing by remember { mutableStateOf(false) }
    var answer by remember { mutableStateOf<Brief?>(null) }
    var running by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(session) {
        if (active != null) {
            val before = previous?.let { withContext(Dispatchers.IO) { runCatching { store.preview(it.id) }.getOrNull() } }
            missing = previous != null && before == null
            data = recap(session.desk, before)
        }
    }
    val result = data
    val ai = answer
    val shape = RoundedCornerShape(28.dp)
    Column(Modifier.fillMaxSize().padding(26.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth().background(ink, shape).padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Where was I?", color = mint, fontSize = 32.sp)
            Text(if (active == null) "No checkpoint yet" else "#${active.id}   ·   ${active.name}",
                Modifier.weight(1f), color = muted, fontSize = 24.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Action("Resume work", primary = true, onClick = close)
        }
        if (result == null) {
            Text(if (active == null) "Save your desk first, then come back for a recap." else "Reading checkpoint…",
                Modifier.background(ink, shape).padding(32.dp), color = Color.White, fontSize = 28.sp)
            return@Column
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            Column(Modifier.weight(1.15f).fillMaxHeight().zOffset { 12.dp.toPx() }.background(ink, shape)
                .verticalScroll(rememberScrollState()).padding(26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (dirty) Text("Showing the save only. Your unsaved desk is still open.", color = amber, fontSize = 20.sp)
                if (ai != null) {
                    Label("MISTRAL   /   AI SUMMARY")
                    Paragraph(ai.focus)
                    Label("SUGGESTED NEXT STEP", amber)
                    Paragraph(ai.next)
                    Text("Check against " + ai.refs.joinToString("  ") { "[$it]" }, color = muted, fontSize = 20.sp)
                } else {
                    Label("FROM YOUR DESK")
                    val note = result.sources.firstOrNull { it.note }
                    val titles = result.sources.filterNot { it.note }.joinToString("  ·  ") { it.title }
                    Paragraph(titles.ifEmpty { note?.title ?: "This desk has no panels." })
                }
                result.question?.let {
                    Label("QUESTION IN YOUR NOTES", amber)
                    Paragraph(it)
                }
                Label(if (previous == null) "FIRST SAVE" else "CHANGES SINCE #${previous.id}")
                when {
                    missing -> Paragraph("The earlier desk could not be read.")
                    previous == null -> Paragraph("No earlier checkpoint to compare.")
                    else -> result.changes.forEach { Paragraph(it) }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().background(ink, shape)
                .verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Label("SAVED EXCERPTS   ·   ${result.sources.size} OF ${session.desk.panels.size}")
                for (source in result.sources) {
                    val cited = ai?.refs?.contains(source.ref) == true
                    Column(Modifier.fillMaxWidth().background(if (cited) Color(0xff26494b) else Color(0xff203944),
                        RoundedCornerShape(18.dp)).padding(16.dp)) {
                        Text("[${source.ref}]   ${source.title}", color = if (source.note) amber else mint, fontSize = 23.sp)
                        if (source.text.isNotBlank()) Text(source.text, color = Color.White, fontSize = 21.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(ink, shape).padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(when {
                running -> "Mistral is reading the excerpts on your Mac…"
                failed -> "AI unavailable or reply rejected. Your saved recap is still here."
                ai != null -> "AI can make mistakes. Highlighted excerpts show its sources."
                else -> "Optional AI sends the shown excerpts and changes to Mistral on your connected Mac."
            }, Modifier.weight(1f), color = if (failed) amber else muted, fontSize = 21.sp)
            if (ai == null) Action(if (failed) "Retry AI" else "Send to Mac AI", true,
                !running && result.sources.isNotEmpty()) {
                running = true
                failed = false
                scope.launch {
                    answer = withContext(Dispatchers.IO) { result.summarize() }
                    failed = answer == null
                    running = false
                }
            } else Action("Hide AI") { answer = null }
        }
    }
}

@Composable
private fun Label(text: String, tint: Color = mint) = Text(text, color = tint, fontSize = 19.sp)

@Composable
private fun Paragraph(text: String) = Text(text, color = Color.White, fontSize = 24.sp)
