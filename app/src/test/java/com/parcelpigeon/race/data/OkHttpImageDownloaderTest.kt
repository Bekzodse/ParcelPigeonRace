package com.parcelpigeon.race.data

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class OkHttpImageDownloaderTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `downloads exact bytes and measures real transfer duration`() = runTest {
        val payload = ByteArray(16_384) { index -> (index % 127).toByte() }
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(Buffer().write(payload))
        )

        var fakeClock = 1_000_000_000L
        val downloader = OkHttpImageDownloader(
            nanoTimeProvider = {
                fakeClock += 250_000_000L
                fakeClock
            }
        )

        val result = downloader.download(server.url("/image.jpg").toString())

        assertArrayEquals(payload, result.bytes)
        assertEquals(payload.size.toLong(), result.sizeBytes)
        assertTrue(result.durationSeconds > 0.0)
        val recorded = server.takeRequest()
        assertEquals("no-cache", recorded.getHeader("Cache-Control"))
    }

    @Test(expected = IOException::class)
    fun `throws IOException on HTTP failure`() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))
        val downloader = OkHttpImageDownloader()
        downloader.download(server.url("/broken.jpg").toString())
    }
}
