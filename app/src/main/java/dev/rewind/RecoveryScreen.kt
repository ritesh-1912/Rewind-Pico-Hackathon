package dev.rewind

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import com.pico.spatial.ui.foundation.effect3d.rotate3D
import com.pico.spatial.ui.foundation.geometry.RotationAxis3D
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.layout.zOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun RecoveryScreen(store: DeskStore, session: Session, dirty: Boolean, away: Float, close: () -> Unit) {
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
    val scroll = rememberScrollState()
    LaunchedEffect(ai) { scroll.scrollTo(0) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth().glass(radius = 46).padding(horizontal = 28.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("◀◀", color = mint, fontSize = 27.sp)
            Text("Rewind", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("Where was I?", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(if (active == null) "No checkpoint yet" else "#${active.id}   ·   ${active.name}",
                Modifier.widthIn(max = 330.dp).background(slate, RoundedCornerShape(28.dp)).padding(horizontal = 18.dp, vertical = 6.dp), color = violet, fontSize = 22.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (result == null) Action("Resume work", primary = true, onClick = close)
        }
        if (result == null) {
            Text(if (active == null) "Save your desk first, then come back for a recap." else "Reading checkpoint…",
                Modifier.glass().padding(32.dp), color = Color.White, fontSize = 28.sp)
            return@Column
        }
        Row(Modifier.weight(1f).padding(vertical = 24.dp, horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(48.dp)) {
            Column(Modifier.weight(1.15f).fillMaxHeight().offset(x = (-120).dp * away).zOffset { (48.dp + 52.dp * away).toPx() }
                .rotate3D(degree = 4f, axis = RotationAxis3D.Y)
                .glass(violet, focus = ai != null)
                .verticalScroll(scroll).padding(22.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                if (dirty) Text("Showing the save only. Your unsaved desk is still open.", color = amber, fontSize = 20.sp)
                for (panel in session.desk.panels.asReversed()) {
                    if (panel.reading.next.isNotBlank()) {
                        Label("Pinned next step · ${panel.title}", amber)
                        Paragraph(panel.reading.next)
                    }
                    if (panel.reading.start != panel.reading.end) {
                        Label("Selected in ${panel.title}", mint)
                        Paragraph(panel.passage)
                    }
                }
                if (ai != null) {
                    Label("✦   AI summary   ·   Mistral", violet)
                    Text(ai.focus, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Rule()
                    Label("Suggested next step", violet)
                    Paragraph(ai.next)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Sources", color = muted, fontSize = 20.sp)
                        for (ref in ai.refs.distinct()) Reference(ref, true)
                    }
                    Rule()
                } else {
                    Label("Saved workspace", violet)
                    val note = result.sources.firstOrNull { it.note }
                    val titles = result.sources.filterNot { it.note }.joinToString("  ·  ") { it.title }
                    Paragraph(titles.ifEmpty { note?.title ?: "This desk has no panels." })
                }
                if (ai == null) result.question?.let {
                    Label("Question in your notes", amber)
                    Paragraph(it)
                }
                Label(if (previous == null) "First save" else "Changes since #${previous.id}", violet)
                when {
                    missing -> Paragraph("The earlier desk could not be read.")
                    previous == null -> Paragraph("No earlier checkpoint to compare.")
                    else -> result.changes.forEach { Paragraph(it) }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().offset(x = 120.dp * away).zOffset { (55.dp + 45.dp * away).toPx() }
                .rotate3D(degree = -6f - 8f * away, axis = RotationAxis3D.Y)
                .verticalScroll(rememberScrollState()).padding(10.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.glass(radius = 30).padding(horizontal = 22.dp, vertical = 9.dp)) {
                    Label("Saved excerpts   ·   ${result.sources.size} of ${session.desk.panels.size}")
                }
                for (source in result.sources) {
                    val cited = ai?.refs?.contains(source.ref) == true
                    val tint = if (source.note) amber else muted
                    Column(Modifier.fillMaxWidth().glass(if (cited) mint else tint, cited, source.note, 22)
                        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Reference(source.ref, cited)
                            PanelIcon(source.note, tint)
                            Text(source.title, color = if (cited) mint else tint, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                        if (source.text.isNotBlank()) Text(source.text, color = Color.White, fontSize = 21.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().glass(radius = 48).padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(when {
                running -> "Mistral is reading the excerpts on your Mac…"
                failed -> "AI unavailable or reply rejected. Your saved recap is still here."
                ai != null -> "Check the numbered sources. AI can make mistakes."
                else -> "Optional AI sends the shown excerpts and changes to Mistral on your connected Mac."
            }, Modifier.weight(1f), color = if (failed) amber else muted, fontSize = 21.sp)
            if (ai == null) Action(if (failed) "Retry AI" else "Send to Mac AI", false,
                !running && result.sources.isNotEmpty()) {
                running = true
                failed = false
                scope.launch {
                    answer = withContext(Dispatchers.IO) { result.summarize() }
                    failed = answer == null
                    running = false
                }
            } else Action("Hide AI") { answer = null }
            Action("Resume work  →", primary = true, onClick = close)
        }
    }
}

@Composable
private fun Label(text: String, tint: Color = mint) = Text(text, color = tint, fontSize = 22.sp, fontWeight = FontWeight.Bold)

@Composable
private fun Paragraph(text: String) = Text(text, color = Color.White, fontSize = 26.sp)

@Composable
private fun Rule() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(violet.copy(alpha = .38f)))
}

@Composable
private fun Reference(ref: Int, cited: Boolean) {
    Box(Modifier.size(34.dp).background(if (cited) mint else slate, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center) {
        Text(ref.toString(), color = if (cited) ink else Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
