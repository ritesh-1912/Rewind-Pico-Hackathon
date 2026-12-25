package dev.rewind

import android.app.Application
import android.content.ContentValues
import android.database.DatabaseErrorHandler
import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.AtomicFile
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

private fun decode(text: String): Desk {
    val array = JSONArray(text)
    return Desk(List(array.length()) { index ->
        val item = array.getJSONObject(index)
        fun number(key: String) = item.getDouble(key).toFloat()
        Panel(item.getInt("id"), item.getBoolean("note"), item.getString("title"),
            item.getString("body"), Frame(number("x"), number("y"), number("w"), number("h")),
            Reading(item.optInt("start"), item.optInt("end"), item.optInt("editorY"),
                item.optInt("panelY"), item.optString("next")))
    })
}

private fun encode(desk: Desk): String {
    val array = JSONArray()
    for (panel in desk.panels) with(panel) {
        array.put(JSONObject().put("id", id).put("note", note).put("title", title).put("body", body)
            .put("start", reading.start).put("end", reading.end).put("editorY", reading.editorY)
            .put("panelY", reading.panelY).put("next", reading.next)
            .put("x", frame.x.toDouble()).put("y", frame.y.toDouble())
            .put("w", frame.w.toDouble()).put("h", frame.h.toDouble()))
    }
    return array.toString()
}

private class Records(private val db: SQLiteDatabase) : Archive {
    override fun delete(id: Long) {
        check(db.delete("saves", "id=? AND NOT EXISTS (SELECT 1 FROM state WHERE active=? OR undo=?)",
            Array(3) { id.toString() }) == 1)
    }

    override fun listEntries() = db.rawQuery(
        "SELECT id, name, created, panels FROM saves ORDER BY id DESC", null
    ).use { rows ->
        buildList {
            while (rows.moveToNext()) add(Checkpoint(rows.getLong(0), rows.getString(1),
                rows.getLong(2), rows.getInt(3)))
        }
    }

    override fun read(id: Long) = db.rawQuery(
        "SELECT content FROM saves WHERE id=?", arrayOf(id.toString())
    ).use { check(it.moveToFirst()); decode(it.getString(0)) }

    override fun append(name: String, desk: Desk) = insert(name, desk, System.currentTimeMillis())

    fun insert(name: String, desk: Desk, time: Long): Long {
        val values = ContentValues().apply {
            put("name", name)
            put("created", time)
            put("panels", desk.panels.size)
            put("content", encode(desk))
        }
        val id = db.insertOrThrow("saves", null, values)
        check(read(id) == desk)
        return id
    }
}

// Android's default corruption handler can delete the original before the user sees it.
private val preserveFiles = DatabaseErrorHandler {
    throw SQLiteDatabaseCorruptException("Unreadable workspace")
}

