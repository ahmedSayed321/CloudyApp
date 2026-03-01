package com.example.cloudyapp.data.data_source.remote_data_source

import com.example.cloudyapp.data.model.DailyForecastResponse
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.data.network.RetrofitHelper
import retrofit2.Response

class RemoteDataSource : IRemoteDataSource {

    override suspend fun getCurrentWeather(lat: Double,lon: Double,lang: String,units: String): Response<WeatherResponse>{
        return RetrofitHelper.retrofitService.getCurrentWeather(lat,lon, lang = lang, units = units)
    }

    override suspend fun getCurrentHourlyWeather(lat: Double,lon: Double,lang: String,units: String): Response<HourlyForecastResponse>{
        return RetrofitHelper.retrofitService.getHourlyWeather(lon = lon, lat = lat, lang = lang, units = units)
    }

    override suspend fun getCurrentDailyWeather(lat: Double,lon: Double,lang: String,units: String): Response<DailyForecastResponse>{
        return RetrofitHelper.retrofitService.getDailyWeather(lon = lon, lat = lat, lang = lang, units = units)
    }


}