package dev.rewind

// Fractions of the usable desk, excluding its toolbar. The top left stays fixed on resize.
data class Frame(val x: Float, val y: Float, val w: Float, val h: Float) {
    init {
        require(w in .30f..1f && h in .34f..1f)
        require(x >= 0 && y >= 0 && x + w <= 1.000001f && y + h <= 1.000001f)
    }

    fun drag(dx: Float, dy: Float, resize: Boolean): Frame {
        if (!dx.isFinite() || !dy.isFinite()) return this
        return if (resize) copy(
            w = (w + dx).coerceIn(.30f, (1f - x).coerceAtLeast(.30f)),
            h = (h + dy).coerceIn(.34f, (1f - y).coerceAtLeast(.34f))
        ) else copy(
            x = (x + dx).coerceIn(0f, 1f - w),
            y = (y + dy).coerceIn(0f, 1f - h)
        )
    }
}

// Offsets refer to this immutable checkpoint's own UTF-16 text, including reversed selections.
data class Reading(
    val start: Int = 0, val end: Int = 0, val editorY: Int = 0,
    val panelY: Int = 0, val next: String = ""
) {
    init { require(editorY >= 0 && panelY >= 0 && next.length <= 160) }
}

fun String.paragraphAt(cursor: Int): IntRange {
    require(cursor in 0..length)
    val start = lastIndexOf('\n', cursor - 1) + 1
    val end = indexOf('\n', cursor).let { if (it < 0) length else it }
    return start until end
}

data class Panel(val id: Int, val note: Boolean, val title: String, val body: String,
                 val frame: Frame, val reading: Reading = Reading()) {
    init { require(reading.start in 0..body.length && reading.end in 0..body.length) }
    val passage get() = body.substring(minOf(reading.start, reading.end), maxOf(reading.start, reading.end))
}

data class Desk(val panels: List<Panel>) {
    init {
        require(panels.distinctBy { it.id }.size == panels.size)
    }
    fun front(panel: Panel) = Desk(panels.filterNot { it.id == panel.id } + panel)
    fun recenter(): Desk {
        val top = panels.lastOrNull() ?: return this
        val f = top.frame
        return front(top.copy(frame = f.copy(x = (1f - f.w) / 2, y = (1f - f.h) / 2)))
    }
    fun cycle() = if (panels.isEmpty()) this else front(panels.first())
    fun remove(id: Int) = Desk(panels.filterNot { it.id == id })

    // Fit six readable panels per layer. Larger desks can cycle through the stack.
    fun arrange(): Desk {
        if (panels.size == 3 && panels.count { it.note } == 1) {
            val firstDoc = panels.first { !it.note }
            return Desk(panels.map {
                val frame = if (it.note) Frame(.09f, .60f, .82f, .38f)
                    else Frame(if (it == firstDoc) .035f else .515f, .02f, .45f, .545f)
                it.copy(frame = frame)
            })
        }
        val columns = if (panels.size > 4) 3 else 2
        return Desk(panels.mapIndexed { index, panel ->
            val cell = index % 6
            val frame = when (panels.size) {
                1 -> Frame(.2f, .18f, .6f, .64f)
                2 -> Frame(.015f + index * .5f, .14f, .47f, .72f)
                else -> Frame((cell % columns) / columns.toFloat() + .012f,
                    .018f + (cell / columns) * .5f, 1f / columns - .024f, .464f)
            }
            panel.copy(frame = frame)
        })
    }

    fun draft(note: Boolean): Panel {
        // Avoid recycling the last deleted panel ID across independent save branches.
        var id: Int
        do { id = kotlin.random.Random.nextInt(10000, Int.MAX_VALUE) }
        while (panels.any { it.id == id })
        val step = (panels.size % 5) * .045f
        return Panel(id, note, "", "", Frame(.12f + step, .10f + step, .52f, .52f))
    }

    companion object {
        fun sample() = Desk(listOf(
            Panel(1, false, "Riverside", "$1,875 per month\nParking included", Frame(.04f, .04f, .44f, .45f)),
            Panel(2, false, "Oak Court", "$1,800 per month\nParking fee not listed", Frame(.52f, .04f, .44f, .45f)),
            Panel(3, true, "Apartment shortlist", "Does Oak Court parking cost more than $75 a month?",
                Frame(.23f, .54f, .54f, .42f))
        ))
    }
}
