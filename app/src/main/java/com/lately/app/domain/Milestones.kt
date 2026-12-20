package com.lately.app.domain

/** Totals the keepsakes are worked out from. Nothing extra is stored. */
data class Counts(val checkIns: Int = 0, val journal: Int = 0, val moodsTried: Int = 0)

/** A small warm note for showing up. Collected, never scored. */
data class Keepsake(val id: String, val glyph: String, val title: String, val note: String, val hex: String)

object Milestones {

    private val all = listOf(
        Triple("first", 1, Keepsake("first", "heart", "First hello", "You checked in for the first time.", "#F28BA8")),
        Triple("week", 7, Keepsake("week", "sun", "A good week", "Seven check-ins. Blossom noticed.", "#FFD166")),
        Triple("month", 30, Keepsake("month", "leaf", "A month of you", "Thirty check-ins, one gentle day at a time.", "#A8D672")),
        Triple("hundred", 100, Keepsake("hundred", "spark", "A hundred hellos", "A hundred check-ins. That is a real habit of care.", "#B79CF2"))
    )

    /** Keepsakes earned so far, in the order they are earned. */
    fun earned(c: Counts): List<Keepsake> = buildList {
        all.forEach { (_, need, k) -> if (c.checkIns >= need) add(k) }
        if (c.journal >= 1) add(Keepsake("words", "journal", "First words", "You wrote your first entry.", "#7DB4F5"))
        if (c.journal >= 10) add(Keepsake("pages", "pencil", "Ten pages", "Ten entries in your own words.", "#6FD6C0"))
        if (c.moodsTried >= 5) add(Keepsake("moods", "palette", "Many moods", "You have named five different feelings.", "#FF9E7A"))
        if (c.moodsTried >= 10) add(Keepsake("allmoods", "today", "Every mood", "All ten feelings, all welcome.", "#F5A3C7"))
    }

    /** A line for the moment a check-in lands exactly on a milestone, else null. */
    fun justReached(totalCheckIns: Int): String? = when (totalCheckIns) {
        1 -> "Your very first check-in. Welcome."
        7 -> "That's seven check-ins. A good week."
        30 -> "Thirty check-ins. A whole month of you."
        100 -> "A hundred check-ins! Blossom put on a crown for you."
        else -> null
    }

    const val CROWN_AT = 100
}
