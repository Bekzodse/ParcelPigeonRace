package com.parcelpigeon.race.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.parcelpigeon.race.data.ImageDownloader
import com.parcelpigeon.race.data.ImageUrlGenerator
import com.parcelpigeon.race.data.OkHttpImageDownloader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

class ParcelPigeonViewModel(
    private val downloader: ImageDownloader = OkHttpImageDownloader(),
    private val urlGenerator: ImageUrlGenerator = ImageUrlGenerator(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val nanoTimeProvider: () -> Long = System::nanoTime
) : ViewModel() {

    private val _uiState = MutableStateFlow(RaceUiState())
    val uiState: StateFlow<RaceUiState> = _uiState.asStateFlow()

    private val runCounter = AtomicLong(0L)
    private var activeRaceJob: Job? = null

    fun startRace() {
        activeRaceJob?.cancel()

        val runId = runCounter.incrementAndGet()
        val urls = urlGenerator.generateSessionUrls()
        val initialItems = urls.indices.map { index ->
            ImageSlotUiState(
                index = index,
                label = "Image#${index + 1}",
                status = ImageRowStatus.Fetching
            )
        }

        _uiState.value = RaceUiState(
            hasStarted = true,
            items = initialItems,
            isRunning = true,
            totalTimeSeconds = null
        )

        activeRaceJob = viewModelScope.launch {
            val batchStartNanos = nanoTimeProvider()

            coroutineScope {
                urls.forEachIndexed { index, url ->
                    launch(ioDispatcher) {
                        val itemStatus = fetchSingleImage(runId, index, url)
                        updateSlotStatus(index, itemStatus)
                    }
                }
            }

            val totalDurationSeconds =
                (nanoTimeProvider() - batchStartNanos).coerceAtLeast(0L) / NANOS_PER_SECOND
            _uiState.update { state ->
                state.copy(
                    isRunning = false,
                    totalTimeSeconds = totalDurationSeconds
                )
            }
        }
    }

    private suspend fun fetchSingleImage(
        runId: Long,
        index: Int,
        url: String
    ): ImageRowStatus {
        val itemStartNanos = nanoTimeProvider()
        return try {
            val result = downloader.download(url)
            ImageRowStatus.Completed(
                payload = ImagePayload(
                    bytes = result.bytes,
                    cacheKey = "race_${runId}_slot_$index"
                ),
                sizeBytes = result.sizeBytes,
                durationSeconds = result.durationSeconds
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            val elapsedSeconds =
                (nanoTimeProvider() - itemStartNanos).coerceAtLeast(0L) / NANOS_PER_SECOND
            ImageRowStatus.Failed(
                message = error.message ?: "Download failed",
                durationSeconds = elapsedSeconds
            )
        }
    }

    private fun updateSlotStatus(index: Int, newStatus: ImageRowStatus) {
        _uiState.update { state ->
            val updatedItems = state.items.map { item ->
                if (item.index == index) item.copy(status = newStatus) else item
            }
            state.copy(items = updatedItems)
        }
    }

    override fun onCleared() {
        activeRaceJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val NANOS_PER_SECOND = 1_000_000_000.0

        fun factory(
            downloader: ImageDownloader = OkHttpImageDownloader(),
            urlGenerator: ImageUrlGenerator = ImageUrlGenerator()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ParcelPigeonViewModel(
                    downloader = downloader,
                    urlGenerator = urlGenerator
                ) as T
            }
        }
    }
}
