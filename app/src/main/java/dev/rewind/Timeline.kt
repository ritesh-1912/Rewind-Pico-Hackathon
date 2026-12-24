package dev.rewind

// History is newest first. The rail reads from oldest to newest, even if the clock changes.
class Timeline(history: History) {
    val saves = history.entries.asReversed()
    val start = saves.indexOfFirst { it.id == history.active }.let { if (it < 0) saves.lastIndex else it }

    fun step(index: Int, direction: Int): Int =
        if (saves.isEmpty()) -1 else (index + direction).coerceIn(0, saves.lastIndex)

    fun markers(index: Int): IntRange {
        val count = minOf(9, saves.size)
        val first = (index - count / 2).coerceIn(0, saves.size - count)
        return first until first + count
    }
}
