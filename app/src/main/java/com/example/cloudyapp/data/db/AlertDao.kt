package com.example.cloudyapp.data.db

import androidx.room.*
import com.example.cloudyapp.data.model.AlertEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity): Long

    @Delete
    suspend fun deleteAlert(alert: AlertEntity)

    @Query("SELECT * FROM weather_alerts ORDER BY startTime ASC")
    fun getAllAlerts(): Flow<List<AlertEntity>>

    @Query("UPDATE weather_alerts SET workerId = :workerId WHERE id = :id")
    suspend fun updateWorkerId(id: Int, workerId: String)
}