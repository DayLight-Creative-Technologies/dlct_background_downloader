package com.bbflight.background_downloader

/**
 * The task for a taskId, only if it is live.
 *
 * [queued] is the holding queue's task: live by definition. [stored] is the
 * persisted task map's entry, which outlives the job (a force-stop leaves a dead
 * task in it), so it counts only when [hasLiveJob] says the job system still has
 * the task pending or running. Neither store is asked when the one before it
 * answers, and a task found in neither is null.
 */
suspend fun liveTaskForId(
    queued: Task?,
    stored: () -> Task?,
    hasLiveJob: suspend () -> Boolean
): Task? {
    if (queued != null) return queued
    val task = stored() ?: return null
    return if (hasLiveJob()) task else null
}
