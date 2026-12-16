package com.bbflight.background_downloader

/**
 * How a notification is delivered given the app's visibility. There is no
 * cancel/suppress value: a notification is always posted (silently while the app
 * is in the foreground) so it is still present once the app is backgrounded.
 */
enum class ForegroundDelivery { POST, POST_SILENT }

fun foregroundDelivery(appInForeground: Boolean): ForegroundDelivery =
    if (appInForeground) ForegroundDelivery.POST_SILENT else ForegroundDelivery.POST

/**
 * The progress a notification shows: the task's own [taskFraction] when no
 * basis is configured, otherwise progress of the whole file for a task that
 * sends only its tail, bytes [[baseBytes], [totalBytes]) of it:
 * (base + taskFraction * (total - base)) / total, clamped to 0..1.
 *
 * The basis applies only when both are set and [totalBytes] > 0. A
 * [taskFraction] outside 0..1 is not a fraction but a sentinel the notification
 * code interprets (2.0 = indeterminate, negative = no progress bar) and is
 * returned unchanged. This is the one function every site that feeds
 * notification progress uses.
 */
fun absoluteNotificationProgress(
    taskFraction: Double,
    baseBytes: Long?,
    totalBytes: Long?
): Double {
    if (baseBytes == null || totalBytes == null || totalBytes <= 0L) return taskFraction
    if (taskFraction < 0.0 || taskFraction > 1.0) return taskFraction
    val total = totalBytes.toDouble()
    val base = baseBytes.toDouble()
    return ((base + taskFraction * (total - base)) / total).coerceIn(0.0, 1.0)
}
