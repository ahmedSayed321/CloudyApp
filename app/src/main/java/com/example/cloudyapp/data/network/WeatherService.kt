package com.example.cloudyapp.data.network

import com.example.cloudyapp.data.model.DailyForecastResponse
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

private const val KEY_ = "a50b3547c713e7be1ec57c696006497f"

interface WeatherService {

    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") appid: String = KEY_,
        @Query("lang") lang: String ,
        @Query("units") units: String = "metric",
    ): Response<WeatherResponse>

    @GET("data/2.5/forecast/hourly")
    suspend fun getHourlyWeather(
        @Query("appid") appid: String = KEY_,
        @Query("lang") lang: String,
        @Query("lon") lon: Double ,
        @Query("lat") lat: Double ,
        @Query("units") units: String,
        @Query("cnt") cnt: Int = 24,
        ): Response<HourlyForecastResponse>

    @GET("data/2.5/forecast/daily")
    suspend fun getDailyWeather(
        @Query("appid") appid: String = KEY_,
        @Query("lang") lang: String ,
        @Query("lon") lon: Double ,
        @Query("lat") lat: Double ,
        @Query("units") units: String,
        @Query("cnt") cnt: Int = 7,
        ): Response<DailyForecastResponse>
}