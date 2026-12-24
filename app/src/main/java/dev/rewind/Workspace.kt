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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import kotlin.math.roundToInt

private val mint = Color(0xff96efd0)
private val ink = Color(0xff10242d)
private val muted = Color(0xffb3c9d3)

@Composable
fun Workspace() {
    var position by remember { mutableStateOf(Position()) }
    BoxWithConstraints(Modifier.fillMaxSize().padding(16.dp)) {
        val width = minOf(maxWidth, 616.dp)
        val height = minOf(maxHeight, 346.dp)
        val tx = maxWidth - width
        val ty = maxHeight - height
        val shape = RoundedCornerShape(32.dp)
        Column(
            Modifier.offset { IntOffset((tx.toPx() * position.x).roundToInt(),
                (ty.toPx() * position.y).roundToInt()) }
                .size(width, height).background(ink, shape)
                .border(1.dp, Color(0xff49606b), shape)
        ) {
            Row(
                Modifier.fillMaxWidth().height(92.dp)
                    .pointerInput(tx, ty) {
                        detectDragGestures { change, delta ->
                            change.consume()
                            position = position.moved(delta.x, delta.y, tx.toPx(), ty.toPx())
                        }
                    }.padding(horizontal = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("◀◀  Rewind", color = mint, fontSize = 25.sp)
                Text("⠿  Drag to move", color = muted, fontSize = 21.sp)
            }
            Column(Modifier.padding(horizontal = 32.dp).weight(1f)) {
                Text("Apartment shortlist", color = Color.White, fontSize = 36.sp)
                Spacer(Modifier.height(12.dp))
                Text("Does Oak Court parking cost more than $75 a month?",
                    color = muted, fontSize = 25.sp)
            }
            Row(Modifier.fillMaxWidth().padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("My workspace", color = mint, fontSize = 20.sp)
                Box(Modifier.background(mint, RoundedCornerShape(32.dp))
                    .clickable { position = Position() }.padding(horizontal = 28.dp, vertical = 14.dp)) {
                    Text("Center panel", color = ink, fontSize = 22.sp)
                }
            }
        }
    }
}
