package com.example.cloudyapp.presentation.view.home
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.cloudyapp.R
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.data.data_source.remote_data_source.RemoteDataSource
import com.example.cloudyapp.data.repo.RemoteWeatherRepo
import com.example.cloudyapp.presentation.view_model.home.HomeViewModel
import com.example.cloudyapp.ui.theme.CloudyAppTheme
import com.example.cloudyapp.utilites.AnimatedBackground
import com.example.cloudyapp.utilites.WeatherState
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val localCont = LocalContext.current
    val repo = RemoteWeatherRepo(RemoteDataSource())
    val factory = HomeViewModel.HomeViewModelFactory(repo,localCont)
    val viewModel: HomeViewModel = viewModel(factory = factory)

    val weatherState by viewModel.weatherState.collectAsState()
    val hourlyState by viewModel.hourlyState.collectAsState()
    val dailyState by viewModel.dailyState.collectAsState()

     val lat = LocalPrefsData.getLat(localCont)
     val lon = LocalPrefsData.getLon(localCont)


    LaunchedEffect(Unit) {
        if (lat != null && lon != null) {
            viewModel.getCurrentWeather(lat, lon)
        }else{
         viewModel.getCurrentWeather(30.599405, 31.489460)
        }
    }

    when (weatherState) {
        WeatherState.Loading -> {
            AnimatedBackground{
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFFFFFFFF),
                        strokeWidth = 4.dp
                    )
                }
            }

        }
        is WeatherState.Error -> {
            Text(
                text = (weatherState as WeatherState.Error).message,
                color = Color.White
            )
        }
        is WeatherState.Success -> {
            val weatherData = (weatherState as WeatherState.Success).data
            val hourlyData = if (hourlyState is WeatherState.Success) (hourlyState as WeatherState.Success).data else null
            val dailyData = if (dailyState is WeatherState.Success) (dailyState as WeatherState.Success).data else null

            val formattedDate = formatDate(
                weatherData.dt,
                weatherData.timezone,
                viewModel.language
            )

            AnimatedBackground {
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
                                text = formattedDate ?: "",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Normal
                            )
                            Text(
                                text = "${stringResource(R.string.feels_like)} ${
                                    if( viewModel.language == "ar") formatNumberToArabic(weatherData.main.feelsLike)
                                    else weatherData.main.feelsLike.toInt()}°",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 14.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = stringResource(R.string.today),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatDateFromTimestamp(weatherData.dt, weatherData.timezone),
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
                                text = weatherData.name,
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(

                                text = "${
                                    if(viewModel.language == "ar") formatNumberToArabic(weatherData.main.temp)
                                    else
                                    weatherData.main.temp.toInt()
                                }°",
                                color = Color.White,
                                fontSize = 96.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.hour_forecast),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    hourlyData?.let { hd ->
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(hd.list.size) { item ->
                                ForecastCard(
                                    temperature = "${
                                        if( viewModel.language == "ar") formatNumberToArabic(hd.list[item].main.temp)
                                        else hd.list[item].main.temp.toInt()}°",
                                    iconCode = hd.list[item].weather.firstOrNull()?.icon ?: "",
                                    day = formatTimeFromTimestamp(hd.list[item].dt, hd.city.timezone, viewModel.language),
                                    wind = hourlyData.list[item].weather[0].description,
                                    isSelected = true
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = stringResource(R.string.week_forecast),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    dailyData?.let { daily ->
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(daily.list.size) { item ->
                                ForecastCard(
                                    temperature = " ${
                                        if( viewModel.language == "ar") formatNumberToArabic(daily.list[item].temp.day)
                                        else  daily.list[item].temp.day.toInt()}°",
                                    iconCode = daily.list[item].weather.firstOrNull()?.icon ?: "",
                                    day = getShortDayFromTimestamp(daily.list[item].dt, daily.city.timezone, viewModel.language),
                                    wind = daily.list[item].weather[0].description ,
                                    isSelected = true
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = stringResource(R.string.daily_details),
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
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(28.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {

                                DetailItem(
                                    label = stringResource(R.string.sunrise),
                                    value = formatTimeFromTimestamp(
                                        weatherData.sys.sunrise,
                                        weatherData.timezone,
                                        viewModel.language
                                    ),
                                    unit = "",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    alignment = Alignment.Start
                                )

                                DetailItem(
                                    label = stringResource(R.string.sunset),
                                    value = formatTimeFromTimestamp(
                                        weatherData.sys.sunset,
                                        weatherData.timezone,
                                        viewModel.language
                                    ),
                                    unit = "",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    alignment = Alignment.End
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {

                                DetailItem(
                                    label = stringResource(R.string.humidity),
                                    value = if (viewModel.language == "ar")
                                        formatNumberToArabic(weatherData.main.humidity.toDouble())
                                    else weatherData.main.humidity.toString(),
                                    unit = "%",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    alignment = Alignment.Start
                                )

                                DetailItem(
                                    label = stringResource(R.string.cloud),
                                    value = if (viewModel.language == "ar")
                                        formatNumberToArabic(weatherData.clouds.all.toDouble())
                                    else weatherData.clouds.all.toString(),
                                    unit = "%",
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    alignment = Alignment.End
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {

                                DetailItem(
                                    label = stringResource(R.string.speed),
                                    value = if (viewModel.language == "ar")
                                        formatNumberToArabic(weatherData.wind.speed)
                                    else weatherData.wind.speed.toString(),
                                    unit = stringResource(R.string.speed_unit_m_s),
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    alignment = Alignment.Start
                                )

                                DetailItem(
                                    label = stringResource(R.string.pressure),
                                    value = if (viewModel.language == "ar")
                                        formatNumberToArabic(weatherData.main.pressure.toDouble())
                                    else weatherData.main.pressure.toString(),
                                    unit = stringResource(R.string.pressure_unit_hpa),
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    alignment = Alignment.End
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(100.dp))

                }

                }
            }
        }
    }


@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ForecastCard(
    temperature: String,
    iconCode: String,
    wind:String,
    day: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val imageUrl = "https://openweathermap.org/img/wn/$iconCode@2x.png"

    Card(
        modifier = modifier
            .width(85.dp)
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
            GlideImage(
                model = imageUrl,
                contentDescription = "Weather Icon",
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = wind,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = day,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
fun DetailItem
(label: String,
 value: String,
 unit: String,
 modifier: Modifier = Modifier,
 fontSize: TextUnit,
 alignment: Alignment.Horizontal = Alignment.Start) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.Bottom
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
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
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

fun formatTimeFromTimestamp(timestamp: Long, timezone: Int, language: String): String {

    val instant = Instant.ofEpochSecond(timestamp)
    val zone = ZoneOffset.ofTotalSeconds(timezone)

    val locale = if (language == "ar") Locale("ar") else Locale.ENGLISH

    val formatter = DateTimeFormatter
        .ofPattern("h:mm a", locale)

    val formattedTime = formatter.format(instant.atZone(zone))

    return if (language == "ar") {
        val numberFormatter = NumberFormat.getInstance(Locale("ar"))
        formattedTime.map { char ->
            if (char.isDigit())
                numberFormatter.format(char.toString().toInt())[0]
            else char
        }.joinToString("")
    } else {
        formattedTime
    }
}

fun formatDateFromTimestamp(timestamp: Long, timezone: Int): String {
    val instant = Instant.ofEpochSecond(timestamp)
    val zone = ZoneOffset.ofTotalSeconds(timezone)
    val formatter = DateTimeFormatter.ofPattern("EEE, dd MMM")
    return formatter.format(instant.atZone(zone))
}

fun getShortDayFromTimestamp(timestamp: Long, timezone: Int, language: String): String {

    val instant = Instant.ofEpochSecond(timestamp)
    val zone = ZoneOffset.ofTotalSeconds(timezone)
    val dayOfWeek = instant.atZone(zone).dayOfWeek

    val locale = if (language == "ar") Locale("ar") else Locale.ENGLISH

    return dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
}

fun formatNumberToArabic(num: Double): String {
    val arabicNum = NumberFormat.getInstance(Locale("ar")).format(num.toInt())
    return arabicNum
}

fun formatDate(
    timestamp: Long,
    timezone: Int,
    language: String
): String {

    val locale = when (language) {
        "ar" -> Locale("ar")
        "en" -> Locale.ENGLISH
        else -> Locale.getDefault()
    }

    val zone = ZoneOffset.ofTotalSeconds(timezone)
    val instant = Instant.ofEpochSecond(timestamp)

    val formatter = DateTimeFormatter
        .ofPattern("EEE, dd MMM")
        .withLocale(locale)
        .withDecimalStyle(DecimalStyle.of(locale))

    return formatter.format(instant.atZone(zone))
}



