package com.example.cloudyapp.data.repo

import android.content.Context
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.data.model.FavoritePlace

class LocalWeatherRepo (private val context: Context,private val localDataSource : LocalDataSource){

    private val localData = LocalPrefsData

      // Shared Preferences for location
     fun saveLocation(lat: Double, lon: Double) =
        localData.saveLocation(context, lat, lon)

     fun getLat(): Double? =
        localData.getLat(context)

     fun getLon(): Double? =
        localData.getLon(context)

     fun clearLocation() =
        localData.clear(context)

    fun saveLanguage(value: String) =
        localData.saveLanguage(context, value)

    fun getLanguage(): String =
        localData.getLanguage(context)

    fun saveTemperature(value: String) =
        localData.saveTemperature(context, value)

    fun getTemperature(): String =
        localData.getTemperature(context)

    fun saveWindUnit(value: String) =
        localData.saveWindUnit(context, value)

    fun getWindUnit(): String =
        localData.getWindUnit(context)

    fun getLocationType():String = localData.getLocationType(context)

    fun saveLocationType(value: String) = localData.saveLocationType(context,value)





    // Local Database for favorite places
    suspend fun insertFavoritePlace(favoritePlace: FavoritePlace) {
         localDataSource.insertFavoriteLocation(favoritePlace)

    }

    suspend fun deleteFavoritePlace(favoritePlace: FavoritePlace) {
        localDataSource.deleteFavoriteLocation(favoritePlace)
    }

    fun getAllFavoritePlaces(): kotlinx.coroutines.flow.Flow<List<FavoritePlace>> {
        return localDataSource.getAllFavorites()
    }

}