package com.example.cloudyapp.data.repo.local

import com.example.cloudyapp.data.model.AlertEntity
import com.example.cloudyapp.data.model.FavoritePlace
import kotlinx.coroutines.flow.Flow

interface ILocalWeatherRepo {

    fun saveLanguage(value: String)
    fun getLanguage(): String

    fun saveTemperature(value: String)
    fun getTemperature(): String

    fun saveWindUnit(value: String)
    fun getWindUnit(): String

    fun getLocationType(): String
    fun saveLocationType(value: String)

    suspend fun insertFavoritePlace(favoritePlace: FavoritePlace)
    suspend fun deleteFavoritePlace(favoritePlace: FavoritePlace)
    fun getAllFavoritePlaces(): Flow<List<FavoritePlace>>

    fun getAllAlerts(): Flow<List<AlertEntity>>
    suspend fun addAlert(alert: AlertEntity)
    suspend fun deleteAlert(alert: AlertEntity)
}