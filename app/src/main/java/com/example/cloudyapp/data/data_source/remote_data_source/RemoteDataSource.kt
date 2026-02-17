package com.example.cloudyapp.data.data_source.remote_data_source

import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.data.network.RetrofitHelper
import retrofit2.Response

class RemoteDataSource {


    suspend fun getCurrentWeather(lat: Double,lon: Double): Response<WeatherResponse>{

        return RetrofitHelper.retrofitService.getCurrentWeather(lat,lon)
    }


}