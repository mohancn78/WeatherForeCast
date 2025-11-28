package com.mohan.weather.model

import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val name: String,
    val weather: List<WeatherDesc>,
    val main: MainInfo
)

@Serializable
data class WeatherDesc(
    val main: String,
    val description: String,
    val icon: String? = null
)

@Serializable
data class MainInfo(
    val temp: Double
)

@Serializable
data class ForecastResponse(
    val list: List<ForecastEntry>,
    val city: CityInfo
)

@Serializable
data class ForecastEntry(
    val dt: Long,
    val main: MainInfo,
    val weather: List<WeatherDesc>,
    val dt_txt: String? = null
)

@Serializable
data class CityInfo(val name: String)
