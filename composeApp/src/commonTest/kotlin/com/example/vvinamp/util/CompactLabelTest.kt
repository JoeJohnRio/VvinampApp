package com.example.vvinamp.util

import kotlin.test.Test
import kotlin.test.assertEquals

class CompactLabelTest {

    @Test
    fun `shortens large counts to one decimal`() {
        assertEquals("0", 0L.toCompactLabel())
        assertEquals("999", 999L.toCompactLabel())
        assertEquals("1K", 1_000L.toCompactLabel())
        assertEquals("999.9K", 999_999L.toCompactLabel())
        assertEquals("150.4M", 150_423_000L.toCompactLabel())
        assertEquals("2B", 2_000_000_000L.toCompactLabel())
    }
}
