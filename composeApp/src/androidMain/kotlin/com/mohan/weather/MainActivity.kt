package com.mohan.weather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mohan.weather.navigation.AppNavHost
import com.mohan.weather.repo.WeatherRepository
import com.mohan.weather.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
    private val apiKey = "c49e69880469cdeb1302bffef801db49"
    private val repo = WeatherRepository(apiKey)
    private val vmWeather = WeatherViewModel(repo)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppNavHost(vmWeather)
        }
    }
}
