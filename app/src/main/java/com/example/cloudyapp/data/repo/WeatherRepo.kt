package com.example.cloudyapp.data.repo

import com.example.cloudyapp.data.data_source.remote_data_source.RemoteDataSource
import com.example.cloudyapp.data.model.WeatherResponse
import retrofit2.Response

class WeatherRepo(private val remoteDataSource: RemoteDataSource) {


    suspend fun getCurrentWeather(lat: Double,lon: Double): Response<WeatherResponse>{
        return remoteDataSource.getCurrentWeather(lat,lon)
    }



}