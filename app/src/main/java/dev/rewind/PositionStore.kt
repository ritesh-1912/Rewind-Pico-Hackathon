package dev.rewind

import android.util.AtomicFile
import java.io.File
import java.io.IOException

class PositionStore(folder: File) {
    private val file = AtomicFile(File(folder, "panel-position"))

    @Synchronized
    fun load(): Position? = try {
        decodePosition(file.openRead().bufferedReader().use { it.readLine() })
    } catch (_: IOException) {
        null
    }

    @Synchronized
    fun save(position: Position): Boolean {
        val output = try { file.startWrite() } catch (_: IOException) { return false }
        return try {
            output.write("v1,${position.x},${position.y}".toByteArray())
            file.finishWrite(output)
            load() == position
        } catch (_: IOException) {
            file.failWrite(output)
            false
        }
    }
}
