package com.parcelpigeon.race.data

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.CacheControl
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Result of a real network transfer containing the downloaded bytes,
 * exact payload size in bytes, and measured elapsed duration in seconds.
 */
data class DownloadedImage(
    val bytes: ByteArray,
    val sizeBytes: Long,
    val durationSeconds: Double
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DownloadedImage) return false
        return sizeBytes == other.sizeBytes &&
            durationSeconds == other.durationSeconds &&
            bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + sizeBytes.hashCode()
        result = 31 * result + durationSeconds.hashCode()
        return result
    }
}

interface ImageDownloader {
    suspend fun download(url: String): DownloadedImage
}

/**
 * Downloads images directly via OkHttp without caching so every transfer
 * measures actual bytes over the wire and real monotonic elapsed time.
 */
class OkHttpImageDownloader(
    private val client: OkHttpClient = createDefaultClient(),
    private val nanoTimeProvider: () -> Long = System::nanoTime
) : ImageDownloader {

    override suspend fun download(url: String): DownloadedImage =
        suspendCancellableCoroutine { continuation ->
            val request = Request.Builder()
                .url(url)
                .cacheControl(CacheControl.FORCE_NETWORK)
                .get()
                .build()

            val startNanos = nanoTimeProvider()
            val call = client.newCall(request)

            continuation.invokeOnCancellation {
                call.cancel()
            }

            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        response.use { res ->
                            if (!res.isSuccessful) {
                                throw IOException("Unexpected HTTP ${res.code} for $url")
                            }
                            val bytes = res.body.bytes()
                            if (bytes.isEmpty()) {
                                throw IOException("Empty response body for $url")
                            }
                            val elapsedNanos = (nanoTimeProvider() - startNanos).coerceAtLeast(0L)
                            val durationSeconds = elapsedNanos / NANOS_PER_SECOND
                            if (continuation.isActive) {
                                continuation.resume(
                                    DownloadedImage(
                                        bytes = bytes,
                                        sizeBytes = bytes.size.toLong(),
                                        durationSeconds = durationSeconds
                                    )
                                )
                            }
                        }
                    } catch (e: Throwable) {
                        if (continuation.isActive) {
                            continuation.resumeWithException(e)
                        }
                    }
                }
            })
        }

    companion object {
        private const val NANOS_PER_SECOND = 1_000_000_000.0
        private const val MAX_CONCURRENT_REQUESTS = 20
        private const val MAX_REQUESTS_PER_HOST = 10

        fun createDefaultClient(): OkHttpClient {
            // OkHttp defaults to 5 concurrent requests per host; raise it so all 6
            // images targeting the same CDN execute truly in parallel without queuing.
            val dispatcher = Dispatcher().apply {
                maxRequests = MAX_CONCURRENT_REQUESTS
                maxRequestsPerHost = MAX_REQUESTS_PER_HOST
            }
            return OkHttpClient.Builder()
                .dispatcher(dispatcher)
                .cache(null)
                .followRedirects(true)
                .followSslRedirects(true)
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
        }
    }
}
