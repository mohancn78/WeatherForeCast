package com.mohan.weather.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohan.weather.AnimatedComponent
import com.mohan.weather.Direction
import com.mohan.weather.color.AppColors
import com.mohan.weather.defaults.AppDefaults
import com.mohan.weather.model.WeatherResponse
import com.mohan.weather.shape.AppShapes
import com.mohan.weather.toolbar.AppToolbar
import com.mohan.weather.utils.DailyForecast
import com.mohan.weather.viewmodel.WeatherViewModel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import weathermap.composeapp.generated.resources.Res
import weathermap.composeapp.generated.resources.back_icon
import weathermap.composeapp.generated.resources.overcast
import weathermap.composeapp.generated.resources.real_cloud_png
import weathermap.composeapp.generated.resources.snow
import weathermap.composeapp.generated.resources.sunny_image
import weathermap.composeapp.generated.resources.thunder

@Composable
fun WeatherScreen(
    vmWeather: WeatherViewModel,
    onBack: () -> Unit = {}
) {

    val error by vmWeather.error.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    val focusManager = LocalFocusManager.current
    val clearFocusModifier = Modifier.pointerInput(Unit) {
        detectTapGestures { focusManager.clearFocus() }
    }

    LaunchedEffect(error) {
        error?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                withDismissAction = true
            )
        }
    }

    Scaffold(
        topBar = {
            AppToolbar(
                title = "Weather Forecast",
                onBack = onBack
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                snackbar = { data ->
                    Snackbar(
                        modifier = Modifier.padding(16.dp),
                        containerColor = Color(0xFF222222),
                        contentColor = Color.White,
                        actionContentColor = AppColors.primaryBlueTop,
                        dismissActionContentColor = Color.White
                    ) {
                        Text(data.visuals.message)
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .then(clearFocusModifier)
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp)
        ) {
            WeatherForeCast(vmWeather, focusManager)
        }
    }
}

@Composable
fun WeatherForeCast(vmWeather: WeatherViewModel, focusManager: FocusManager) {
    SearchTextField(vmWeather, focusManager)

    Spacer(Modifier.height(20.dp))

    ButtonView(vmWeather, focusManager)
    RecentSearch(vmWeather)
    Spacer(Modifier.height(20.dp))

    CurrentForeCast(vmWeather)

    Spacer(Modifier.height(16.dp))

    WeekForeCast(vmWeather)
}

@Composable
fun RecentSearch(vmWeather: WeatherViewModel) {
    val recent by vmWeather.recentSearches.collectAsState()
    val isLoading by vmWeather.isLoading.collectAsState()
    AnimatedComponent(Direction.LEFT_TO_RIGHT) { offset ->
        if (recent.isNotEmpty() && !isLoading) {
            Spacer(Modifier.height(20.dp))
            Text(
                "Recent Searches",
                color = AppColors.primaryBlueTop,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .then(Direction.LEFT_TO_RIGHT.modifier(offset))
            )
            recent.forEachIndexed { index,item ->
                Row (
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 20.dp, top = 10.dp, bottom = 10.dp)
                        .then(Direction.LEFT_TO_RIGHT.modifier(offset))
                        .clickable{
                        vmWeather.onSearchTextChange(item)
                        vmWeather.search(item)
                    },
                ){
                    Text(
                        text = item.capitalize(),
                        color = Color.Gray,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                            .clickable {
                                vmWeather.onSearchTextChange(item)
                                vmWeather.search(item)
                            },
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                    Image(
                        painter = painterResource(Res.drawable.back_icon),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Color.LightGray),
                        modifier = Modifier
                            .size(30.dp)
                            .graphicsLayer() {
                                scaleX = -1f
                            }
                    )

                }
                if (index != recent.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        thickness = 1.dp,
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@Composable
fun CurrentForeCast(vmWeather: WeatherViewModel) {
    val current by vmWeather.current.collectAsState()
    val isLoading by vmWeather.isLoading.collectAsState()
    AnimatedComponent(Direction.LEFT_TO_RIGHT) { offset ->
        if (!isLoading && current != null) {
            current?.let { cur ->
                HeadingText(
                    "Today Forecast",
                    cityName = cur.name,
                    Modifier.then(Direction.LEFT_TO_RIGHT.modifier(offset))
                )
                CurrentWeatherCard(
                    cur,
                    modifier = Modifier.then(Direction.LEFT_TO_RIGHT.modifier(offset))
                )
            }
        }
    }
}

@Composable
fun WeekForeCast(vmWeather: WeatherViewModel) {
    val daily by vmWeather.daily.collectAsState()
    val isLoading by vmWeather.isLoading.collectAsState()
    val current by vmWeather.current.collectAsState()
    AnimatedComponent(Direction.RIGHT_TO_LEFT) { offset ->
        if (!isLoading && daily.isNotEmpty()) {
            HeadingText(
                cityName = current?.name ?: vmWeather.searchText.value,
                modifier = Modifier.then(Direction.RIGHT_TO_LEFT.modifier(offset))
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .then(Direction.RIGHT_TO_LEFT.modifier(offset))
                    .fillMaxWidth()
            ) {
                items(daily) { day ->
                    ForecastCard(day)
                }
            }
        }
    }
}

@Composable
fun HeadingText(
    text: String = "Week Forecast",
    cityName: String,
    modifier: Modifier
) {
    Text(
        "$text ${(cityName)}",
        fontSize = 20.sp,
        color = AppColors.primaryBlueTop,
        modifier = modifier
            .padding(start = 20.dp, bottom = 20.dp)
    )
}

@Composable
fun ButtonView(vmWeather: WeatherViewModel, focusManager: FocusManager) {
    val isLoading by vmWeather.isLoading.collectAsState()
    val searchText by vmWeather.searchText.collectAsState()
    AnimatedComponent(Direction.RIGHT_TO_LEFT) { offset ->
        Box(
            modifier = Modifier
                .then(Direction.RIGHT_TO_LEFT.modifier(offset))
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isLoading) {
                Button(
                    onClick = {
                        if (searchText.isNotBlank()) {
                            vmWeather.search(searchText.trim())
                            focusManager.clearFocus()
                        }
                    },
                    shape = AppShapes.button,
                    colors = AppDefaults.buttonColors,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Search")
                }
            } else {
                CircularProgressIndicator(
                    color = AppColors.primaryBlueTop,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchTextField(vmWeather: WeatherViewModel, focusManager: FocusManager) {
    val searchText by vmWeather.searchText.collectAsState()
    AnimatedComponent(Direction.LEFT_TO_RIGHT) { offset ->
        OutlinedTextField(
            value = searchText,
            onValueChange = { vmWeather.onSearchTextChange(it) },
            modifier = Modifier
                .then(Direction.LEFT_TO_RIGHT.modifier(offset))
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            label = { Text("Enter city") },
            shape = AppShapes.textField,
            colors = AppDefaults.textFieldColors,
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    if (searchText.isNotBlank()) {
                        vmWeather.search(searchText.trim())
                    }
                }
            )
        )
    }
}

@Composable
fun CurrentWeatherCard(cur: WeatherResponse, modifier: Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = AppShapes.card,
        colors = AppDefaults.cardColors
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.primaryBlueTop, AppColors.primaryBlueBottom)
                    )
                )
                .padding(16.dp)
                .fillMaxWidth()
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                WeatherIcon(cur.weather.first().main, size = 55)

                Spacer(Modifier.height(10.dp))

                Text(
                    cur.name,
                    color = AppColors.cardText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${cur.main.temp.toInt()}°",
                    color = AppColors.cardText,
                    fontSize = 50.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    cur.weather.first().description,
                    color = AppColors.cardText.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun ForecastCard(day: DailyForecast) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .height(150.dp),
        shape = AppShapes.card,
        colors = AppDefaults.cardColors
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.primaryBlueTop, AppColors.primaryBlueBottom)
                    )
                )
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {

                WeatherIcon(day.weatherMain)

                Text(
                    text = "${day.avgTemp.toInt()}°",
                    fontSize = 26.sp,
                    color = AppColors.cardText,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = day.weatherMain,
                    fontSize = 14.sp,
                    color = AppColors.cardText
                )
            }
        }
    }
}

@Composable
fun WeatherIcon(condition: String, size: Int = 42) {
    Image(
        painter = painterResource(getWeatherIcon(condition)),
        contentDescription = condition,
        modifier = Modifier.size(size.dp),
        contentScale = ContentScale.Crop
    )
}

fun getWeatherIcon(condition: String): DrawableResource {
    return when (condition.lowercase()) {
        "sunny", "clear" -> Res.drawable.sunny_image
        "partly cloudy" -> Res.drawable.real_cloud_png
        "cloudy" -> Res.drawable.real_cloud_png
        "rain", "rainy" -> Res.drawable.overcast
        "partly rainy" -> Res.drawable.overcast
        "wind", "windy" -> Res.drawable.thunder
        "overcast" -> Res.drawable.overcast
        "thunderstorm" -> Res.drawable.thunder
        "snow", "snowy" -> Res.drawable.snow
        else -> Res.drawable.real_cloud_png
    }
}
