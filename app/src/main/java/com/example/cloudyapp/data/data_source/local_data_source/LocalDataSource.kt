package com.example.cloudyapp.data.data_source.local_data_source

import com.example.cloudyapp.data.db.FavoriteDao
import com.example.cloudyapp.data.model.FavoritePlace
import kotlinx.coroutines.flow.Flow

    class LocalDataSource(private val favoriteLocationDao: FavoriteDao) {

        suspend fun insertFavoriteLocation(location: FavoritePlace) {
            favoriteLocationDao.insert(location)
        }

        suspend fun deleteFavoriteLocation(location: FavoritePlace) {
            favoriteLocationDao.delete(location)
        }

        fun getAllFavorites(): Flow<List<FavoritePlace>> {
            return favoriteLocationDao.getAllFavorites()
        }
    }
