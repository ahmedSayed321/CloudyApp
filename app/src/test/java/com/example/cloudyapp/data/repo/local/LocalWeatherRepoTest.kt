package com.example.cloudyapp.data.repo.local

import android.content.Context
import com.example.cloudyapp.data.data_source.local_data_source.ILocalDataSource
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.db.AlertDao
import com.example.cloudyapp.data.db.FavoriteDao
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.model.WeatherResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LocalWeatherRepoTest {

    private lateinit var repo: LocalWeatherRepo
    private lateinit var  fakeDataSource: ILocalDataSource
    private lateinit var context: Context
    private lateinit var favDao : FavoriteDao
    private lateinit var alertDao : AlertDao

     @Before
    fun setUp() {
        favDao = mockk<FavoriteDao>()
        alertDao = mockk<AlertDao>()
        context = mockk<Context>()
        fakeDataSource = LocalDataSource(favDao, alertDao)
        repo = LocalWeatherRepo(context,fakeDataSource)
    }

    @Test
    fun insertFavoritePlace_callsInsertFavoriteLocation_inDataSource() = runTest {

        //Given
        val fakeWeather = mockk<WeatherResponse>(relaxed = true)

        val favoritePlace = FavoritePlace(
            cityName = "Cairo",
            id = 1,
             lat = 30.0,
             lon = 31.0,
             weatherResponse = fakeWeather)

        coEvery {
            fakeDataSource.insertFavoriteLocation(favoritePlace)
        }returns Unit

        //When
        repo.insertFavoritePlace(favoritePlace)

        //Then
        coVerify(exactly = 1) {
            fakeDataSource.insertFavoriteLocation(favoritePlace)
        }

    }

    @Test
    fun deleteFavoritePlace_callsDeleteFavoriteLocation_inDataSource() = runTest {

        //Given
        val fakeWeather = mockk<WeatherResponse>()

        val favPlace = FavoritePlace(
            cityName = "Cairo",
            id = 1,
            lat = 30.0,
            lon = 31.0,
            weatherResponse = fakeWeather)

        coEvery {
            fakeDataSource.deleteFavoriteLocation(favPlace)
        }returns Unit

        //When
        repo.deleteFavoritePlace(favPlace)

        //Then
        coVerify(exactly = 1) {
            fakeDataSource.deleteFavoriteLocation(favPlace)
        }
     }

    @Test
    fun getAllFavoritePlaces_callsGetAllFavorites_inDataSource() = runTest {

        //Given
        val fakeWeather = mockk<WeatherResponse>(relaxed = true)

        val favoriteList = listOf(
            FavoritePlace(1, "Cairo", 30.0, 31.0, fakeWeather),
            FavoritePlace(2, "Giza", 29.9, 31.2, fakeWeather)
        )

        every {
            fakeDataSource.getAllFavorites()
        } returns flowOf(favoriteList)

        //When
        val response = repo.getAllFavoritePlaces().first()

        //Then
        assertEquals(favoriteList, response)

    }


}