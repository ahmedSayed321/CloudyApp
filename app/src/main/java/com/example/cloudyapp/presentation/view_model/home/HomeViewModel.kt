package com.example.cloudyapp.presentation.view_model.home

import DailyForecastResponse
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cloudyapp.utilites.WeatherState
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.data.repo.LocalWeatherRepo
import com.example.cloudyapp.data.repo.RemoteWeatherRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val remoteWeatherRepo: RemoteWeatherRepo,context: Context) : ViewModel(){


    private val localRepo : LocalWeatherRepo = LocalWeatherRepo(context)

    val language = localRepo.getLanguage()
    val units = localRepo.getTemperature()


    private val _weatherState = MutableStateFlow<WeatherState<WeatherResponse>>(WeatherState.Loading)
    val weatherState : StateFlow<WeatherState<WeatherResponse>> = _weatherState.asStateFlow()


    private val _hourlyState = MutableStateFlow<WeatherState<HourlyForecastResponse>>(WeatherState.Loading)
    val hourlyState : StateFlow<WeatherState<HourlyForecastResponse>> = _hourlyState.asStateFlow()

    private val _dailyState = MutableStateFlow<WeatherState<DailyForecastResponse>>(WeatherState.Loading)
    val dailyState : StateFlow<WeatherState<DailyForecastResponse>> = _dailyState.asStateFlow()

    fun getCurrentWeather(lat: Double,lon: Double){

        viewModelScope.launch{

            val current = launch {
                _weatherState.value = WeatherState.Loading

                try {
                    _weatherState.value = WeatherState.Loading
                    val response = remoteWeatherRepo.getCurrentWeather(lat,lon, lang = language, units = units)

                    if (lat != null && lon != null) {

                    }

                    if (response.isSuccessful) {
                        response.body()?.let {
                            _weatherState.value = WeatherState.Success(it)
                        } ?: run {
                            _weatherState.value =
                                WeatherState.Error("Empty response body")
                        }}else{
                        _weatherState.value = WeatherState.Error("Error Something went wrong : ${response.code()}")

                    }
                }catch (e: Exception){
                    _weatherState.value = WeatherState.Error(e.message.toString())

                }
            }

            current.join()


            val cityName = when(val state = _weatherState.value) {
                is WeatherState.Success -> state.data.name
                else -> return@launch
            }

            val hourly = launch {
                _hourlyState.value = WeatherState.Loading

                val response = remoteWeatherRepo.getCurrentHourlyWeather(cityName, lang = language, units = units)

                if (response.isSuccessful){
                    val data = response.body()
                    if(data != null) {
                        _hourlyState.value = WeatherState.Success(data)
                    }
                }else{
                    _hourlyState.value = WeatherState.Error(response.code().toString())
                }
            }

            var daily = launch {
                _dailyState.value = WeatherState.Loading

                val response = remoteWeatherRepo.getCurrentDailyWeather(cityName, lang = language, units = units)

                if (response.isSuccessful){
                    val data = response.body()
                    if(data != null) {
                        _dailyState.value = WeatherState.Success(data)
                    }
                }else{
                    _dailyState.value = WeatherState.Error(response.code().toString())
                }



        }

    }


}

class HomeViewModelFactory(
    private val repo: RemoteWeatherRepo,
    private val context: Context
    ) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(repo, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
}