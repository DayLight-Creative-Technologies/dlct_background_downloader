package com.bbflight.background_downloader

import android.app.Notification
import android.content.Context
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A host that always runs in the foreground (the UIDT job) keeps
 * `runInForeground` true whatever the transfer's size or notification config;
 * a WorkManager host still derives it per task.
 */
class RunInForegroundTest {
    private class FakeContext(override val alwaysForeground: Boolean) : TaskJobContext {
        override val appContext: Context get() = error("not used")
        override lateinit var task: Task
        override var notificationConfig: NotificationConfig? = null
        override var notificationId: Int = 0
        override var notificationProgress: Double = 2.0
        override var networkSpeed: Double = -1.0
        override var taskCanResume: Boolean = false
        override var notificationConfigJsonString: String? = null
        override val isTaskStopped: Boolean get() = false
        override var runInForeground: Boolean = alwaysForeground
        override val isActive: Boolean get() = true
        override suspend fun setForegroundNotification(
            notificationId: Int, notification: Notification, notificationType: Int
        ) {}
        override fun getInputLong(key: String, defaultValue: Long): Long = defaultValue
        override fun getInputString(key: String): String? = null
        override suspend fun updateNotification(
            task: Task, status: TaskStatus, progress: Double, timeRemaining: Long
        ) {}
        override fun updateEstimatedNetworkBytes(downloadBytes: Long, uploadBytes: Long) {}
    }

    private val task = Task(
        taskId = "t1",
        url = "https://example.com/u",
        filename = "u.bin",
        headers = emptyMap(),
        baseDirectory = BaseDirectory.applicationDocuments,
        group = "default",
        updates = Updates.status,
        taskType = "UploadTask"
    )

    /** FT5: a UIDT context keeps true for a 1 KB file with no notification config. */
    @Test
    fun aUidtContextKeepsRunInForegroundForASmallFile() {
        val context = FakeContext(alwaysForeground = true)
        val runner = TaskRunner(context)
        runner.canRunInForeground = false // no running notification config
        runner.determineRunInForeground(task, 1024L)
        assertTrue(context.runInForeground)
    }

    /** FT5: a WorkManager context with the same inputs still gets false. */
    @Test
    fun aWorkManagerContextStillDerivesRunInForegroundPerTask() {
        val context = FakeContext(alwaysForeground = false)
        val runner = TaskRunner(context)
        runner.canRunInForeground = false
        runner.determineRunInForeground(task, 1024L)
        assertFalse(context.runInForeground)
    }
}
