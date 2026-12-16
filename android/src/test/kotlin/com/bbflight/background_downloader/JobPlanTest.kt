package com.bbflight.background_downloader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JobPlanTest {
    @Test
    fun priority0WithNotificationOnSdk34UsesUserInitiatedJob() =
        assertTrue(usesUserInitiatedJob(0, true, 34))

    @Test
    fun priority5DoesNotUseUserInitiatedJob() =
        assertFalse(usesUserInitiatedJob(5, true, 34))

    @Test
    fun noNotificationConfigDoesNotUseUserInitiatedJob() =
        assertFalse(usesUserInitiatedJob(0, false, 34))

    @Test
    fun sdk33DoesNotUseUserInitiatedJob() =
        assertFalse(usesUserInitiatedJob(0, true, 33))

    @Test
    fun uploadWithKnownLengthEstimatesUploadBytes() =
        assertEquals(Pair(-1L, 2_147_483_648L), estimatedNetworkBytes(true, 2_147_483_648L))

    @Test
    fun uploadWithUnknownLengthEstimatesUnknown() =
        assertEquals(Pair(-1L, -1L), estimatedNetworkBytes(true, null))

    @Test
    fun downloadEstimatesUnknown() =
        assertEquals(Pair(-1L, -1L), estimatedNetworkBytes(false, null))
}
