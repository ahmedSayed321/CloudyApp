package com.example.cloudyapp.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import com.example.cloudyapp.data.repo.LocalWeatherRepo

class SettingsViewModel(application: Application)
    : AndroidViewModel(application) {

    private val repo = LocalWeatherRepo(application)

    private val _language = mutableStateOf(repo.getLanguage())
    val language: State<String> = _language

    private val _temperature = mutableStateOf(repo.getTemperature())
    val temperature: State<String> = _temperature

    private val _wind = mutableStateOf(repo.getWindUnit())
    val wind: State<String> = _wind

    fun updateLanguage(value: String) {
        _language.value = value
        repo.saveLanguage(value)
    }

    fun updateTemperature(value: String) {
        _temperature.value = value
        repo.saveTemperature(value)
    }

    fun updateWind(value: String) {
        _wind.value = value
        repo.saveWindUnit(value)
    }
}