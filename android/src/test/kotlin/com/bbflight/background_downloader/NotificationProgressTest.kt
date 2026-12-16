package com.bbflight.background_downloader

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationProgressTest {
    private val base = 621285303L
    private val total = 1073741824L
    private val baseFraction = base.toDouble() / total.toDouble()

    @Test
    fun taskStartIsTheBaseFraction() =
        assertEquals(0.5786, absoluteNotificationProgress(0.0, base, total), 0.0001)

    @Test
    fun taskStartIsExactlyBaseOverTotal() =
        assertEquals(baseFraction, absoluteNotificationProgress(0.0, base, total), 0.0)

    @Test
    fun taskEndIsOne() =
        assertEquals(1.0, absoluteNotificationProgress(1.0, base, total), 0.0)

    @Test
    fun taskHalfwayIsBasePlusHalfTheRemainder() =
        assertEquals(
            (base + 0.5 * (total - base)) / total,
            absoluteNotificationProgress(0.5, base, total),
            0.0
        )

    @Test
    fun neverMovesBackwardsAcrossTheTask() {
        var previous = -1.0
        for (i in 0..100) {
            val p = absoluteNotificationProgress(i / 100.0, base, total)
            assert(p >= previous)
            previous = p
        }
        assertEquals(1.0, previous, 0.0)
    }

    @Test
    fun noBasisLeavesTheTaskFractionUnchanged() {
        assertEquals(0.37, absoluteNotificationProgress(0.37, null, null), 0.0)
        assertEquals(0.37, absoluteNotificationProgress(0.37, base, null), 0.0)
        assertEquals(0.37, absoluteNotificationProgress(0.37, null, total), 0.0)
    }

    @Test
    fun zeroOrNegativeTotalLeavesTheTaskFractionUnchanged() {
        assertEquals(0.37, absoluteNotificationProgress(0.37, 0L, 0L), 0.0)
        assertEquals(0.37, absoluteNotificationProgress(0.37, 5L, -1L), 0.0)
    }

    @Test
    fun sentinelFractionsPassThrough() {
        // 2.0 = indeterminate, negative = no progress bar: not task fractions
        assertEquals(2.0, absoluteNotificationProgress(2.0, base, total), 0.0)
        assertEquals(-1.0, absoluteNotificationProgress(-1.0, base, total), 0.0)
    }

    @Test
    fun resultIsClampedToZeroOne() {
        assertEquals(1.0, absoluteNotificationProgress(0.5, 200L, 100L), 0.0)
        assertEquals(0.0, absoluteNotificationProgress(0.0, -50L, 100L), 0.0)
    }

    @Test
    fun configWithoutTheBasisDecodesWithNullBasis() {
        val config = Json.decodeFromString<NotificationConfig>(
            """{"running":null,"complete":null,"error":null,"paused":null,"canceled":null,"progressBar":true,"tapOpensFile":false,"groupNotificationId":""}"""
        )
        assertNull(config.progressBaseBytes)
        assertNull(config.progressTotalBytes)
    }

    @Test
    fun configWithNullBasisDecodesWithNullBasis() {
        val config = Json.decodeFromString<NotificationConfig>(
            """{"running":null,"complete":null,"error":null,"paused":null,"canceled":null,"progressBar":true,"tapOpensFile":false,"groupNotificationId":"","progressBaseBytes":null,"progressTotalBytes":null}"""
        )
        assertNull(config.progressBaseBytes)
        assertNull(config.progressTotalBytes)
    }

    @Test
    fun configWithTheBasisDecodesIt() {
        val config = Json.decodeFromString<NotificationConfig>(
            """{"running":null,"complete":null,"error":null,"paused":null,"canceled":null,"progressBar":true,"tapOpensFile":false,"groupNotificationId":"","progressBaseBytes":3000000000,"progressTotalBytes":5000000000}"""
        )
        assertEquals(3000000000L, config.progressBaseBytes)
        assertEquals(5000000000L, config.progressTotalBytes)
    }
}
