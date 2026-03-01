package com.example.cloudyapp.presentation.view_model.home

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.db.AppDatabase
import com.example.cloudyapp.data.db.DatabaseProvider
import com.example.cloudyapp.data.model.DailyForecastResponse
import com.example.cloudyapp.utilites.WeatherState
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.data.repo.local.LocalWeatherRepo
import com.example.cloudyapp.data.repo.remote.IRemoteWeatherRepo
import com.example.cloudyapp.data.repo.remote.RemoteWeatherRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val remoteWeatherRepo: IRemoteWeatherRepo, context: Context) : ViewModel(){



    private val localRepo : LocalWeatherRepo = LocalWeatherRepo(context, LocalDataSource(
        DatabaseProvider.getDatabase(context).favoriteLocationDao(),
        DatabaseProvider.getDatabase(context).alertDao()))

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

                _weatherState.value = WeatherState.Loading

                try {
                    _weatherState.value = WeatherState.Loading
                    val response = remoteWeatherRepo.getCurrentWeather(lat,lon, lang = language, units = units)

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


}
    fun getHourlyWeather(lat: Double,lon: Double){

        viewModelScope.launch {
            _hourlyState.value = WeatherState.Loading

            try {
                val hourlyResponse = remoteWeatherRepo.getCurrentHourlyWeather(lat = lat, lon = lon, lang = language, units = units)
                if (hourlyResponse.isSuccessful){
                    val data = hourlyResponse.body()
                    if(data != null) {
                        _hourlyState.value = WeatherState.Success(data)
                    }
                }else{
                    _hourlyState.value = WeatherState.Error(hourlyResponse.code().toString())
                }
            }catch (e: Exception){
                _hourlyState.value = WeatherState.Error(e.message.toString())
            }

        }

    }

    fun getDailyWeather(lat: Double,lon: Double){

        viewModelScope.launch {
            _dailyState.value = WeatherState.Loading

            try {
                val dailyResponse = remoteWeatherRepo.getCurrentDailyWeather(lat = lat , lon = lon, lang = language, units = units)

                Log.i("HomeViewModel", "getCurrentWeather: " + dailyResponse.body())
                if (dailyResponse.isSuccessful){
                    val data = dailyResponse.body()
                    if(data != null) {
                        _dailyState.value = WeatherState.Success(data)
                    }
                }else{
                    _dailyState.value = WeatherState.Error(dailyResponse.code().toString())
                    Log.i("HomeViewModel", "getCurrentWeather: " + dailyResponse.code().toString())

                }

            } catch (e: Exception) {
                _dailyState.value = WeatherState.Error(e.message.toString())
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