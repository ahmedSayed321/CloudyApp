package com.example.cloudyapp.data

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.cloudyapp.data.db.AppDatabase
import com.example.cloudyapp.data.db.DatabaseProvider
import com.example.cloudyapp.data.db.FavoriteDao
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.model.WeatherResponse
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.hamcrest.Matchers.`is`
import org.junit.After
import org.junit.Before
import org.junit.Test


class FavDaoTest {

    private lateinit var favDao : FavoriteDao
    private lateinit var dataBase: AppDatabase

    @Before
    fun setUp() {

        val db = Room.inMemoryDatabaseBuilder(
            context = ApplicationProvider.getApplicationContext<Application>(),
            AppDatabase::class.java
        ).build()

        favDao = db.favoriteLocationDao()
    }

    @After
    fun tearDown() {
       dataBase.close()
           }

    @Test
    fun insertFavPlace() = runTest {

        val weatherResponse = mockk<WeatherResponse>()
        // Given
        val favPlace = FavoritePlace(
            id = 1,
            cityName = "Cairo",
            lat = 30.0444,
             lon = 31.2357,
             weatherResponse = weatherResponse
            )

        // When
        favDao.insert(favPlace)

        val result = favDao.getAllFavorites().first()

        // Then
        assertNotNull(result)
        assertEquals(favPlace.id , result[0].id)
        assertEquals(favPlace.cityName , result[0].cityName)





    }

    @Test
    fun deleteFavPlace() = runTest {

        val weatherResponse = mockk<WeatherResponse>()
        // Given
        val favPlace = FavoritePlace(
            id = 1,
            cityName = "Cairo",
            lat = 30.0444,
             lon = 31.2357,
             weatherResponse = weatherResponse
            )

        favDao.insert(favPlace)

        // When
        favDao.delete(favPlace)

        val result = favDao.getAllFavorites().first()

        // Then
        assertNotNull(result)
        assertEquals(0 , result.size)

    }

    @Test
    fun getAllFavPlaces() = runTest{
        // Given
        val weatherResponse = mockk<WeatherResponse>()

        val favPlaces = listOf<FavoritePlace>(
            FavoritePlace(
                id = 1,
                cityName = "Cairo",
                lat = 30.0444,
                lon = 31.2357,
                weatherResponse = weatherResponse
                ),
            FavoritePlace(
                id = 2,
                cityName = "Giza",
                lat = 29.9773,
                lon = 31.1325,
                weatherResponse = weatherResponse
                )
        )

        favPlaces.forEach {
            favDao.insert(it)
        }

        // When
        val result = favDao.getAllFavorites().first()

        // Then
        assertNotNull(result)
        assertEquals(2 , result.size)
        assertEquals(favPlaces[0].id , result[0].id)
        assertEquals(favPlaces[0].cityName , result[0].cityName)
    }





}