package com.mohan.weather.navigation

sealed class AppScreen(val route: String) {
    object Onboarding : AppScreen("onboarding")
    object Weather : AppScreen("weather")
}