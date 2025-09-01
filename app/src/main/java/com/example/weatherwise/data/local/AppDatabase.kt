package com.example.weatherwise.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FavoriteCityEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteCityDao(): FavoriteCityDao
}