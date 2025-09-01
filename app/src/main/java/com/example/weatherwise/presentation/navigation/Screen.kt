package com.example.weatherwise.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Home : Screen("home_screen")
    object WeatherDetail : Screen("weather_detail_screen/{cityName}") {
        fun createRoute(cityName: String) = "weather_detail_screen/$cityName"
    }
}