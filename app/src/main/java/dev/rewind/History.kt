package dev.rewind

data class Checkpoint(val id: Long, val name: String, val savedAt: Long, val count: Int)
data class History(val entries: List<Checkpoint>, val active: Long?, val undo: Long?) {
    fun canDelete(id: Long) = id != active && id != undo && entry(id) != null
    fun entry(id: Long?) = entries.firstOrNull { it.id == id }
}
data class Session(val history: History, val desk: Desk)
sealed interface Operation {
    data class Save(val name: String) : Operation
    data class Restore(val id: Long) : Operation
    data class Delete(val id: Long) : Operation
    data object Undo : Operation
}

// The caller runs these steps in a single database transaction.
interface Archive {
    fun delete(id: Long)
    fun listEntries(): List<Checkpoint>
    fun read(id: Long): Desk
    fun append(name: String, desk: Desk): Long
}

fun Archive.change(session: Session, working: Desk, operation: Operation): Session {
    val history = session.history
    val active = history.active
    if (operation is Operation.Delete) {
        require(history.canDelete(operation.id))
        delete(operation.id)
        return session.copy(history = history.copy(entries = listEntries()))
    }
    if (operation is Operation.Save) {
        val name = operation.name.trim()
        require(name.isNotBlank() && name.length <= 64)
        val id = append(name, working)
        return Session(history.copy(entries = listEntries(), active = id), working)
    }

    val target = when (operation) {
        is Operation.Restore -> operation.id
        Operation.Undo -> requireNotNull(history.undo)
        else -> error("Unexpected operation")
    }
    require(history.entry(target) != null)
    // Validate the destination before changing anything. Keep a recovery copy
    // even when the user edits the restored desk before pressing Undo.
    val restored = read(target)
    val outgoing = if (working == session.desk && active != null) active
        else append(if (operation == Operation.Undo) "Before undo" else "Before restore", working)
    val undo = if (operation == Operation.Undo) null else outgoing
    return Session(history.copy(entries = listEntries(), active = target, undo = undo), restored)
}
