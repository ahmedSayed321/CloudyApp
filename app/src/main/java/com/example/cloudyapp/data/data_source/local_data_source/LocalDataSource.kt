package com.example.cloudyapp.data.data_source.local_data_source

import com.example.cloudyapp.data.db.AlertDao
import com.example.cloudyapp.data.db.FavoriteDao
import com.example.cloudyapp.data.model.AlertEntity
import com.example.cloudyapp.data.model.FavoritePlace
import kotlinx.coroutines.flow.Flow

    class LocalDataSource(private val favoriteLocationDao: FavoriteDao,private val alertDao: AlertDao) :
        ILocalDataSource {

        //Fav Places Room Database
       override suspend fun insertFavoriteLocation(location: FavoritePlace) =
            favoriteLocationDao.insert(location)


        override suspend fun deleteFavoriteLocation(location: FavoritePlace) =
            favoriteLocationDao.delete(location)


        override fun getAllFavorites(): Flow<List<FavoritePlace>> = favoriteLocationDao.getAllFavorites()



        //Alerts Room Database
        override fun getAllAlerts(): Flow<List<AlertEntity>> = alertDao.getAllAlerts()

        override suspend fun insertAlert(alert: AlertEntity): Long = alertDao.insertAlert(alert)

        override suspend fun deleteAlert(alert: AlertEntity) = alertDao.deleteAlert(alert)

        override suspend fun updateWorkerId(id: Int, workerId: String) =
            alertDao.updateWorkerId(id, workerId)
    }
