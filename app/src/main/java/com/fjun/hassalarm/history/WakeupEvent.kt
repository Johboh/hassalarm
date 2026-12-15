package com.fjun.hassalarm.history

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One occasion where Android let the app run in the background (broadcast, job, network
 * callback), or where a job was stopped by the system. Used to tell apart "the app never ran"
 * from "the app ran but did not publish".
 */
@Entity
data class WakeupEvent(
    val timestamp: Long,
    val source: String,
    val detail: String? = null,
) {
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0
}
