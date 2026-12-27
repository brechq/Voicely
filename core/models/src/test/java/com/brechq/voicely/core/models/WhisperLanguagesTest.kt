package com.brechq.voicely.core.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WhisperLanguagesTest {

    @Test
    fun containsExact99WhisperLanguagesAnd8QuickChips() {
        assertEquals(99, WhisperLanguages.ALL.size)
        assertEquals(99, WhisperLanguages.ALL.map { it.code }.toSet().size)
        assertEquals(8, WhisperLanguages.QUICK_CHIPS.size)
        assertEquals(91, WhisperLanguages.REMAINING_COUNT)
    }

    @Test
    fun searchMatchesByNameAndCodeCaseInsensitively() {
        val byName = WhisperLanguages.search("melayu")
        assertTrue(byName.any { it.code == "ms" })

        val byCode = WhisperLanguages.search("JA")
        assertTrue(byCode.any { it.displayName == "Japanese" })

        assertEquals(99, WhisperLanguages.search("  ").size)
    }
}
