package com.example.cloudyapp.data.repo

import android.content.Context
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData

class LocalWeatherRepo (private val context: Context){

    private val localData = LocalPrefsData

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


}