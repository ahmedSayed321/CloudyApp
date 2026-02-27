package com.example.cloudyapp.data.repo

import android.content.Context
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.data.model.FavoritePlace
import androidx.work.*
import com.example.cloudyapp.data.model.AlertEntity
import com.example.cloudyapp.worker.AlertWorker
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class LocalWeatherRepo (private val context: Context,private val localDataSource : LocalDataSource){

    private val localData = LocalPrefsData

      // Shared Preferences for location
     fun saveLocation(lat: Double, lon: Double) = localData.saveLocation(context, lat, lon)

     fun getLat(): Double? = localData.getLat(context)

     fun getLon(): Double? = localData.getLon(context)

     fun clearLocation() = localData.clear(context)

    fun saveLanguage(value: String) = localData.saveLanguage(context, value)

    fun getLanguage(): String = localData.getLanguage(context)

    fun saveTemperature(value: String) = localData.saveTemperature(context, value)

    fun getTemperature(): String = localData.getTemperature(context)

    fun saveWindUnit(value: String) = localData.saveWindUnit(context, value)

    fun getWindUnit(): String = localData.getWindUnit(context)

    fun getLocationType():String = localData.getLocationType(context)

    fun saveLocationType(value: String) = localData.saveLocationType(context,value)





    // Local Database for favorite places
    suspend fun insertFavoritePlace(favoritePlace: FavoritePlace) =
         localDataSource.insertFavoriteLocation(favoritePlace)



    suspend fun deleteFavoritePlace(favoritePlace: FavoritePlace) =
        localDataSource.deleteFavoriteLocation(favoritePlace)


    fun getAllFavoritePlaces(): Flow<List<FavoritePlace>> =
         localDataSource.getAllFavorites()



    // Local Database for alerts

    fun getAllAlerts(): Flow<List<AlertEntity>> = localDataSource.getAllAlerts()

    suspend fun addAlert(alert: AlertEntity) {
        val insertedId = localDataSource.insertAlert(alert)

        val delay = alert.startTime - System.currentTimeMillis()
        val safeDelay = if (delay > 0) delay else 0L

        val inputData = workDataOf(
            AlertWorker.KEY_ALERT_TYPE to alert.type,
            AlertWorker.KEY_ALERT_ID to insertedId.toInt()
        )

        val workRequest = OneTimeWorkRequestBuilder<AlertWorker>()
            .setInitialDelay(safeDelay, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)

        localDataSource.updateWorkerId(insertedId.toInt(), workRequest.id.toString())
    }

    suspend fun deleteAlert(alert: AlertEntity) {
        if (alert.workerId.isNotEmpty()) {
            WorkManager.getInstance(context)
                .cancelWorkById(java.util.UUID.fromString(alert.workerId))
        }
        localDataSource.deleteAlert(alert)
    }



}