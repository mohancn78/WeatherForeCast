package com.mohan.weather.viewmodel

import com.mohan.weather.model.WeatherResponse
import com.mohan.weather.repo.WeatherRepository
import com.mohan.weather.utils.DailyForecast
import com.mohan.weather.utils.aggregateDailyForecast
import com.mohan.weather.utils.toReadableError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeatherViewModel(private val repo: WeatherRepository) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText

    fun onSearchTextChange(searchText: String){
        _searchText.value = searchText
    }
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _current = MutableStateFlow<WeatherResponse?>(null)
    val current: StateFlow<WeatherResponse?> = _current

    private val _daily = MutableStateFlow<List<DailyForecast>>(emptyList())
    val daily: StateFlow<List<DailyForecast>> = _daily

    private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
    val recentSearches = _recentSearches

    fun addRecentSearch(city: String) {
        val updated = listOf(city) + _recentSearches.value
            .filterNot { it.equals(city, ignoreCase = true) }

        _recentSearches.value = updated.take(3)
    }

    fun search(city: String) {
        addRecentSearch(city)
        scope.launch {
            _isLoading.value = true
            _error.value = null

            val cur = repo.getCurrentWeather(city)
            cur.exceptionOrNull()?.let { e ->
                _error.value = e.toReadableError()
                _isLoading.value = false
                return@launch
            }

            val fore = repo.getFiveDayForecast(city)

            if (cur.isSuccess && fore.isSuccess) {
                _current.value = cur.getOrNull()
                _daily.value = aggregateDailyForecast(fore.getOrNull()!!)
            } else {
                val msg = cur.exceptionOrNull()?.toReadableError()
                    ?: fore.exceptionOrNull()?.toReadableError()
                    ?: "Unknown error"
                _error.value = msg
            }

            _isLoading.value = false
        }
    }


}