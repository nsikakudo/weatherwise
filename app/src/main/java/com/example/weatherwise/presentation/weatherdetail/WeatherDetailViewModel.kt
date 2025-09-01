package com.example.weatherwise.presentation.weatherdetail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherwise.domain.usecase.GetWeatherUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherDetailViewModel @Inject constructor(
    private val getWeatherUseCase: GetWeatherUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var uiState by mutableStateOf<WeatherUiState>(WeatherUiState.Loading)
        private set

    val cityName: String = savedStateHandle["cityName"] ?: ""

    init {
        if (cityName.isNotBlank()) {
            fetchWeather(cityName)
        } else {
            uiState = WeatherUiState.Error("Invalid or missing city name.")
        }
    }

    fun fetchWeather(city: String) {
        viewModelScope.launch {
            uiState = WeatherUiState.Loading
            uiState = getWeatherUseCase(city)
        }
    }
}