package com.example.cloudyapp.presentation.view_model.home

import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.model.WeatherResponse

sealed class FavoritesUiState {
    object Loading : FavoritesUiState()
    data class Success(val data: List<FavoritePlace>) : FavoritesUiState()
    data class Error(val message: String) : FavoritesUiState()
}

sealed class WeatherDetailUiState {
    object Idle : WeatherDetailUiState()
    object Loading : WeatherDetailUiState()
    data class Success(val data: WeatherResponse) : WeatherDetailUiState()
    data class Error(val message: String) : WeatherDetailUiState()
}