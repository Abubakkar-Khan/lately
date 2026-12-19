package com.lately.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class NameValidatorTest {

    @Test
    fun acceptsOrdinaryNames() {
        assertNull(NameValidator.validate("Abdullah"))
        assertNull(NameValidator.validate("Mary-Jane O'Neil"))
    }

    @Test
    fun rejectsBlank() {
        assertNotNull(NameValidator.validate(""))
        assertNotNull(NameValidator.validate("    "))
    }

    @Test
    fun rejectsTooLong() {
        assertNotNull(NameValidator.validate("a".repeat(NameValidator.MAX_LENGTH + 1)))
        assertNull(NameValidator.validate("a".repeat(NameValidator.MAX_LENGTH)))
    }

    @Test
    fun rejectsSymbolsAndEmoji() {
        assertNotNull(NameValidator.validate("<script>"))
        assertNotNull(NameValidator.validate("Sam \uD83D\uDE00"))
    }

    @Test
    fun normalizeTrimsAndCollapsesSpaces() {
        assertEquals("Ada Lovelace", NameValidator.normalize("  Ada    Lovelace  "))
    }
}
