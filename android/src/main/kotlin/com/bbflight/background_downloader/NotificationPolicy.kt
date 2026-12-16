package com.bbflight.background_downloader

/**
 * How a notification is delivered given the app's visibility. There is no
 * cancel/suppress value: a notification is always posted (silently while the app
 * is in the foreground) so it is still present once the app is backgrounded.
 */
enum class ForegroundDelivery { POST, POST_SILENT }

fun foregroundDelivery(appInForeground: Boolean): ForegroundDelivery =
    if (appInForeground) ForegroundDelivery.POST_SILENT else ForegroundDelivery.POST
