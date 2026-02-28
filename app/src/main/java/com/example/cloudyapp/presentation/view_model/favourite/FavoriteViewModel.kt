//package com.example.cloudyapp.presentation.view_model.home
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//import androidx.lifecycle.viewModelScope
//import com.example.cloudyapp.data.model.FavoritePlace
//import com.example.cloudyapp.data.model.WeatherResponse
//import com.example.cloudyapp.data.repo.local.LocalWeatherRepo
//import com.example.cloudyapp.data.repo.remote.RemoteWeatherRepo
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.SharingStarted
//import kotlinx.coroutines.flow.stateIn
//import kotlinx.coroutines.launch
//
//class FavoriteViewModel(
//    private val localRepo: LocalWeatherRepo,
//    private val remoteWeatherRepo: RemoteWeatherRepo
//) : ViewModel() {
//
//    val language = localRepo.getLanguage()
//
//
//    val favoritePlaces: StateFlow<List<FavoritePlace>> =
//        localRepo.getAllFavoritePlaces()
//            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
//
//    private val _weatherDetail = MutableStateFlow<WeatherResponse?>(null)
//    val weatherDetail: StateFlow<WeatherResponse?> = _weatherDetail
//
//    private val _showBottomSheet = MutableStateFlow(false)
//    val showBottomSheet: StateFlow<Boolean> = _showBottomSheet
//
//    private val _selectedLocation = MutableStateFlow<Pair<Double, Double>?>(null)
//    val selectedLocation: StateFlow<Pair<Double, Double>?> = _selectedLocation
//
//    fun addWeatherToFavorites(weather: WeatherResponse, lat: Double, lon: Double) {
//        val place = FavoritePlace(
//            cityName = weather.name,
//            lat = lat,
//            lon = lon,
//            weatherResponse = weather
//        )
//        viewModelScope.launch {
//            localRepo.insertFavoritePlace(place)
//            _showBottomSheet.value = false
//            _weatherDetail.value = null
//        }
//    }
//
//    fun removeFavorite(place: FavoritePlace) {
//        viewModelScope.launch {
//            localRepo.deleteFavoritePlace(place)
//        }
//    }
//
//    fun onLocationPicked(lat: Double, lon: Double) {
//        _selectedLocation.value = lat to lon
//        viewModelScope.launch {
//            try {
//                val response = remoteWeatherRepo.getCurrentWeather(lat, lon, "en", "metric")
//                if (response.isSuccessful) {
//                    _weatherDetail.value = response.body()
//                    _showBottomSheet.value = true
//                }
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//    }
//
//    fun dismissBottomSheet() {
//        _showBottomSheet.value = false
//    }
//}
//
//class FavoriteViewModelFactory(
//    private val localRepo: LocalWeatherRepo,
//    private val remoteWeatherRepo: RemoteWeatherRepo
//) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(FavoriteViewModel::class.java)) {
//            @Suppress("UNCHECKED_CAST")
//            return FavoriteViewModel(localRepo, remoteWeatherRepo) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}


package com.example.cloudyapp.presentation.view_model.favourite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.data.repo.local.LocalWeatherRepo
import com.example.cloudyapp.data.repo.remote.RemoteWeatherRepo
import com.example.cloudyapp.presentation.view_model.home.FavoritesUiState
import com.example.cloudyapp.presentation.view_model.home.WeatherDetailUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class FavoriteViewModel(
    private val localRepo: LocalWeatherRepo,
    private val remoteWeatherRepo: RemoteWeatherRepo
) : ViewModel() {

    val language = localRepo.getLanguage()

    private val _favoritesState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val favoritesState: StateFlow<FavoritesUiState> = _favoritesState

    private val _weatherDetailState = MutableStateFlow<WeatherDetailUiState>(WeatherDetailUiState.Idle)
    val weatherDetailState: StateFlow<WeatherDetailUiState> = _weatherDetailState

    private val _showBottomSheet = MutableStateFlow(false)
    val showBottomSheet: StateFlow<Boolean> = _showBottomSheet

    private val _selectedLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val selectedLocation: StateFlow<Pair<Double, Double>?> = _selectedLocation

    init {
        collectFavorites()
    }

    private fun collectFavorites() {
        viewModelScope.launch {
            _favoritesState.value = FavoritesUiState.Loading
            localRepo.getAllFavoritePlaces()
                .catch { e ->
                    _favoritesState.value = FavoritesUiState.Error(
                        e.message ?: "Unknown error"
                    )
                }
                .collect { places ->
                    _favoritesState.value = FavoritesUiState.Success(places)
                }
        }
    }

    fun onLocationPicked(lat: Double, lon: Double) {
        _selectedLocation.value = lat to lon
        viewModelScope.launch {
            _weatherDetailState.value = WeatherDetailUiState.Loading
            try {
                val response = remoteWeatherRepo.getCurrentWeather(lat, lon, "en", "metric")
                if (response.isSuccessful && response.body() != null) {
                    _weatherDetailState.value = WeatherDetailUiState.Success(response.body()!!)
                    _showBottomSheet.value = true
                } else {
                    _weatherDetailState.value = WeatherDetailUiState.Error(
                        "Server error: ${response.code()}"
                    )
                }
            } catch (e: Exception) {
                _weatherDetailState.value = WeatherDetailUiState.Error(
                    e.message ?: "Network error"
                )
            }
        }
    }

    fun addWeatherToFavorites(weather: WeatherResponse, lat: Double, lon: Double) {
        val place = FavoritePlace(
            cityName = weather.name,
            lat = lat,
            lon = lon,
            weatherResponse = weather
        )
        viewModelScope.launch {
            localRepo.insertFavoritePlace(place)
            dismissBottomSheet()
        }
    }

    fun removeFavorite(place: FavoritePlace) {
        viewModelScope.launch {
            localRepo.deleteFavoritePlace(place)
        }
    }

    fun dismissBottomSheet() {
        _showBottomSheet.value = false
        _weatherDetailState.value = WeatherDetailUiState.Idle
    }
}

class FavoriteViewModelFactory(
    private val localRepo: LocalWeatherRepo,
    private val remoteWeatherRepo: RemoteWeatherRepo
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavoriteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FavoriteViewModel(localRepo, remoteWeatherRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}