package com.bbflight.background_downloader

/** JobInfo.NETWORK_BYTES_UNKNOWN; local so these functions need no android.jar. */
private const val NETWORK_BYTES_UNKNOWN = -1L

/**
 * True if a task is scheduled as a User-Initiated Data Transfer job: priority 0
 * (max), a notification config (required for the user-visible notification) and
 * API 34+ (Upside Down Cake).
 */
fun usesUserInitiatedJob(priority: Int, hasNotificationConfig: Boolean, sdkInt: Int): Boolean =
    priority == 0 && hasNotificationConfig && sdkInt >= 34

/**
 * Estimated (downloadBytes, uploadBytes) for JobInfo.setEstimatedNetworkBytes:
 * the upload size when known and non-negative, otherwise unknown.
 */
fun estimatedNetworkBytes(isUpload: Boolean, uploadFileLength: Long?): Pair<Long, Long> =
    if (isUpload && uploadFileLength != null && uploadFileLength >= 0)
        Pair(NETWORK_BYTES_UNKNOWN, uploadFileLength)
    else Pair(NETWORK_BYTES_UNKNOWN, NETWORK_BYTES_UNKNOWN)
