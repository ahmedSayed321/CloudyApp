package com.example.cloudyapp.data.data_source.local_data_source

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.filters.MediumTest
import com.example.cloudyapp.data.db.AlertDao
import com.example.cloudyapp.data.db.AppDatabase
import com.example.cloudyapp.data.db.FavoriteDao
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.model.WeatherResponse
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@MediumTest
class LocalDataSourceTest {

    private lateinit var localDataSource : LocalDataSource
    private lateinit var favDao : FavoriteDao
    private lateinit var alertDao : AlertDao
    private lateinit var database: AppDatabase

    @Before
    fun setUp() {

        database = Room.inMemoryDatabaseBuilder(
            context = ApplicationProvider.getApplicationContext<Application>(),
            AppDatabase::class.java
        ).build()

        favDao = database.favoriteLocationDao()
        alertDao = database.alertDao()

        localDataSource = LocalDataSource(favDao,alertDao)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertFavouriteLocation_insertsDataIntoDatabase() = runTest {

        // Given
        val weatherResponse = mockk<WeatherResponse>()
        val favPlace = FavoritePlace(
            id = 1,
            cityName = "Cairo",
            lat = 30.0444,
            lon = 31.2357,
            weatherResponse = weatherResponse
        )
        // When
        localDataSource.insertFavoriteLocation(favPlace)

        // Then
        val result = localDataSource.getAllFavorites().first()

        assertEquals(1, result.size)
        assertEquals(favPlace.cityName, result[0].cityName)
    }

    @Test
    fun deleteFavouriteLocation_removesDataFromDatabase() = runTest{

        // Given
        val weatherResponse = mockk<WeatherResponse>()
        val favPlace = FavoritePlace(
            id = 1,
            cityName = "Cairo",
            lat = 30.0444,
            lon = 31.2357,
            weatherResponse = weatherResponse
        )
        localDataSource.insertFavoriteLocation(favPlace)

        // When
        localDataSource.deleteFavoriteLocation(favPlace)

        // Then
        val result = localDataSource.getAllFavorites().first()

        assertTrue(result.isEmpty())
    }

    @Test
    fun getAllFavorites_returnsAllFavoriteLocations() = runTest {

        // Given
        val weatherResponse1 = mockk<WeatherResponse>()
        val weatherResponse2 = mockk<WeatherResponse>()
        val favPlace1 = FavoritePlace(
            id = 1,
            cityName = "Cairo",
            lat = 30.0444,
            lon = 31.2357,
            weatherResponse = weatherResponse1
        )
        val favPlace2 = FavoritePlace(
            id = 2,
            cityName = "Alexandria",
            lat = 31.2001,
            lon = 29.9187,
            weatherResponse = weatherResponse2
        )
        localDataSource.insertFavoriteLocation(favPlace1)
        localDataSource.insertFavoriteLocation(favPlace2)

        // When
        val result = localDataSource.getAllFavorites().first()

        // Then
        assertEquals(2, result.size)
        assertEquals(favPlace1.cityName, result[0].cityName)
        assertEquals(favPlace2.cityName, result[1].cityName)
    }
}