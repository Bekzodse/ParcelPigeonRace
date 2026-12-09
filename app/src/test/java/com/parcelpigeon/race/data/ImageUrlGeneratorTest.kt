package com.parcelpigeon.race.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageUrlGeneratorTest {

    @Test
    fun `generates 3 small and 3 large unique urls per session`() {
        var counter = 0
        val generator = ImageUrlGenerator(tokenProvider = { "run-${++counter}" })

        val firstRun = generator.generateSessionUrls()
        val secondRun = generator.generateSessionUrls()

        assertEquals(6, firstRun.size)
        assertEquals(6, firstRun.toSet().size)
        assertTrue(firstRun.take(3).all { it.startsWith("https://picsum.photos/200?random=run-1_") })
        assertTrue(firstRun.drop(3).all { it.startsWith("https://picsum.photos/1600?random=run-1_") })

        assertEquals(6, secondRun.size)
        assertTrue(firstRun.intersect(secondRun.toSet()).isEmpty())
    }
}
