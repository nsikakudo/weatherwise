package com.example.weatherwise.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteCityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteCity(city: FavoriteCityEntity)

    @Query("SELECT * FROM favorite_cities ORDER BY cityName ASC")
    fun getFavoriteCities(): Flow<List<FavoriteCityEntity>>

    @Query("DELETE FROM favorite_cities WHERE cityName = :cityName")
    suspend fun deleteFavoriteCity(cityName: String)
}
