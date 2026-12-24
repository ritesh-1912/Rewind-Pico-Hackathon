package dev.rewind

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL

// Only the reviewed excerpts and change labels cross the emulator bridge.
fun Recap.summarize(): Brief? {
    val data = JSONArray()
    for (source in sources) data.put(JSONObject().put("ref", source.ref).put("note", source.note)
        .put("title", source.title).put("text", source.text))
    val payload = JSONObject().put("sources", data).put("changes", JSONArray(changes))
    val connection = URL("http://127.0.0.1:18436/recap").openConnection(Proxy.NO_PROXY) as HttpURLConnection
    try {
        connection.apply {
            requestMethod = "POST"
            instanceFollowRedirects = false
            connectTimeout = 2000
            readTimeout = 60000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("X-Rewind", "1")
        }
        connection.outputStream.use { it.write(payload.toString().toByteArray()) }
        if (connection.responseCode != 200) return null
        val result = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val refs = result.getJSONArray("refs")
        return checked(Brief(result.getString("focus"), result.getString("next"),
            List(refs.length()) { refs.getInt(it) }))
    } catch (_: Exception) {
        return null
    } finally {
        connection.disconnect()
    }
}
