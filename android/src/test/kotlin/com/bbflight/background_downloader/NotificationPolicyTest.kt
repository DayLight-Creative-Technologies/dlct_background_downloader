package com.bbflight.background_downloader

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationPolicyTest {
    @Test
    fun foregroundPostsSilently() =
        assertEquals(ForegroundDelivery.POST_SILENT, foregroundDelivery(true))

    @Test
    fun backgroundPostsNormally() =
        assertEquals(ForegroundDelivery.POST, foregroundDelivery(false))

    @Test
    fun noCancelOrSuppressDeliveryExists() =
        assertEquals(
            listOf(ForegroundDelivery.POST, ForegroundDelivery.POST_SILENT),
            ForegroundDelivery.values().toList()
        )
}
