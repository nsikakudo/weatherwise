package com.example.weatherwise.domain.usecase

import com.example.weatherwise.data.local.FavoriteCityEntity
import com.example.weatherwise.domain.repository.WeatherRepository
import com.example.weatherwise.presentation.weatherdetail.WeatherUiState
import com.example.weatherwise.core.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class GetWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(city: String): WeatherUiState {
        return when (val result = repository.getWeatherForCity(city)) {
            is Resource.Success -> {
                result.data?.let { WeatherUiState.Success(it) }
                    ?: WeatherUiState.Error("No weather data for $city")
            }
            is Resource.Error -> WeatherUiState.Error(result.message ?: "Unknown error")
            is Resource.Loading -> WeatherUiState.Loading
        }
    }
}


class SaveFavoriteCityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(city: String) {
        repository.saveFavoriteCity(city)
    }
}


class GetFavoriteCitiesUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    operator fun invoke(): Flow<List<FavoriteCityEntity>> {
        return repository.getFavoriteCities()
    }
}


class DeleteFavoriteCityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(cityName: String) {
        repository.deleteFavoriteCity(cityName)
    }
}