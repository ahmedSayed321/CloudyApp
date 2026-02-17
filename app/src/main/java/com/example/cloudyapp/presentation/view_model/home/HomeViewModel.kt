package com.example.cloudyapp.presentation.view_model.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cloudyapp.WeatherState
import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.data.repo.WeatherRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val weatherRepo: WeatherRepo) : ViewModel(){



    private val _state = MutableStateFlow<WeatherState<WeatherResponse>>(WeatherState.Loading)

    val state : StateFlow<WeatherState<WeatherResponse>> = _state.asStateFlow()

    fun getCurrentWeather(lat: Double,lon: Double){

        viewModelScope.launch{

            _state.value = WeatherState.Loading

            try {
                val response = weatherRepo.getCurrentWeather(lat,lon)
                if (response.isSuccessful) {
                response.body()?.let {
                    _state.value = WeatherState.Success(it)
                } ?: run {
                    _state.value =
                        WeatherState.Error("Empty response body")
                }}else{
                    _state.value = WeatherState.Error("Error Something went wrong : ${response.code()}")

                }
            }catch (e: Exception){
                _state.value = WeatherState.Error(e.message.toString())

            }


        }

    }


}

class HomeViewModelFactory(
    private val repo: WeatherRepo
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}