class DeskStore(private val app: Application, name: String = "rewind.db") :
    SQLiteOpenHelper(app, name, null, 1, preserveFiles) {
    private val primary = app.getDatabasePath(name)
    private val backup = File(app.noBackupFilesDir, "$name.snapshot")
    @Volatile var backupReady = false
        private set

    private fun verified(db: SQLiteDatabase): Session {
        check(db.version == 1 && db.isDatabaseIntegrityOk)
        val session = current(db)
        val history = session.history
        check(history.undo == null || history.entry(history.undo) != null)
        val records = Records(db)
        for (entry in history.entries) check(records.read(entry.id).panels.size == entry.count)
        return session
    }

    private fun inspect(file: File) = SQLiteDatabase.openDatabase(
        file.path, null, SQLiteDatabase.OPEN_READONLY, preserveFiles
    ).use { verified(it) }

    // Commit the live desk first. A failed snapshot must never turn a successful
    // Save into a retry or overwrite the last verified recovery point.
    private fun snapshot(db: SQLiteDatabase, expected: Session) {
        val temp = File(backup.path + ".new")
        backupReady = try {
            SQLiteDatabase.deleteDatabase(temp)
            db.execSQL("VACUUM INTO ?", arrayOf(temp.path))
            check(inspect(temp) == expected)
            java.io.RandomAccessFile(temp, "rw").use { it.fd.sync() }
            android.system.Os.rename(temp.path, backup.path)
            true
        } catch (e: Exception) {
            android.util.Log.w("Rewind", "Recovery snapshot unavailable: ${e.javaClass.simpleName}")
            false
        } finally {
            temp.delete()
        }
    }

    @Synchronized fun recoveryAvailable(): Boolean = try {
        backup.isFile && inspect(backup).history.entries.isNotEmpty()
    } catch (_: Exception) { false }

    @Synchronized fun recover(): Session {
        close()
        val replacement = File(primary.path + ".replacement")
        val quarantine = File(primary.path + ".damaged-" + System.currentTimeMillis())
        backup.copyTo(replacement, overwrite = true)
        check(inspect(replacement).history.entries.isNotEmpty())
        java.io.RandomAccessFile(replacement, "rw").use { it.fd.sync() }
        // Preserve the old database and its journals, even if it is unreadable.
        if (primary.exists()) android.system.Os.rename(primary.path, quarantine.path)
        for (suffix in listOf("-wal", "-shm", "-journal")) {
            val sidecar = File(primary.path + suffix)
            if (sidecar.exists()) android.system.Os.rename(sidecar.path, quarantine.path + suffix)
        }
        android.system.Os.rename(replacement.path, primary.path)
        return load()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE saves(id INTEGER PRIMARY KEY, name TEXT NOT NULL,
            created INTEGER NOT NULL, panels INTEGER NOT NULL, content TEXT NOT NULL)""")
        db.execSQL("CREATE TABLE state(singleton INTEGER PRIMARY KEY CHECK(singleton=1), active INTEGER, undo INTEGER)")
        val legacy = File(app.noBackupFilesDir, "desk-v1.json")
        val id = if (BuildConfig.DEMO) {
            // Only run on first creation of the separate demo database.
            val records = Records(db)
            val now = System.currentTimeMillis()
            val examples = demoCheckpoints()
            examples.mapIndexed { index, (name, desk) ->
                records.insert(name, desk, now - (examples.lastIndex - index) * 60_000L)
            }.last()
        } else if (legacy.exists()) {
            val previous = AtomicFile(legacy).openRead().bufferedReader().use { decode(it.readText()) }
            Records(db).insert("Previous workspace", previous, legacy.lastModified())
        } else null
        db.execSQL("INSERT INTO state VALUES(1, ?, NULL)", arrayOf<Any?>(id))
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) =
        error("Unsupported schema upgrade")

    @Synchronized
    fun preview(id: Long): Desk = Records(readableDatabase).read(id)

    @Synchronized
    fun load(): Session {
        check(primary.length() > 0 || !backup.exists())
        val db = writableDatabase
        return verified(db).also { snapshot(db, it) }
    }

    private fun current(db: SQLiteDatabase): Session {
        val records = Records(db)
        val history = db.rawQuery("SELECT active, undo FROM state", null).use {
            check(it.moveToFirst())
            History(records.listEntries(), if (it.isNull(0)) null else it.getLong(0),
                if (it.isNull(1)) null else it.getLong(1))
        }
        return Session(history, history.active?.let(records::read) ?: Desk.sample())
    }

    @Synchronized
    fun commit(session: Session, working: Desk, operation: Operation): Session {
        val db = writableDatabase
        db.beginTransaction()
        val result: Session
        try {
            result = Records(db).change(session, working, operation)
            db.execSQL("UPDATE state SET active=?, undo=? WHERE singleton=1",
                arrayOf<Any?>(result.history.active, result.history.undo))
            db.setTransactionSuccessful()
        } catch (failure: Throwable) {
            // SQLITE_FULL can roll back inside SQLite. Keep that error even if
            // Android attempts a second rollback while releasing the session.
            try { db.endTransaction() } catch (cleanup: Exception) { failure.addSuppressed(cleanup) }
            throw failure
        }
        db.endTransaction()
        snapshot(db, result)
        return result
    }
}
