package com.parcelpigeon.race.ui

import androidx.compose.runtime.Immutable

/**
 * Wrapper around raw downloaded image bytes with a stable per-item cache key
 * so unchanged completed rows avoid redundant recomposition or decoding.
 */
@Immutable
class ImagePayload(
    val bytes: ByteArray,
    val cacheKey: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ImagePayload) return false
        return cacheKey == other.cacheKey && bytes === other.bytes
    }

    override fun hashCode(): Int {
        return 31 * cacheKey.hashCode() + System.identityHashCode(bytes)
    }
}

sealed interface ImageRowStatus {
    data object Fetching : ImageRowStatus

    data class Completed(
        val payload: ImagePayload,
        val sizeBytes: Long,
        val durationSeconds: Double
    ) : ImageRowStatus

    data class Failed(
        val message: String,
        val durationSeconds: Double
    ) : ImageRowStatus
}

data class ImageSlotUiState(
    val index: Int,
    val label: String,
    val status: ImageRowStatus = ImageRowStatus.Fetching
)

data class RaceUiState(
    val hasStarted: Boolean = false,
    val items: List<ImageSlotUiState> = emptyList(),
    val isRunning: Boolean = false,
    val totalTimeSeconds: Double? = null
)
