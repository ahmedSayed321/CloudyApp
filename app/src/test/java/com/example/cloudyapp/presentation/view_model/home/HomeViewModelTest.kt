package com.example.cloudyapp.presentation.view_model.home

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.test.core.app.ApplicationProvider
import com.example.cloudyapp.data.model.DailyForecastResponse
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.data.repo.remote.IRemoteWeatherRepo
import com.example.cloudyapp.utilites.WeatherState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response


@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var repo : IRemoteWeatherRepo
    private lateinit var context: Context
    private lateinit var viewModel: HomeViewModel


    @Before
    fun setUp() {
    Dispatchers.setMain(StandardTestDispatcher())
    repo = mockk()
    context = mockk(relaxed = true)
    viewModel = HomeViewModel(repo, context)
    }

    @Test
    fun getCurrentWeather_takesLatAndLon_returnsWeatherResponse() = runTest {
        // Given
        val lat = 30.0
        val lon = 31.0

        val fakeWeather = mockk<WeatherResponse>(relaxed = true)
        val  response = Response.success(fakeWeather)

        coEvery {
            repo.getCurrentWeather(lat,lon, lang = any(), units = any())
        }returns response

        // When
        viewModel.getCurrentWeather(lat = lat, lon = lon)

        advanceUntilIdle()
        // Then
        assert(viewModel.weatherState.value is WeatherState.Success)


    }

    @Test
    fun getHourlyWeather_takesLatAndLon_returnsHourlyForecastResponse() = runTest {
        // Given
        val lat = 30.0
        val lon = 31.0

        val fakeHourlyForecast = mockk<HourlyForecastResponse>(relaxed = true)
        val  response = Response.success(fakeHourlyForecast)

        coEvery {
            repo.getCurrentHourlyWeather(lat,lon, lang = any(), units = any())
        }returns response

        // When
        viewModel.getHourlyWeather(lat = lat, lon = lon)

        advanceUntilIdle()
        // Then
        assert(viewModel.hourlyState.value is WeatherState.Success)
    }

    @Test
    fun getDailyWeather_takesLatAndLon_returnsDailyForecastResponse() = runTest {
        // Given
        val lat = 30.0
        val lon = 31.0

        val fakeDailyForecast = mockk<DailyForecastResponse>(relaxed = true)
        val  response = Response.success(fakeDailyForecast)

        coEvery {
            repo.getCurrentDailyWeather(lat,lon, lang = any(), units = any())
        }returns response

        // When
        viewModel.getDailyWeather(lat = lat, lon = lon)

        advanceUntilIdle()
        // Then
        assert(viewModel.dailyState.value is WeatherState.Success)
    }
}