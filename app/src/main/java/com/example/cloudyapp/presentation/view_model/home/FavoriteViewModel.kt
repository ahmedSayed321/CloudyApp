package com.example.cloudyapp.presentation.view_model.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.repo.LocalWeatherRepo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoriteViewModel(
    private val repo: LocalWeatherRepo
) : ViewModel() {

    val favoritePlaces: StateFlow<List<FavoritePlace>> =
        repo.getAllFavoritePlaces()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addFavorite(place: FavoritePlace) {
        viewModelScope.launch {
            repo.insertFavoritePlace(place)
        }
    }

    fun removeFavorite(place: FavoritePlace) {
        viewModelScope.launch {
            repo.deleteFavoritePlace(place)
        }
    }
}

class FavoriteViewModelFactory(
    private val repo: LocalWeatherRepo
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavoriteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FavoriteViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}