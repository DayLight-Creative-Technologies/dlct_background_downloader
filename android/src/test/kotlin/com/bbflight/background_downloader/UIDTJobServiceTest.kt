package com.bbflight.background_downloader

import org.junit.Assert.assertFalse
import org.junit.Test

class UIDTJobServiceTest {
    /**
     * onStopJob must answer false: JobScheduler otherwise re-runs the same task
     * JSON from byte 0 after the runner already reported `failed` to Dart,
     * which restarts a resumable upload the app owns.
     */
    @Test
    fun aStoppedUidtJobIsNotRescheduled() =
        assertFalse(UIDTJobService().onStopJob(null))
}
