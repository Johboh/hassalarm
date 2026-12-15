package com.fjun.hassalarm

import android.app.job.JobParameters
import android.content.Context
import android.os.Build
import android.util.Log
import com.fjun.hassalarm.history.AppDatabase
import com.fjun.hassalarm.history.WakeupEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Persistent log of each time Android lets the app run in the background.
 * Entries older than [RETENTION_MS] are removed on each insert.
 */
object WakeupLog {
    private const val RETENTION_MS = 7L * 24L * 3600L * 1000L // 7 days

    const val SOURCE_ALARM_CHANGED = "Alarm changed"
    const val SOURCE_BOOT = "Boot completed"
    const val SOURCE_RETRY = "Retry alarm"
    const val SOURCE_SANITY_JOB = "Safety check job"
    const val SOURCE_UPDATE_JOB = "Update job"
    const val SOURCE_NETWORK = "Network available"
    const val SOURCE_UPDATER = "Update"

    suspend fun log(context: Context, source: String, detail: String? = null) {
        try {
            val dao = AppDatabase.getDatabase(context).wakeupEventDao()
            val now = System.currentTimeMillis()
            dao.insert(WakeupEvent(now, source, detail))
            dao.deleteOlderThan(now - RETENTION_MS)
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Failed to insert wake-up event: ${e.message}")
        }
    }

    /**
     * Log without waiting, for callers that are not in a coroutine (like onStopJob).
     */
    fun logAsync(context: Context, source: String, detail: String? = null) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch { log(appContext, source, detail) }
    }

    fun stoppedBySystemDetail(params: JobParameters?): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || params == null) {
            return "Stopped by system"
        }
        val reason = when (params.stopReason) {
            JobParameters.STOP_REASON_CANCELLED_BY_APP -> "replaced by app"
            JobParameters.STOP_REASON_PREEMPT -> "preempted"
            JobParameters.STOP_REASON_TIMEOUT -> "timeout"
            JobParameters.STOP_REASON_DEVICE_STATE -> "device state (e.g. Doze)"
            JobParameters.STOP_REASON_CONSTRAINT_CONNECTIVITY -> "network lost"
            JobParameters.STOP_REASON_QUOTA -> "quota"
            JobParameters.STOP_REASON_BACKGROUND_RESTRICTION -> "background restriction"
            JobParameters.STOP_REASON_APP_STANDBY -> "app standby"
            JobParameters.STOP_REASON_USER -> "user"
            JobParameters.STOP_REASON_SYSTEM_PROCESSING -> "system processing"
            else -> "code ${params.stopReason}"
        }
        return "Stopped by system: $reason"
    }
}
