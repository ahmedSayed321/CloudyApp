package com.example.cloudyapp.data.model

import com.google.gson.annotations.SerializedName

data class HourlyForecastResponse(

    @SerializedName("city")
    val city: City,

    @SerializedName("list")
    val list: List<HourlyForecastItem>
)


data class HourlyForecastItem(
    @SerializedName("dt")
    val dt: Long,

    @SerializedName("main")
    val main: Main,

    @SerializedName("weather")
    val weather: List<Weather>
)

