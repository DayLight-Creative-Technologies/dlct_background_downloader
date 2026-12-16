package com.bbflight.background_downloader

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertSame
import org.junit.Assert.assertNull
import org.junit.Test

class TaskLivenessTest {
    private fun task(id: String) = Task(
        taskId = id,
        url = "https://example.com/u",
        filename = "u.bin",
        headers = emptyMap(),
        baseDirectory = BaseDirectory.applicationDocuments,
        group = "default",
        updates = Updates.status,
        taskType = "UploadTask"
    )

    @Test
    fun aTaskInTheHoldingQueueIsLiveWithoutAskingTheJobSystem() = runBlocking {
        val t = task("a")
        val found = liveTaskForId(t, { null }) { error("job system must not be asked") }
        assertSame(t, found)
    }

    @Test
    fun aPrefsOnlyTaskWithNoLiveJobIsNull() = runBlocking {
        assertNull(liveTaskForId(null, { task("a") }) { false })
    }

    @Test
    fun aPrefsTaskWithALiveJobIsReturned() = runBlocking {
        val t = task("a")
        assertSame(t, liveTaskForId(null, { t }) { true })
    }

    @Test
    fun aTaskInNeitherStoreIsNullWithoutAskingTheJobSystem() = runBlocking {
        assertNull(liveTaskForId(null, { null }) { error("job system must not be asked") })
    }
}
