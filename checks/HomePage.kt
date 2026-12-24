package dev.rewind.setupcheck.content

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text

@Composable
fun HomePage() {
    val taps = remember { mutableStateOf(0) }
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Color(0xff142d38))
            .clickable { taps.value += 1 },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (taps.value == 0) "Rewind  •  Tap to test" else "Input received  •  ${taps.value}",
            color = Color.White,
            fontSize = 32.sp
        )
    }
}
