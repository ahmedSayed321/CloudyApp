package com.example.cloudyapp.data.repo

import com.example.cloudyapp.data.data_source.remote_data_source.RemoteDataSource
import com.example.cloudyapp.data.model.DailyForecastResponse
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import retrofit2.Response

class RemoteWeatherRepo(private val remoteDataSource: RemoteDataSource) {


    suspend fun getCurrentWeather(lat: Double,lon: Double,lang: String,units: String): Response<WeatherResponse>{
        return remoteDataSource.getCurrentWeather(lat,lon, lang = lang, units = units)
    }

    suspend fun getCurrentHourlyWeather(q: String,lang: String,units: String): Response<HourlyForecastResponse>{
        return remoteDataSource.getCurrentHourlyWeather(q = q,lang= lang ,units = units)
    }

    suspend fun getCurrentDailyWeather(q: String,lang: String,units: String): Response<DailyForecastResponse>{
        return remoteDataSource.getCurrentDailyWeather(q = q, lang = lang, units = units)
    }



}