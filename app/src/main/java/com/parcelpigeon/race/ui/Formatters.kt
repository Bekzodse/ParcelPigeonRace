package com.parcelpigeon.race.ui

import java.util.Locale

private const val BYTES_PER_MEGABYTE = 1024.0 * 1024.0

fun formatDurationSeconds(seconds: Double): String {
    val safeSeconds = seconds.coerceAtLeast(0.0)
    return String.format(Locale.US, "%.1fs", safeSeconds)
}

fun formatFileSizeMb(bytes: Long): String {
    val safeBytes = bytes.coerceAtLeast(0L)
    val megabytes = safeBytes / BYTES_PER_MEGABYTE
    return when {
        megabytes >= 1.0 -> String.format(Locale.US, "%.1fMB", megabytes)
        megabytes >= 0.01 -> String.format(Locale.US, "%.2fMB", megabytes)
        safeBytes > 0L -> String.format(Locale.US, "%.3fMB", megabytes)
        else -> "0.0MB"
    }
}
