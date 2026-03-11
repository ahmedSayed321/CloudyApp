package com.example.cloudyapp.data.repo.remote

import com.example.cloudyapp.data.data_source.remote_data_source.IRemoteDataSource
import com.example.cloudyapp.data.data_source.remote_data_source.RemoteDataSource
import com.example.cloudyapp.data.model.DailyForecastResponse
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import retrofit2.Response

class RemoteWeatherRepo(private val remoteDataSource: IRemoteDataSource) : IRemoteWeatherRepo {


    override suspend fun getCurrentWeather(lat: Double,lon: Double,lang: String,units: String): Response<WeatherResponse> {
        return remoteDataSource.getCurrentWeather(lat,lon, lang = lang, units = units)
    }

    override suspend fun getCurrentHourlyWeather(lat: Double,lon: Double,lang: String,units: String): Response<HourlyForecastResponse> {
        return remoteDataSource.getCurrentHourlyWeather(lat,lon, lang = lang, units = units)
    }

    override suspend fun getCurrentDailyWeather(lat: Double,lon: Double,lang: String,units: String): Response<DailyForecastResponse> {
        return remoteDataSource.getCurrentDailyWeather(lat,lon, lang = lang, units = units)
    }



}