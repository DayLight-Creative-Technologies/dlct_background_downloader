package com.bbflight.background_downloader

import android.app.job.JobService
import android.content.pm.ServiceInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The notification a UIDT job must hand to JobScheduler within 10 s of
 * onStartJob, chosen without reading the notification permission: the job
 * requirement is met whether or not the notification is visible.
 */
class UidtStartNotificationTest {
    private fun task(id: String = "upload-1") = Task(
        taskId = id,
        url = "https://example.com/u",
        filename = "u.bin",
        headers = emptyMap(),
        baseDirectory = BaseDirectory.applicationDocuments,
        group = "default",
        updates = Updates.status,
        taskType = "UploadTask"
    )

    private fun config(
        running: TaskNotification?,
        groupNotificationId: String = ""
    ) = NotificationConfig(
        running = running,
        complete = null,
        error = null,
        paused = null,
        canceled = null,
        progressBar = true,
        tapOpensFile = false,
        groupNotificationId = groupNotificationId
    )

    /** FT4: a task with a running notification gets exactly that notification. */
    @Test
    fun aTaskWithARunningNotificationGetsTheTasksRunningNotification() {
        val running = TaskNotification("T {filename}", "B {progress}")
        val spec = uidtStartNotification(task("upload-1"), config(running))
        assertSame(running, spec.running)
        assertEquals("T {filename}", spec.title)
        assertEquals("B {progress}", spec.text)
        assertEquals("upload-1".hashCode(), spec.notificationId)
        assertEquals("background_downloader", spec.channelId)
        assertTrue(spec.ongoing)
        assertTrue(spec.silent)
        assertEquals(JobService.JOB_END_NOTIFICATION_POLICY_REMOVE, spec.endPolicy)
        assertEquals(1, spec.endPolicy)
        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC, spec.serviceType)
    }

    /** FT4: no config at all gets the minimal notification, with no words. */
    @Test
    fun aTaskWithNoConfigGetsTheMinimalNotificationWithNoTitleOrText() {
        val spec = uidtStartNotification(task("upload-2"), null)
        assertNull(spec.running)
        assertNull(spec.title)
        assertNull(spec.text)
        assertEquals("upload-2".hashCode(), spec.notificationId)
        assertEquals("background_downloader", spec.channelId)
        assertTrue(spec.ongoing)
        assertTrue(spec.silent)
        assertEquals(1, spec.endPolicy)
        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC, spec.serviceType)
    }

    /** FT4: a config that has no running notification is the minimal one too. */
    @Test
    fun aConfigWithoutARunningNotificationGetsTheMinimalNotification() {
        val spec = uidtStartNotification(task("upload-3"), config(running = null))
        assertNull(spec.running)
        assertNull(spec.title)
        assertNull(spec.text)
        assertEquals("upload-3".hashCode(), spec.notificationId)
    }

    /**
     * The id is the one the runner's later notifications use, so they replace
     * the start notification: the task id's hash code, or for a group
     * notification the group's id.
     */
    @Test
    fun aGroupTaskUsesTheGroupNotificationId() {
        val spec = uidtStartNotification(
            task("upload-4"),
            config(TaskNotification("T", "B"), groupNotificationId = "grp")
        )
        assertEquals("groupNotificationgrp".hashCode(), spec.notificationId)
        assertEquals(GroupNotification("grp", config(null)).notificationId, spec.notificationId)
    }

    /** The start notification posts on the channel the plugin already registers. */
    @Test
    fun theChannelIsTheOneThePluginAlreadyRegisters() {
        assertEquals(NotificationService.notificationChannelId, uidtStartNotification(task(), null).channelId)
    }
}
