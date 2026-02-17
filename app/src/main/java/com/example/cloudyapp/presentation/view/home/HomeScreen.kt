package com.example.cloudyapp.presentation.view.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cloudyapp.WeatherState
import com.example.cloudyapp.data.data_source.remote_data_source.RemoteDataSource
import com.example.cloudyapp.data.repo.WeatherRepo
import com.example.cloudyapp.presentation.view_model.home.HomeViewModel
import com.example.cloudyapp.presentation.view_model.home.HomeViewModelFactory
import com.example.cloudyapp.ui.theme.CloudyAppTheme
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val repo = WeatherRepo(
        RemoteDataSource()
    )

    val factory = HomeViewModelFactory(repo)

    val viewModel: HomeViewModel = viewModel(factory = factory)

    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getCurrentWeather(30.599405, 31.489460)
    }

    when(state){
        WeatherState.Loading -> {
            CircularProgressIndicator(color = Color.White)
        }
        is WeatherState.Error -> {
            Text("Error Went")
        }
        is WeatherState.Success<*> -> {

            val data = (state as WeatherState.Success).data

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF2E1371),
                                Color(0xFF1F0A4E),
                                Color(0xFF2A5470),
                                Color(0xFF3D7B8C)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    Spacer(modifier = Modifier.height(40.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = data.weather.firstOrNull()?.description ?: "",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Normal
                            )
                            Text(
                                text = "Feels like ${data.main.feelsLike.toInt()}°",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 14.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "Today",
                                color = Color.White,
                                fontSize = 18.sp,

                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatDateFromTimestamp(data.dt, data.timezone),
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = data.sys.country,
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${data.main.temp.toInt()}°",
                                color = Color.White,
                                fontSize = 96.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "7-Days Forecasts",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(10){item ->
                            ForecastCard("19°C", " ☁️ ❄️", "Mon", isSelected = true)

                        }

                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Daily Details",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                DetailItem(
                                    label = "Sunset",
                                    value =  formatTimeFromTimestamp(data.sys.sunset, data.timezone),
                                    unit = "",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp
                                )
                                DetailItem(
                                    label = "Sunrise",
                                    value = formatTimeFromTimestamp(data.sys.sunrise, data.timezone),
                                    unit = "",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp

                                )
                                DetailItem(
                                    label = "Speed",
                                    value = data.wind.speed.toString(),
                                    unit = "m/s",
                                    modifier = Modifier.weight(0.7f),
                                    fontSize = 16.sp

                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                DetailItem(
                                    label = "Humidity",
                                    value = data.main.humidity.toString(),
                                    unit = "%",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp
                                )

                                DetailItem(
                                    label = "Cloud",
                                    value = data.clouds.all.toString(),
                                    unit = "%",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp
                                )
                                DetailItem(
                                    label = "Pressure",
                                    value = data.main.pressure.toString(),
                                    unit = "hpa",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
fun ForecastCard(
    temperature: String,
    emoji: String,
    day: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(72.dp)
            .height(140.dp),
        shape = RoundedCornerShape(40.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                Color.White.copy(alpha = 0.2f)
            else
                Color.White.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = temperature,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = emoji,
                fontSize = 32.sp
            )
            Text(
                text = day,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
fun DetailItem(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
    fontSize : TextUnit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = value,
                color = Color.White,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold
            )
            if (unit.isNotEmpty()) {
                Text(
                    text = unit,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    CloudyAppTheme {
        HomeScreen()
    }
}



fun formatTimeFromTimestamp(timestamp: Long, timezone: Int): String {
    val instant = Instant.ofEpochSecond(timestamp)
    val zone = ZoneOffset.ofTotalSeconds(timezone)
    val formatter = DateTimeFormatter.ofPattern("hh:mm a")
    return formatter.format(instant.atZone(zone))
}

fun formatDateFromTimestamp(timestamp: Long, timezone: Int): String {
    val instant = Instant.ofEpochSecond(timestamp)
    val zone = ZoneOffset.ofTotalSeconds(timezone)
    val formatter = DateTimeFormatter.ofPattern("EEE, dd MMM")
    return formatter.format(instant.atZone(zone))
}
