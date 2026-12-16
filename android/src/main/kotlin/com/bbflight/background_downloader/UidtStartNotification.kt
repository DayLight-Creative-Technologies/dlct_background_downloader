package com.bbflight.background_downloader

import android.app.job.JobService
import android.content.pm.ServiceInfo

/**
 * The notification a user-initiated data transfer (UIDT) job hands to
 * JobScheduler in `onStartJob`, chosen as a pure function of the task and its
 * notification config (DLCT).
 *
 * Android 14+ stops a UIDT job and raises an ANR when it has not called
 * `JobService.setNotification` within 10 seconds of `onStartJob`. That
 * obligation belongs to the host, so it cannot depend on the optional
 * notification feature (a running notification in the task's config, the
 * notification permission, a transfer big enough to run in the foreground):
 * the choice never reads any of them. The system accepts the notification when
 * notifications are blocked; it is then simply not shown.
 *
 * [running] is the task's own running notification, built later with the same
 * code as every other notification of this plugin; null means the minimal
 * notification: only the small icon, silent and ongoing, with no [title] and no
 * [text] (the plugin hardcodes no user-facing words). [notificationId] is the
 * id the runner's later notifications for this task use, so they replace the
 * start notification instead of adding a second one.
 */
data class UidtStartNotification(
    val notificationId: Int,
    val channelId: String,
    val running: TaskNotification?,
    val ongoing: Boolean,
    val silent: Boolean,
    /** The `jobEndNotificationPolicy` argument of `JobService.setNotification`. */
    val endPolicy: Int,
    /** The foreground service type used below Android 14, where the job runs as a service. */
    val serviceType: Int
) {
    val title: String? get() = running?.title
    val text: String? get() = running?.body
}

/** The notification id of a task's own notification; the runner assigns the same. */
fun taskNotificationId(task: Task): Int = task.taskId.hashCode()

/** The notification id of the group notification [name]; the one source for [GroupNotification]. */
fun groupNotificationIdFor(name: String): Int = "groupNotification$name".hashCode()

/** Chooses the start notification for [task] with its [config], see [UidtStartNotification]. */
fun uidtStartNotification(task: Task, config: NotificationConfig?): UidtStartNotification {
    val groupName = config?.groupNotificationId
    return UidtStartNotification(
        notificationId = if (groupName.isNullOrEmpty()) taskNotificationId(task) else groupNotificationIdFor(groupName),
        channelId = NotificationService.notificationChannelId,
        running = config?.running,
        ongoing = true,
        silent = true,
        endPolicy = JobService.JOB_END_NOTIFICATION_POLICY_REMOVE,
        serviceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
    )
}
