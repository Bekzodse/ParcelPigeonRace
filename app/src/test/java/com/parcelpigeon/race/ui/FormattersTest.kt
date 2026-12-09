package com.parcelpigeon.race.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun `formats durations to one decimal place with s suffix`() {
        assertEquals("1.8s", formatDurationSeconds(1.84))
        assertEquals("0.0s", formatDurationSeconds(-0.2))
    }

    @Test
    fun `formats megabytes cleanly across small and large payloads`() {
        assertEquals("2.3MB", formatFileSizeMb((2.3 * 1024 * 1024).toLong()))
        assertEquals("0.50MB", formatFileSizeMb(512 * 1024L))
        assertEquals("0.008MB", formatFileSizeMb(8 * 1024L))
        assertEquals("0.0MB", formatFileSizeMb(0L))
    }
}
