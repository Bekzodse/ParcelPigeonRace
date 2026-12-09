package com.parcelpigeon.race.data

import java.util.UUID

/**
 * Generates six fresh square image URLs for each race session:
 * three small (200px) images and three large (1600px) images.
 *
 * Uses Picsum for the large images as well because `source.unsplash.com`
 * has been shut down; each URL carries a unique per-run query token so
 * HTTP clients and caches cannot deduplicate requests across items or runs.
 */
class ImageUrlGenerator(
    private val smallSizePx: Int = DEFAULT_SMALL_SIZE_PX,
    private val largeSizePx: Int = DEFAULT_LARGE_SIZE_PX,
    private val tokenProvider: () -> String = { UUID.randomUUID().toString() }
) {
    fun generateSessionUrls(): List<String> {
        val runToken = tokenProvider()
        val smallUrls = List(SMALL_COUNT) { index ->
            "https://picsum.photos/$smallSizePx?random=${runToken}_s$index"
        }
        val largeUrls = List(LARGE_COUNT) { index ->
            "https://picsum.photos/$largeSizePx?random=${runToken}_l$index"
        }
        return smallUrls + largeUrls
    }

    companion object {
        const val SMALL_COUNT = 3
        const val LARGE_COUNT = 3
        const val TOTAL_COUNT = SMALL_COUNT + LARGE_COUNT
        const val DEFAULT_SMALL_SIZE_PX = 200
        const val DEFAULT_LARGE_SIZE_PX = 1600
    }
}
