package com.example.cloudyapp


sealed class WeatherState<out T> {

    object Loading : WeatherState<Nothing>()

    data class Success<T>(val data: T) : WeatherState<T>()

    data class Error(val message: String) : WeatherState<Nothing>()
}
