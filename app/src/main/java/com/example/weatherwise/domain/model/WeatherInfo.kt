package com.example.weatherwise.domain.model

import com.example.weatherwise.data.remote.model.WeatherResponse
import java.util.Locale

data class WeatherInfo(
    val cityName: String,
    val description: String,
    val temperature: Double,
    val icon: String? = null,
    val feelsLike: Double? = null,
    val humidity: Int? = null
)

fun WeatherResponse.toWeatherInfo(): WeatherInfo {
    return WeatherInfo(
        cityName = this.name,
        description = this.weather.firstOrNull()?.description?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() } ?: "N/A",
        temperature = this.main.temp,
        icon = this.weather.firstOrNull()?.icon,
        feelsLike = this.main.feelsLike,
        humidity = this.main.humidity
    )
}
