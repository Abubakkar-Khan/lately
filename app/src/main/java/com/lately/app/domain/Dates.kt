package com.lately.app.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** "2026-12-19" as "Sat, 19 Dec" (or any [pattern]); falls back to the raw text if it can't be read. */
fun prettyDate(iso: String, pattern: String = "EEE, d MMM"): String =
    runCatching {
        LocalDate.parse(iso).format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }.getOrDefault(iso)
