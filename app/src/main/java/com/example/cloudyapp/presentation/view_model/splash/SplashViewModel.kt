package com.example.cloudyapp.presentation.view_model.splash

import android.annotation.SuppressLint
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.presentation.view.splash.SplashState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SplashViewModel(
    private val app: Application
) : AndroidViewModel(app) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(app)

    private val _uiState = MutableStateFlow<SplashState>(SplashState.Loading)
    val uiState: StateFlow<SplashState> = _uiState

    @SuppressLint("MissingPermission")
    fun loadLocation() {

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->

            if (location != null) {
                saveAndSuccess(location.latitude, location.longitude)
            } else {
                getLastLocation()
            }

        }.addOnFailureListener {
            getLastLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLastLocation() {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    saveAndSuccess(location.latitude, location.longitude)
                } else {
                    getSavedLocation()
                }
            }
            .addOnFailureListener {
                getSavedLocation()
            }
    }

    private fun getSavedLocation() {
        val lat = LocalPrefsData.getLat(app)
        val lng = LocalPrefsData.getLon(app)

        if (lat != null && lng != null) {
            _uiState.value = SplashState.Success(lat, lng)
        } else {
            _uiState.value = SplashState.Error("No location available")
        }
    }

    private fun saveAndSuccess(lat: Double, lng: Double) {
        LocalPrefsData.saveLocation(app, lat, lng)
        _uiState.value = SplashState.Success(lat, lng)
    }
}