package com.bbflight.background_downloader

import java.util.concurrent.locks.ReentrantReadWriteLock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The device's SharedPreferences stand-in: survives a new [StartedTaskRecord]. */
private class MemoryStore : StartedTaskStore {
    var json: String? = null
    override fun read(): String? = json
    override fun write(json: String) {
        this.json = json
    }
}

private const val DAY = 24L * 60 * 60 * 1000

class StartedTaskRecordTest {
    private val store = MemoryStore()
    private var clock = 1_000_000_000L
    private fun record() = StartedTaskRecord(store, ReentrantReadWriteLock()) { clock }

    @Test
    fun aTaskWithNoRetriesStartsOnce() {
        assertTrue(record().tryStart("t1", 0))
        assertFalse(record().tryStart("t1", 0))
    }

    @Test
    fun theRefusalSurvivesProcessDeath() {
        assertTrue(record().tryStart("t1", 0))
        // a new process builds a new record object over the same preferences
        val afterRestart = record()
        assertFalse(afterRestart.tryStart("t1", 0))
        assertTrue(afterRestart.tryStart("t2", 0))
    }

    @Test
    fun aTaskWithRetriesIsNeverRefused() {
        assertTrue(record().tryStart("t1", 3))
        assertTrue(record().tryStart("t1", 3))
        assertEquals(null, store.json)
    }

    @Test
    fun aTaskThatFinishedMayBeStartedAgain() {
        assertTrue(record().tryStart("t1", 0))
        record().finish("t1")
        assertTrue(record().tryStart("t1", 0))
    }

    @Test
    fun finishingOneTaskKeepsTheOthersRefused() {
        assertTrue(record().tryStart("t1", 0))
        assertTrue(record().tryStart("t2", 0))
        record().finish("t1")
        assertFalse(record().tryStart("t2", 0))
    }

    @Test
    fun entriesOlderThanThreeDaysArePruned() {
        assertTrue(record().tryStart("old", 0))
        clock += 3 * DAY - 1
        assertFalse(record().tryStart("old", 0)) // 3 days minus 1 ms: kept
        clock += 2 // now 3 days and 1 ms old
        assertTrue(record().tryStart("old", 0))
    }

    @Test
    fun pruningDropsOldEntriesFromTheStoredJson() {
        assertTrue(record().tryStart("old", 0))
        clock += 4 * DAY
        assertTrue(record().tryStart("new", 0))
        assertEquals("""{"new":${clock}}""", store.json)
    }

    @Test
    fun anUnreadableRecordIsTreatedAsEmpty() {
        store.json = "not json"
        assertTrue(record().tryStart("t1", 0))
        assertEquals("""{"t1":${clock}}""", store.json)
    }
}
