package com.mohan.weather.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mohan.weather.view.OnboardingScreen
import com.mohan.weather.view.WeatherScreen
import com.mohan.weather.viewmodel.WeatherViewModel

@Composable
fun AppNavHost(vmWeather: WeatherViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppScreen.Onboarding.route
    ) {
        composable(AppScreen.Onboarding.route) {
            OnboardingScreen(
                onStartClick = {
                    navController.navigate(AppScreen.Weather.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppScreen.Weather.route) {
            WeatherScreen(vmWeather){
                navController.popBackStack()
            }
        }
    }
}
