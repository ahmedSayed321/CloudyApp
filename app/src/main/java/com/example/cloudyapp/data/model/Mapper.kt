package com.example.cloudyapp.data.model

import androidx.room.TypeConverter
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson

class WeatherTypeConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromCurrentWeather(data: WeatherResponse?): String? {
        return gson.toJson(data)
    }

    @TypeConverter
    fun toCurrentWeather(json: String?): WeatherResponse? {
        return gson.fromJson(json, WeatherResponse::class.java)
    }

    @TypeConverter
    fun fromHourlyForecast(data: HourlyForecastResponse?): String? {
        return gson.toJson(data)
    }

    @TypeConverter
    fun toHourlyForecast(json: String?): HourlyForecastResponse? {
        return gson.fromJson(json, HourlyForecastResponse::class.java)
    }

    @TypeConverter
    fun fromFiveDayForecast(data: DailyForecastResponse?): String? {
        return gson.toJson(data)
    }

    @TypeConverter
    fun toFiveDayForecast(json: String?): DailyForecastResponse? {
        return gson.fromJson(json, DailyForecastResponse::class.java)
    }

    @TypeConverter
    fun fromLatLng(latLng: LatLng?): String? {
        return latLng?.let { "${it.latitude},${it.longitude}" }
    }

    @TypeConverter
    fun toLatLng(value: String?): LatLng? {
        return value?.split(",")?.let { LatLng(it[0].toDouble(), it[1].toDouble()) }
    }
}