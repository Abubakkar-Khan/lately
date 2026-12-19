package com.lately.app.domain

/** Rules for the local profile name (and area names). */
object NameValidator {
    const val MAX_LENGTH = 24

    /** Trims and collapses repeated whitespace. */
    fun normalize(raw: String): String = raw.trim().replace(Regex("\\s+"), " ")

    /** Returns a human-readable problem, or null when [raw] is a valid name. */
    fun validate(raw: String): String? {
        val name = normalize(raw)
        return when {
            name.isEmpty() -> "Add a name to continue."
            name.length > MAX_LENGTH -> "Keep it under $MAX_LENGTH characters."
            !name.all { it.isLetterOrDigit() || it == ' ' || it == '\'' || it == '-' || it == '.' || it == '&' } ->
                "Use letters and numbers only."
            else -> null
        }
    }
}
