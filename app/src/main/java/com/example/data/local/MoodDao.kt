package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.MoodLog
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Query("SELECT * FROM mood_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<MoodLog>>

    @Query("SELECT * FROM mood_logs WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteLogs(): Flow<List<MoodLog>>

    @Query("SELECT * FROM mood_logs WHERE dateString = :dateString LIMIT 1")
    suspend fun getLogByDate(dateString: String): MoodLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MoodLog): Long

    @Update
    suspend fun updateLog(log: MoodLog)

    @Delete
    suspend fun deleteLog(log: MoodLog)

    @Query("DELETE FROM mood_logs")
    suspend fun clearAllLogs()
}
