package com.parcelpigeon.race.ui

import com.parcelpigeon.race.data.DownloadedImage
import com.parcelpigeon.race.data.ImageDownloader
import com.parcelpigeon.race.data.ImageUrlGenerator
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList

@OptIn(ExperimentalCoroutinesApi::class)
class ParcelPigeonViewModelTest {

    private val mainDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state shows empty prompt before starting`() {
        val viewModel = ParcelPigeonViewModel(
            downloader = FakeImageDownloader { DownloadedImage(byteArrayOf(1), 1L, 0.1) }
        )
        val state = viewModel.uiState.value
        assertFalse(state.hasStarted)
        assertFalse(state.isRunning)
        assertTrue(state.items.isEmpty())
        assertNull(state.totalTimeSeconds)
    }

    @Test
    fun `updates completed rows in place preserving launch order while slower items still fetch`() =
        runTest(mainDispatcher) {
            val gates = List(6) { CompletableDeferred<Unit>() }
            val downloader = FakeImageDownloader { url ->
                val index = extractSlotIndex(url)
                gates[index].await()
                DownloadedImage(
                    bytes = byteArrayOf(index.toByte()),
                    sizeBytes = (index + 1) * 1024L,
                    durationSeconds = (index + 1) * 0.2
                )
            }
            var runCounter = 0
            val urlGenerator = ImageUrlGenerator(tokenProvider = { "run-${++runCounter}" })

            val viewModel = ParcelPigeonViewModel(
                downloader = downloader,
                urlGenerator = urlGenerator,
                ioDispatcher = mainDispatcher
            )

            viewModel.startRace()
            mainDispatcher.scheduler.runCurrent()

            val fetchingState = viewModel.uiState.value
            assertTrue(fetchingState.hasStarted)
            assertTrue(fetchingState.isRunning)
            assertEquals(6, fetchingState.items.size)
            assertEquals(
                listOf("Image#1", "Image#2", "Image#3", "Image#4", "Image#5", "Image#6"),
                fetchingState.items.map { it.label }
            )
            assertTrue(fetchingState.items.all { it.status is ImageRowStatus.Fetching })
            assertNull(fetchingState.totalTimeSeconds)

            // Complete item #6 (index 5) first while items #1..#5 remain Fetching.
            gates[5].complete(Unit)
            mainDispatcher.scheduler.runCurrent()

            val partialState = viewModel.uiState.value
            assertTrue(partialState.isRunning)
            assertTrue(partialState.items[0].status is ImageRowStatus.Fetching)
            assertTrue(partialState.items[5].status is ImageRowStatus.Completed)
            assertEquals(
                listOf("Image#1", "Image#2", "Image#3", "Image#4", "Image#5", "Image#6"),
                partialState.items.map { it.label }
            )

            // Complete remaining items.
            for (i in 0..4) {
                gates[i].complete(Unit)
            }
            mainDispatcher.scheduler.advanceUntilIdle()

            val finishedState = viewModel.uiState.value
            assertFalse(finishedState.isRunning)
            assertNotNull(finishedState.totalTimeSeconds)
            assertTrue(finishedState.items.all { it.status is ImageRowStatus.Completed })
        }

    @Test
    fun `downloads run in parallel so total time tracks longest item instead of sum`() =
        runTest {
            val viewModel = ParcelPigeonViewModel(
                downloader = FakeImageDownloader { url ->
                    val index = extractSlotIndex(url)
                    val delayMs = if (index == 5) 250L else 50L
                    delay(delayMs)
                    DownloadedImage(
                        bytes = byteArrayOf(1, 2, 3),
                        sizeBytes = 3L,
                        durationSeconds = delayMs / 1000.0
                    )
                },
                ioDispatcher = Dispatchers.IO
            )

            viewModel.startRace()
            mainDispatcher.scheduler.runCurrent()

            // Wait until real Dispatchers.IO children finish and resume viewModelScope on mainDispatcher.
            val deadline = System.nanoTime() + 5_000_000_000L
            while (viewModel.uiState.value.isRunning && System.nanoTime() < deadline) {
                Thread.sleep(10)
                mainDispatcher.scheduler.runCurrent()
            }

            val finalState = viewModel.uiState.value
            assertFalse(finalState.isRunning)
            val totalSeconds = finalState.totalTimeSeconds!!
            // Sum of delays would be (5 * 50ms + 250ms) = 500ms; parallel should finish near ~250ms.
            assertTrue("Expected parallel total < 0.45s but was $totalSeconds", totalSeconds < 0.45)
            assertTrue("Expected total >= 0.24s but was $totalSeconds", totalSeconds >= 0.24)
        }

    @Test
    fun `run again regenerates dynamic urls and restarts all slots`() = runTest(mainDispatcher) {
        val requestedUrls = CopyOnWriteArrayList<String>()
        val downloader = FakeImageDownloader { url ->
            requestedUrls.add(url)
            DownloadedImage(byteArrayOf(42), 1024L, 0.5)
        }
        var runCounter = 0
        val viewModel = ParcelPigeonViewModel(
            downloader = downloader,
            urlGenerator = ImageUrlGenerator(tokenProvider = { "session-${++runCounter}" }),
            ioDispatcher = mainDispatcher
        )

        viewModel.startRace()
        mainDispatcher.scheduler.advanceUntilIdle()

        viewModel.startRace()
        mainDispatcher.scheduler.advanceUntilIdle()

        assertEquals(12, requestedUrls.size)
        assertEquals(12, requestedUrls.toSet().size)
    }

    private fun extractSlotIndex(url: String): Int {
        val suffix = url.substringAfterLast('_')
        val rawIndex = suffix.drop(1).toInt()
        return if (suffix.startsWith('s')) rawIndex else rawIndex + 3
    }

    private class FakeImageDownloader(
        private val block: suspend (String) -> DownloadedImage
    ) : ImageDownloader {
        override suspend fun download(url: String): DownloadedImage = block(url)
    }
}
