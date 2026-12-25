package dev.rewind

// Use the selected save's predecessor in creation order, never a later revision.
fun History.previous(): Checkpoint? {
    val index = entries.indexOfFirst { it.id == active }
    return if (index < 0) null else entries.getOrNull(index + 1)
}

data class Excerpt(val ref: Int, val note: Boolean, val title: String, val text: String)
data class Recap(val sources: List<Excerpt>, val changes: List<String>, val question: String?)

private fun String.clip(limit: Int) = if (length <= limit) this else take(limit - 1).trimEnd() + "…"

fun recap(desk: Desk, previous: Desk?): Recap {
    val old = previous?.panels.orEmpty().associateBy { it.id }
    val now = desk.panels.associateBy { it.id }
    val changed = mutableSetOf<Int>()
    val changes = mutableListOf<String>()
    if (previous != null) {
        for (p in desk.panels) {
            val before = old[p.id]
            val kind = if (p.note) "note" else "document"
            val title = p.title.clip(70)
            when {
                before == null || before.note != p.note -> changes.add("Added $kind “$title”")
                before.title != p.title -> changes.add("Changed “${before.title.clip(70)}” to “$title”")
                before.body != p.body -> changes.add("Edited $kind “$title”")
                before.reading != p.reading -> changes.add("Updated reading place or pin in “$title”")
                else -> continue
            }
            changed.add(p.id)
        }
        old.values.filter { now[it.id]?.note != it.note }.forEach { changes.add("Removed “${it.title.clip(70)}”") }
        if (changes.isEmpty()) changes.add(if (desk == previous) "No changes" else "Only the layout or panel order changed")
    }

    // Prioritize questions, edits and recent notes. Reserve room for documents.
    val ranked = desk.panels.asReversed().sortedByDescending {
        (if (it.note && '?' in it.body) 8 else 0) + (if (it.id in changed) 4 else 0) +
            (if (it.note) 2 else 0)
    }
    val shown = (ranked.filter { it.note }.take(3) + ranked.filterNot { it.note }.take(5) + ranked)
        .distinctBy { it.id }.take(8)
    val sources = shown.mapIndexed { index, panel ->
        Excerpt(index + 1, panel.note, panel.title.clip(80), panel.body.trim().clip(400))
    }
    val question = sources.filter { it.note }.flatMap { it.text.lines() }
        .firstOrNull { '?' in it }?.substringBefore('?')?.trim()?.plus("?")
    return Recap(sources, changes.take(8), question)
}

data class Brief(val focus: String, val next: String, val refs: List<Int>)

fun Recap.checked(raw: Brief): Brief? {
    // Mistral sometimes repeats an ID inside the prose. Remove only explicit
    // citations that match a structured reference, never prices or quantities.
    val inline = Regex("""(?i)\s*(?:\(ref\s*:\s*(\d+)\)|\[(\d+)\])""")
    fun clean(text: String) = inline.replace(text) {
        val id = it.groupValues.drop(1).first { digit -> digit.isNotEmpty() }.toIntOrNull()
        if (id in raw.refs) "" else it.value
    }.trim()
    val brief = raw.copy(focus = clean(raw.focus), next = clean(raw.next))
    if (brief.refs.isEmpty() || brief.refs.any { it !in 1..sources.size }) return null
    val cited = sources.filter { it.ref in brief.refs }.joinToString(" ") { it.title + " " + it.text }
    if (listOf(brief.focus, brief.next).any { it.isBlank() || it.length > 240 }) return null
    val numbers = Regex("""\d+(?:[.,]\d+)*""")
    val allowed = numbers.findAll(cited).map { it.value }.toSet()
    if (numbers.findAll(brief.focus + " " + brief.next).any { it.value !in allowed }) return null
    return brief.copy(refs = brief.refs.distinct())
}
