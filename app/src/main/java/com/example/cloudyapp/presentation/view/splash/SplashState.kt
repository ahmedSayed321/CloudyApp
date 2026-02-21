package com.example.cloudyapp.presentation.view.splash

sealed class SplashState {
    object Loading : SplashState()
    data class Success(val lat: Double, val lng: Double) : SplashState()
    data class Error(val message: String) : SplashState()
}