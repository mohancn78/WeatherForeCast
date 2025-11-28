package com.mohan.weather.repo

import com.mohan.weather.model.ForecastResponse
import com.mohan.weather.model.WeatherResponse
import com.mohan.weather.network.NetworkClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherRepository(private val apiKey: String) {
    private val client = NetworkClient.httpClient

    suspend fun getCurrentWeather(city: String): Result<WeatherResponse> = withContext(Dispatchers.Default) {
        try {
            val resp: WeatherResponse = client.get("https://api.openweathermap.org/data/2.5/weather") {
                parameter("q", city)
                parameter("appid", apiKey)
                parameter("units", "metric")
            }.body()
            Result.success(resp)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun getFiveDayForecast(city: String): Result<ForecastResponse> = withContext(Dispatchers.Default) {
        try {
            val resp: ForecastResponse = client.get("https://api.openweathermap.org/data/2.5/forecast") {
                parameter("q", city)
                parameter("appid", apiKey)
                parameter("units", "metric")
            }.body()
            Result.success(resp)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}