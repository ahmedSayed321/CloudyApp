package com.example.cloudyapp.data.repo.remote

import com.example.cloudyapp.data.data_source.remote_data_source.IRemoteDataSource
import com.example.cloudyapp.data.model.DailyForecastResponse
import com.example.cloudyapp.data.model.HourlyForecastResponse
import com.example.cloudyapp.data.model.WeatherResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class RemoteWeatherRepoTest {

    private lateinit var repo: RemoteWeatherRepo
    private lateinit var fakeDataSource: IRemoteDataSource

    @Before
    fun setUp() {
     fakeDataSource = mockk()
     repo = RemoteWeatherRepo(fakeDataSource)
    }

    @Test
    fun getCurrentWeather_returnsSuccessResponse_whenApiCallIsSuccessful() = runTest {
        //Given
        val fakeResponse = mockk<Response<WeatherResponse>>()

        val lat = 30.0
        val lon = 31.0
        val lang = "en"
        val units = "metric"

        //When
        coEvery {
            fakeDataSource.getCurrentWeather(lat, lon, lang, units)

        } returns fakeResponse

        val response = repo.getCurrentWeather(lat, lon, lang, units)


        //Then
        Assert.assertEquals(response, fakeResponse)
    }

    @Test
    fun getHourlyWeather_returnsSuccessResponse_whenApiCallIsSuccessful() = runTest {
        //Given
        val fakeResponse = mockk<Response<HourlyForecastResponse>>()
        val lat = 30.0
        val lon = 31.0
        val lang = "en"
        val units = "metric"

        //When
        coEvery {
            fakeDataSource.getCurrentHourlyWeather( lat,lon, lang, units)
        } returns fakeResponse

        val response = repo.getCurrentHourlyWeather(lat , lon, lang, units)

        //Then
        Assert.assertEquals(response, fakeResponse)
    }

    @Test
    fun getDailyWeather_returnsSuccessResponse_whenApiCallIsSuccessful() = runTest {
        //Given
        val fakeResponse = mockk<Response<DailyForecastResponse>>()

        val lat = 30.0
        val lon = 31.0
        val lang = "en"
        val units = "metric"

        //When
        coEvery {
            fakeDataSource.getCurrentDailyWeather(lat , lon, lang, units)
        } returns fakeResponse

        val response = repo.getCurrentDailyWeather(lat , lon, lang, units)

        //Then
        Assert.assertEquals(response, fakeResponse)

    }


}