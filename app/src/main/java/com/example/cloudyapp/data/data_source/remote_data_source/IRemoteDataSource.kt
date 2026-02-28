package com.example.cloudyapp.data.data_source.remote_data_source
import com.example.cloudyapp.data.model.DailyForecastResponse
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import retrofit2.Response

interface IRemoteDataSource {

    suspend fun getCurrentWeather(
        lat: Double,
        lon: Double,
        lang: String,
        units: String
    ): Response<WeatherResponse>

    suspend fun getCurrentHourlyWeather(
        q: String,
        lang: String,
        units: String
    ): Response<HourlyForecastResponse>

    suspend fun getCurrentDailyWeather(
        q: String,
        lang: String,
        units: String
    ): Response<DailyForecastResponse>
}