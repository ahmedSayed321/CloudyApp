package com.example.cloudyapp.presentation.view_model.settings

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.db.DatabaseProvider
import com.example.cloudyapp.data.repo.local.LocalWeatherRepo

class SettingsViewModel(application: Application)
    : AndroidViewModel(application) {

    private val repo = LocalWeatherRepo(
        application, LocalDataSource(
            DatabaseProvider.getDatabase(context = application).favoriteLocationDao(),
            DatabaseProvider.getDatabase(context = application).alertDao()
        )
    )

    private val _language = mutableStateOf(repo.getLanguage())
    val language: State<String> = _language

    private val _temperature = mutableStateOf(repo.getTemperature())
    val temperature: State<String> = _temperature

    private val _wind = mutableStateOf(repo.getWindUnit())
    val wind: State<String> = _wind

    private val _location = mutableStateOf(repo.getLocationType())
    val location: State<String> = _location

    fun updateLanguage(value: String) {
        _language.value = value
        repo.saveLanguage(value)
        val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(value)
        AppCompatDelegate.setApplicationLocales(appLocale)
    }

    fun updateTemperature(value: String) {
        _temperature.value = value
        repo.saveTemperature(value)
    }

    fun updateWind(value: String) {
        _wind.value = value
        repo.saveWindUnit(value)
    }

    fun updateLocationType(value: String){
        _location.value = value
        repo.saveLocationType(value)
    }
}