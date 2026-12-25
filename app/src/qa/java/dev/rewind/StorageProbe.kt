package dev.rewind

import android.app.Activity
import android.app.Application
import android.app.Instrumentation
import android.database.sqlite.SQLiteFullException
import android.os.Bundle
import java.io.File

// Installed only in QA. Never operate on the interactive desk.
class StorageProbe : Instrumentation() {
    override fun onCreate(arguments: Bundle?) { super.onCreate(arguments); start() }

    override fun onStart() {
        val app = targetContext.applicationContext as Application
        val name = "probe-${System.nanoTime()}.db"
        val file = app.getDatabasePath(name)
        val backup = File(app.noBackupFilesDir, "$name.snapshot")
        val store = DeskStore(app, name)
        val result = Bundle()
        try {
            val initial = store.load()
            val panel = initial.desk.panels.last().copy(body = "Window seat", reading = Reading(7, 11, 0, 0, "Book"))
            val saved = store.commit(initial, initial.desk.front(panel), Operation.Save("Trip"))
            val previous = store.commit(saved, saved.desk, Operation.Restore(initial.history.active!!))
            check(store.backupReady && store.recoveryAvailable()) { "No snapshot" }
            val db = store.writableDatabase
            db.maximumSize = db.pageSize * android.database.DatabaseUtils.longForQuery(db, "PRAGMA page_count", null)
            val large = previous.desk.front(panel.copy(body = "x".repeat(256000)))
            try {
                store.commit(previous, large, Operation.Save("Too large"))
                error("Expected SQLITE_FULL")
            } catch (_: SQLiteFullException) { }
            store.close()
            check(store.load() == previous) { "Failed transaction leaked" }
            store.close()
            file.writeText("broken SQLite header")
            check(runCatching { store.load() }.isFailure && file.readText() == "broken SQLite header")
            check(store.recoveryAvailable() && store.recover() == previous)
            check(store.commit(previous, previous.desk, Operation.Undo).desk == saved.desk)
            store.close()
            backup.writeText("damaged copy")
            check(!store.recoveryAvailable())
            check(runCatching { store.recover() }.isFailure)
            check(store.load().desk == saved.desk)
            result.putString("checks", "PASS full rollback, corruption, recovery, undo, bad copy")
        } catch (e: Throwable) {
            result.putString("failure", e.stackTraceToString().take(1800))
        } finally {
            store.close()
            file.parentFile!!.listFiles()?.filter { it.name.startsWith(name) }?.forEach { it.delete() }
            backup.delete()
        }
        finish(if (result.containsKey("checks")) Activity.RESULT_OK else Activity.RESULT_CANCELED, result)
    }
}
