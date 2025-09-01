package com.example.weatherwise.domain.repository

import com.example.weatherwise.data.local.FavoriteCityEntity
import com.example.weatherwise.domain.model.WeatherInfo
import com.example.weatherwise.core.util.Resource
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    suspend fun getWeatherForCity(city: String): Resource<WeatherInfo>
    suspend fun saveFavoriteCity(city: String)
    fun getFavoriteCities(): Flow<List<FavoriteCityEntity>>
    suspend fun deleteFavoriteCity(cityName: String)
}
