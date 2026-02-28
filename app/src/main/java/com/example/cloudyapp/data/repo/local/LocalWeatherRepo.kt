package com.example.cloudyapp.data.repo.local

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.cloudyapp.data.data_source.local_data_source.ILocalDataSource
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.data.model.AlertEntity
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.worker.AlertWorker
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import java.util.concurrent.TimeUnit

class LocalWeatherRepo (private val context: Context, private val localDataSource : ILocalDataSource) : ILocalWeatherRepo {

    private val localData = LocalPrefsData

      // Shared Preferences for location
    override fun saveLanguage(value: String) = localData.saveLanguage(context, value)

    override fun getLanguage(): String = localData.getLanguage(context)

    override fun saveTemperature(value: String) = localData.saveTemperature(context, value)

    override fun getTemperature(): String = localData.getTemperature(context)

    override fun saveWindUnit(value: String) = localData.saveWindUnit(context, value)

    override fun getWindUnit(): String = localData.getWindUnit(context)

    override fun getLocationType():String = localData.getLocationType(context)

    override fun saveLocationType(value: String) = localData.saveLocationType(context,value)





    // Local Database for favorite places
    override suspend fun insertFavoritePlace(favoritePlace: FavoritePlace) =
         localDataSource.insertFavoriteLocation(favoritePlace)



    override suspend fun deleteFavoritePlace(favoritePlace: FavoritePlace) =
        localDataSource.deleteFavoriteLocation(favoritePlace)


    override fun getAllFavoritePlaces(): Flow<List<FavoritePlace>> =
         localDataSource.getAllFavorites()



    // Local Database for alerts

    override fun getAllAlerts(): Flow<List<AlertEntity>> = localDataSource.getAllAlerts()

    override suspend fun addAlert(alert: AlertEntity) {
        val insertedId = localDataSource.insertAlert(alert)

        val delay = alert.startTime - System.currentTimeMillis()
        val safeDelay = if (delay > 0) delay else 0L

        val inputData = workDataOf(
            AlertWorker.Companion.KEY_ALERT_TYPE to alert.type,
            AlertWorker.Companion.KEY_ALERT_ID to insertedId.toInt()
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

    override suspend fun deleteAlert(alert: AlertEntity) {
        if (alert.workerId.isNotEmpty()) {
            WorkManager.getInstance(context)
                .cancelWorkById(UUID.fromString(alert.workerId))
        }
        localDataSource.deleteAlert(alert)
    }



}