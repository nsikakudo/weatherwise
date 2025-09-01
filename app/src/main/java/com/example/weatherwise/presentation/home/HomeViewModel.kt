package com.example.weatherwise.presentation.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherwise.data.local.FavoriteCityEntity
import com.example.weatherwise.domain.usecase.DeleteFavoriteCityUseCase
import com.example.weatherwise.domain.usecase.GetFavoriteCitiesUseCase
import com.example.weatherwise.domain.usecase.SaveFavoriteCityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getFavoriteCitiesUseCase: GetFavoriteCitiesUseCase,
    private val saveFavoriteCityUseCase: SaveFavoriteCityUseCase,
    private val deleteFavoriteCityUseCase: DeleteFavoriteCityUseCase
) : ViewModel() {

    var cityInput by mutableStateOf("")
        private set

    var favoriteCities by mutableStateOf<List<FavoriteCityEntity>>(emptyList())
        private set

    var showFavoriteSnackbar by mutableStateOf(false)

    init {
        observeFavoriteCities()
    }

    fun onCityInputChange(newValue: String) {
        cityInput = newValue
    }

    fun saveFavoriteCity() {
        if (cityInput.isNotBlank() && !favoriteCities.any { it.cityName.equals(cityInput, ignoreCase = true) }) {
            viewModelScope.launch {
                saveFavoriteCityUseCase(cityInput)
                showFavoriteSnackbar = true
            }
        } else if (cityInput.isNotBlank()) {
            showFavoriteSnackbar = true
        }
    }

    fun dismissFavoriteSnackbar() {
        showFavoriteSnackbar = false
    }

    fun onFavoriteCitySelected(city: String) {
        cityInput = city
    }

    fun deleteFavoriteCity(cityName: String) {
        viewModelScope.launch {
            deleteFavoriteCityUseCase(cityName)
        }
    }

    private fun observeFavoriteCities() {
        viewModelScope.launch {
            getFavoriteCitiesUseCase().collectLatest { cities ->
                favoriteCities = cities
                if (cityInput.isBlank() && cities.isNotEmpty()) {
                    cityInput = cities.first().cityName
                }
            }
        }
    }
}
