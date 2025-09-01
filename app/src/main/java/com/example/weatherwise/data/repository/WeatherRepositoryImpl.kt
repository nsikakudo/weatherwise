package com.example.weatherwise.data.repository

import com.example.weatherwise.core.network.NetworkMonitor
import com.example.weatherwise.core.network.safeApiCall
import com.example.weatherwise.data.local.FavoriteCityDao
import com.example.weatherwise.data.local.FavoriteCityEntity
import com.example.weatherwise.core.services.WeatherApiService
import com.example.weatherwise.domain.model.WeatherInfo
import com.example.weatherwise.domain.model.toWeatherInfo
import com.example.weatherwise.domain.repository.WeatherRepository
import com.example.weatherwise.core.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val apiService: WeatherApiService,
    private val favoriteCityDao: FavoriteCityDao,
    private val networkMonitor: NetworkMonitor
) : WeatherRepository {

    override suspend fun getWeatherForCity(city: String): Resource<WeatherInfo> {
        return networkMonitor.isOnline.map { isOnline ->
            if (!isOnline) {
                return@map Resource.Error("No internet connection. Please check your network settings.")
            }
            safeApiCall {
                val response = apiService.getCurrentWeather(city)
                response.toWeatherInfo()
            }
        }.let { flow -> flow.first() }
    }

    override suspend fun saveFavoriteCity(city: String) {
        favoriteCityDao.insertFavoriteCity(FavoriteCityEntity(city))
    }

    override fun getFavoriteCities(): Flow<List<FavoriteCityEntity>> {
        return favoriteCityDao.getFavoriteCities()
    }

    override suspend fun deleteFavoriteCity(cityName: String) {
        favoriteCityDao.deleteFavoriteCity(cityName)
    }
}
