package com.example.cloudyapp.data.model

import com.google.gson.annotations.SerializedName

data class DailyForecastResponse(

    @SerializedName("city")
    val city: City,

    @SerializedName("list")
    val list: List<DailyItem>
)

data class City(
    @SerializedName("timezone")
    val timezone: Int
)

data class DailyItem(
    @SerializedName("dt")
    val dt: Long,

    @SerializedName("temp")
    val temp: Temp,

    @SerializedName("weather")
    val weather: List<Weather>
)

data class Temp(
    @SerializedName("day")
    val day: Double
)

