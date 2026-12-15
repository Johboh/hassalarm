package com.fjun.hassalarm.history

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WakeupEventDao {
    @Query("SELECT * FROM WakeupEvent ORDER BY timestamp DESC, id DESC")
    fun getAll(): Flow<List<WakeupEvent>>

    @Insert
    suspend fun insert(event: WakeupEvent)

    @Query("DELETE FROM WakeupEvent WHERE timestamp < :cutoff")
    suspend fun deleteOlderThan(cutoff: Long)

    @Query("DELETE FROM WakeupEvent")
    suspend fun deleteAll()
}
