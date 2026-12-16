package com.bbflight.background_downloader

import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

/** Where [StartedTaskRecord] keeps its JSON; the device uses [PrefsStartedTaskStore]. */
interface StartedTaskStore {
    fun read(): String?
    fun write(json: String)
}

/** [StartedTaskStore] over the app's default SharedPreferences. */
class PrefsStartedTaskStore(private val prefs: SharedPreferences) : StartedTaskStore {
    override fun read(): String? = prefs.getString(KEY, null)

    // commit, not apply: the record must be on disk before the task sends its first
    // byte, because the process may be killed (and the job restarted) at any moment
    override fun write(json: String) = prefs.edit(commit = true) { putString(KEY, json) }

    companion object {
        const val KEY = "com.bbflight.background_downloader.startedTasks.v1"
    }
}

/** Thrown by [TaskRunner.run] when a task with no retries is started a second time. */
class TaskAlreadyStartedException(taskId: String) : Exception(
    "Task $taskId was already started and has no retries: not restarting it after an interruption"
)

/**
 * Persistent record of the tasks that have started, so that a task with no retries is
 * never started twice.
 *
 * The system may re-run a task that was interrupted without a final status
 * (process death: WorkManager reschedules the work, JobScheduler re-runs the job) from
 * byte 0. An app that owns resumption (a TUS upload continuing from the server's
 * offset) must never see the plugin restart an upload on its own, so [tryStart]
 * refuses a second start of a task whose `retries` is 0. A run that reaches the end,
 * with whatever status, calls [finish]: a deliberate later enqueue of the same
 * taskId (resuming a paused download, re-enqueueing after a timeout) is not an
 * interrupted run and starts normally.
 *
 * Entries older than [MAX_AGE_MILLIS] are dropped on every call.
 */
class StartedTaskRecord(
    private val store: StartedTaskStore,
    private val lock: ReentrantReadWriteLock,
    private val now: () -> Long = System::currentTimeMillis
) {
    /**
     * Returns true if the task may start (and records the start when [retries] is 0),
     * false if a task with no retries was already started.
     */
    fun tryStart(taskId: String, retries: Int): Boolean {
        if (retries > 0) return true
        return lock.write {
            val started = load()
            if (started.containsKey(taskId)) {
                false
            } else {
                started[taskId] = now()
                save(started)
                true
            }
        }
    }

    /** Forgets [taskId]: its run ended and reported a status. */
    fun finish(taskId: String) {
        lock.write {
            val started = load()
            if (started.remove(taskId) != null) save(started)
        }
    }

    /** The stored map, minus the entries older than [MAX_AGE_MILLIS] (not yet saved). */
    private fun load(): MutableMap<String, Long> {
        val json = store.read() ?: return mutableMapOf()
        val started = try {
            Json.decodeFromString<MutableMap<String, Long>>(json)
        } catch (e: Exception) {
            Log.w(TaskRunner.TAG, "Unreadable started-task record, starting empty: $e")
            return mutableMapOf()
        }
        val oldest = now() - MAX_AGE_MILLIS
        started.entries.removeAll { it.value < oldest }
        return started
    }

    private fun save(started: Map<String, Long>) {
        store.write(Json.encodeToString(started))
    }

    companion object {
        const val MAX_AGE_MILLIS = 3L * 24 * 60 * 60 * 1000

        /** The record the runners share, over the app's preferences and [BDPlugin.prefsLock]. */
        fun forPrefs(prefs: SharedPreferences) =
            StartedTaskRecord(PrefsStartedTaskStore(prefs), BDPlugin.prefsLock)
    }
}
