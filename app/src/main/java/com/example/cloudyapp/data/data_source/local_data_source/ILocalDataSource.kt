package com.example.cloudyapp.data.data_source.local_data_source

import com.example.cloudyapp.data.model.AlertEntity
import com.example.cloudyapp.data.model.FavoritePlace
import kotlinx.coroutines.flow.Flow

interface ILocalDataSource {

    // Favorites
    suspend fun insertFavoriteLocation(location: FavoritePlace)
    suspend fun deleteFavoriteLocation(location: FavoritePlace)
    fun getAllFavorites(): Flow<List<FavoritePlace>>

    // Alerts
    fun getAllAlerts(): Flow<List<AlertEntity>>
    suspend fun insertAlert(alert: AlertEntity): Long
    suspend fun deleteAlert(alert: AlertEntity)
    suspend fun updateWorkerId(id: Int, workerId: String)
}