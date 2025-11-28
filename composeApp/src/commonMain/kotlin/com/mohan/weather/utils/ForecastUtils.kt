package com.mohan.weather.utils

import com.mohan.weather.model.ForecastEntry
import com.mohan.weather.model.ForecastResponse
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.network.sockets.SocketTimeoutException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import okio.IOException
import kotlin.math.roundToInt
import kotlin.time.ExperimentalTime

data class DailyForecast(
    val date: String,
    val avgTemp: Double,
    val weatherMain: String
)

@OptIn(ExperimentalTime::class, ExperimentalTime::class)
fun aggregateDailyForecast(forecast: ForecastResponse): List<DailyForecast> {
    val map = mutableMapOf<String, MutableList<ForecastEntry>>()
    for (entry in forecast.list) {

        val instant = Instant.fromEpochSeconds(entry.dt)
        val date = instant.toLocalDateTime(TimeZone.UTC).date.toString()
        map.getOrPut(date) { mutableListOf() }.add(entry)
    }

    val result = map.entries.sortedBy { it.key }.map { (date, entries) ->
        val avg = entries.map { it.main.temp }.average()
        val most = entries.flatMap { it.weather }.groupingBy { it.main }.eachCount()
            .maxByOrNull { it.value }?.key ?: entries.first().weather.first().main
        DailyForecast(date = date, avgTemp = (avg * 10).roundToInt() / 10.0, weatherMain = most)
    }
    return result
}

fun Throwable.toReadableError(): String = when (this) {

    is UnresolvedAddressException ->
        "No Internet Connection"

    is IOException ->
        "No Internet Connection"

    is ConnectTimeoutException ->
        "Unable to connect to server"

    is SocketTimeoutException ->
        "Connection timed out"

    else -> this.message ?: "Something went wrong"
}
