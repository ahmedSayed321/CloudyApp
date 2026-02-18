package com.example.cloudyapp.data.repo

import DailyForecastResponse
import com.example.cloudyapp.data.data_source.remote_data_source.RemoteDataSource
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import retrofit2.Response

class WeatherRepo(private val remoteDataSource: RemoteDataSource) {


    suspend fun getCurrentWeather(lat: Double,lon: Double): Response<WeatherResponse>{
        return remoteDataSource.getCurrentWeather(lat,lon)
    }

    suspend fun getCurrentHourlyWeather(q: String): Response<HourlyForecastResponse>{
        return remoteDataSource.getCurrentHourlyWeather(q = q)
    }

    suspend fun getCurrentDailyWeather(q: String): Response<DailyForecastResponse>{
        return remoteDataSource.getCurrentDailyWeather(q = q)
    }



}