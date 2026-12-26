package dev.rewind

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text

@Composable
internal fun Editor(
    initial: Panel, existing: Boolean, onCancel: () -> Unit,
    onApply: (Panel) -> Unit, onRemove: () -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    val mark = initial.reading
    var body by remember { mutableStateOf(TextFieldValue(initial.body, TextRange(mark.start, mark.end))) }
    // Compose collapses the selection on blur. Keep the last range the reader
    // actually chose when the title or next-step field takes keyboard focus.
    var held by remember { mutableStateOf<TextRange?>(null) }
    val selected = held ?: body.selection
    fun Modifier.trackPress(inBody: Boolean) = pointerInput(inBody) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            held = if (inBody) null else held ?: body.selection
        }
    }
    var next by remember { mutableStateOf(mark.next) }
    val scroll = rememberScrollState(mark.editorY)
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var followCursor by remember { mutableStateOf(false) }
    LaunchedEffect(layout, body.selection) {
        val measured = layout ?: return@LaunchedEffect
        if (followCursor && measured.layoutInput.text.text == body.text) {
            followCursor = false
            val caret = measured.getCursorRect(body.selection.end)
            val top = scroll.value
            val height = scroll.viewportSize
            if (caret.top < top) scroll.scrollTo(caret.top.toInt())
            else if (caret.bottom > top + height) scroll.scrollTo(caret.bottom.toInt() - height)
        }
    }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (existing && mark != Reading()) {
            focus.requestFocus()
            withFrameNanos { }
            scroll.scrollTo(mark.editorY)
        }
    }
    var confirm by remember { mutableStateOf(false) }
    val kind = if (initial.note) "note" else "document"
    val accent = if (initial.note) amber else mint
    val valid = title.isNotBlank() || body.text.isNotBlank()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.size(1040.dp, 766.dp).glass().padding(36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Text((if (existing) "Edit " else "New ") + kind, color = accent, fontSize = 32.sp)
                Spacer(Modifier.weight(1f))
                if (!selected.collapsed) Text("${selected.length} selected", color = accent, fontSize = 21.sp)
                Action("Select paragraph", enabled = body.text.isNotBlank()) {
                    val range = body.text.paragraphAt(selected.min)
                    focus.requestFocus()
                    held = TextRange(range.first, range.last + 1)
                    body = body.copy(selection = held!!)
                }
            }
            Field(title, "Title", accent, Modifier.height(82.dp).trackPress(false), true) { title = it }
            val shape = RoundedCornerShape(18.dp)
            CompositionLocalProvider(LocalTextSelectionColors provides
                TextSelectionColors(accent, accent.copy(alpha = .32f))) {
                BasicTextField(body, {
                    followCursor = it.text != body.text || it.selection != body.selection
                    if (it.text != body.text || !it.selection.collapsed) held = null
                    body = it
                }, onTextLayout = { layout = it },
                    modifier = Modifier.weight(1f).fillMaxWidth().focusRequester(focus)
                        .trackPress(true)
                        .background(slate, shape).border(2.dp, accent, shape).padding(20.dp)
                        .verticalScroll(scroll),
                    cursorBrush = SolidColor(accent), textStyle = TextStyle(color = Color.White, fontSize = 24.sp),
                    decorationBox = { input ->
                        Box {
                            if (body.text.isEmpty()) Text("Write or paste your $kind…", color = muted, fontSize = 24.sp)
                            input()
                        }
                    })
            }
            Field(next, "Pin a next step (optional)", accent, Modifier.height(82.dp).trackPress(false), true) {
                if (it.length <= 160) next = it
            }
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (confirm) {
                    Text("Remove this panel?", color = amber, fontSize = 23.sp)
                    Spacer(Modifier.weight(1f))
                    Action("Keep") { confirm = false }
                    Action("Remove panel", true, onClick = onRemove)
                } else {
                    if (existing) Action("Remove") { confirm = true }
                    Spacer(Modifier.weight(1f))
                    Action("Cancel", onClick = onCancel)
                    Action(if (existing) "Apply" else "Create", true, valid) {
                        val name = title.trim().ifEmpty { if (initial.note) "Untitled note" else "Untitled document" }
                        onApply(initial.copy(title = name, body = body.text,
                            reading = Reading(selected.start, selected.end, scroll.value,
                                mark.panelY, next.trim())))
                    }
                }
            }
        }
    }
}

@Composable
internal fun Field(value: String, hint: String, accent: Color, modifier: Modifier,
                  single: Boolean, change: (String) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)
    BasicTextField(value, change, modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }
        .background(slate, shape).border(2.dp, if (focused) accent else ink, shape)
        .padding(20.dp), singleLine = single, cursorBrush = SolidColor(accent),
        textStyle = TextStyle(color = Color.White, fontSize = if (single) 28.sp else 24.sp),
        decorationBox = { input ->
            Box {
                if (value.isEmpty()) Text(hint, color = muted, fontSize = 24.sp)
                input()
            }
        })
}
