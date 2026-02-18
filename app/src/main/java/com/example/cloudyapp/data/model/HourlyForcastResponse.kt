package com.example.cloudyapp.data.model

import com.google.gson.annotations.SerializedName

data class HourlyForecastResponse(

    @SerializedName("city")
    val city: City,

    @SerializedName("cod")
    val code: String,

    @SerializedName("message")
    val message: Int,

    @SerializedName("cnt")
    val cnt: Int,

    @SerializedName("list")
    val list: List<HourlyForecastItem>
)

data class City(

    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("coord")
    val coord: Coord,

    @SerializedName("country")
    val country: String,

    @SerializedName("population")
    val population: Int,

    @SerializedName("timezone")
    val timezone: Int,

    @SerializedName("sunrise")
    val sunrise: Long,

    @SerializedName("sunset")
    val sunset: Long
)

data class HourlyForecastItem(

    @SerializedName("dt")
    val dt: Long,

    @SerializedName("main")
    val main: Main,

    @SerializedName("weather")
    val weather: List<Weather>,

    @SerializedName("clouds")
    val clouds: Clouds,

    @SerializedName("wind")
    val wind: Wind,

    @SerializedName("visibility")
    val visibility: Int,

    @SerializedName("pop")
    val pop: Double,

    @SerializedName("dt_txt")
    val dtTxt: String
)

//data class Main(
//
//    @SerializedName("temp")
//    val temp: Double,
//
//    @SerializedName("feels_like")
//    val feelsLike: Double,
//
//    @SerializedName("temp_min")
//    val tempMin: Double,
//
//    @SerializedName("temp_max")
//    val tempMax: Double,
//
//    @SerializedName("pressure")
//    val pressure: Int,
//
//    @SerializedName("humidity")
//    val humidity: Int
//)
//
//data class Clouds(
//
//    @SerializedName("all")
//    val all: Int
//)
//
//data class Wind(
//
//    @SerializedName("speed")
//    val speed: Double,
//
//    @SerializedName("deg")
//    val deg: Int,
//
//    @SerializedName("gust")
//    val gust: Double?
//)
//
//data class Coord(
//
//    @SerializedName("lat")
//    val lat: Double,
//
//    @SerializedName("lon")
//    val lon: Double
//)
//
//data class Weather(
//
//    @SerializedName("id")
//    val id: Int,
//
//    @SerializedName("main")
//    val main: String,
//
//    @SerializedName("description")
//    val description: String,
//
//    @SerializedName("icon")
//    val icon: String
//)
