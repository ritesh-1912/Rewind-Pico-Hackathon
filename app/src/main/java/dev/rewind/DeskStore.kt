package dev.rewind

import android.util.AtomicFile
import java.io.File
import java.io.IOException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class DeskStore(folder: File) {
    private val file = AtomicFile(File(folder, "desk-v1.json"))

    @Synchronized
    fun load(): Desk? = try {
        val array = JSONArray(file.openRead().bufferedReader().use { it.readText() })
        Desk(List(array.length()) { index ->
            val item = array.getJSONObject(index)
            fun number(key: String) = item.getDouble(key).toFloat()
            Panel(item.getInt("id"), item.getBoolean("note"), item.getString("title"),
                item.getString("body"), Frame(number("x"), number("y"), number("w"), number("h")))
        })
    } catch (_: IOException) { null }
      catch (_: JSONException) { null }
      catch (_: IllegalArgumentException) { null }

    @Synchronized
    fun save(desk: Desk): Boolean {
        val array = JSONArray()
        for (panel in desk.panels) with(panel) {
            array.put(JSONObject().put("id", id).put("note", note).put("title", title).put("body", body)
                .put("x", frame.x.toDouble()).put("y", frame.y.toDouble())
                .put("w", frame.w.toDouble()).put("h", frame.h.toDouble()))
        }
        val output = try { file.startWrite() } catch (_: IOException) { return false }
        return try {
            output.write(array.toString().toByteArray())
            file.finishWrite(output)
            load() == desk
        } catch (_: IOException) {
            file.failWrite(output)
            false
        }
    }
}
