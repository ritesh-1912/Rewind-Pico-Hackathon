package dev.rewind

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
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
    var body by remember { mutableStateOf(initial.body) }
    var confirm by remember { mutableStateOf(false) }
    val kind = if (initial.note) "note" else "document"
    val accent = if (initial.note) amber else mint
    val valid = title.isNotBlank() || body.isNotBlank()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(Modifier.size(960.dp, 668.dp).background(ink, RoundedCornerShape(32.dp)).padding(36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text((if (existing) "Edit " else "New ") + kind, color = accent, fontSize = 32.sp)
            Field(title, "Title", accent, Modifier.height(82.dp), true) { title = it }
            Field(body, if (initial.note) "Write a note…" else "Write or paste your document…",
                accent, Modifier.weight(1f), false) { body = it }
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
                        onApply(initial.copy(title = name, body = body))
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
        .background(Color(0xff1c3540), shape).border(2.dp, if (focused) accent else ink, shape)
        .padding(20.dp), singleLine = single, cursorBrush = SolidColor(accent),
        textStyle = TextStyle(color = Color.White, fontSize = if (single) 28.sp else 24.sp),
        decorationBox = { input ->
            Box {
                if (value.isEmpty()) Text(hint, color = muted, fontSize = 24.sp)
                input()
            }
        })
}
