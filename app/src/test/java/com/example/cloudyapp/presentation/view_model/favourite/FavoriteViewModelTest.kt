package com.example.cloudyapp.presentation.view_model.favourite

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.data.repo.local.LocalWeatherRepo
import com.example.cloudyapp.data.repo.remote.RemoteWeatherRepo
import com.example.cloudyapp.presentation.view_model.home.FavoritesUiState
import com.example.cloudyapp.presentation.view_model.home.WeatherDetailUiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var localRepo: LocalWeatherRepo
    private lateinit var remoteRepo: RemoteWeatherRepo
    private lateinit var viewModel: FavoriteViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        localRepo = mockk(relaxed = true)
        remoteRepo = mockk(relaxed = true)

        coEvery { localRepo.getAllFavoritePlaces() } returns flowOf(emptyList())

        viewModel = FavoriteViewModel(localRepo, remoteRepo)
    }

    @Test
    fun addWeatherToFavorites_callsLocalRepoInsert_andDismissesBottomSheet() = runTest {
        val weather = mockk<WeatherResponse>(relaxed = true)
        val lat = 30.0
        val lon = 31.0

        val place = FavoritePlace(
            cityName = "Cairo",
            id = 1,
            lat = lat,
            lon = lon,
            weatherResponse = weather
        )

        coEvery { localRepo.insertFavoritePlace(place) } just runs

        viewModel.addWeatherToFavorites(weather, lat, lon)
        advanceUntilIdle()

        coVerify(exactly = 1) { localRepo.insertFavoritePlace(place) }
        assertEquals(false, viewModel.showBottomSheet.value)
        assertEquals(WeatherDetailUiState.Idle, viewModel.weatherDetailState.value)
    }
    @Test
    fun removeFavorite_callsLocalRepoDelete() = runTest {
        val place = mockk<FavoritePlace>()
        coEvery { localRepo.deleteFavoritePlace(place) } just runs

        viewModel.removeFavorite(place)
        advanceUntilIdle()

        coVerify(exactly = 1) { localRepo.deleteFavoritePlace(place) }
    }

    @Test
    fun favoritesState_collectsFromLocalRepo() = runTest {
        val fakeList = listOf<FavoritePlace>()
        coEvery { localRepo.getAllFavoritePlaces() } returns flowOf(fakeList)

        val vm = FavoriteViewModel(localRepo, remoteRepo)
        advanceUntilIdle()

        assert(vm.favoritesState.value is FavoritesUiState.Success)
        assertEquals(fakeList, (vm.favoritesState.value as FavoritesUiState.Success).data)
    }
}