package dev.rewind

// Fictional documents. The demo exercises the same storage, restore and recap paths as a user save.
internal fun demoCheckpoints(): List<Pair<String, Desk>> {
    val (riverside, oak, question) = Desk.sample().panels
    val maple = Panel(4, false, "Maple House", "$1,950 per month\nParking included", oak.frame)
    val note = question.copy(body = "Does Oak Court parking cost more than $75 a month?\nCall the leasing office.")
    return listOf(
        "First look" to Desk(listOf(oak, maple)).arrange(),
        "Rent comparison" to Desk(listOf(oak, riverside, maple, question)).arrange(),
        "Final two" to Desk(listOf(oak, riverside, note)).arrange()
    )
}
