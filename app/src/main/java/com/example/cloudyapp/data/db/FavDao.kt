package com.example.cloudyapp.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cloudyapp.data.model.FavoritePlace
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(place: FavoritePlace)

    @Query("SELECT * FROM favorite_places")
    fun getAllFavorites(): Flow<List<FavoritePlace>>

    @Delete
    suspend fun delete(place: FavoritePlace)
}
