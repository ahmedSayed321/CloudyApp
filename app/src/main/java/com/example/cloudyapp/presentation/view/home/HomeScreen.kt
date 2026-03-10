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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cloudyapp.R
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.data.data_source.remote_data_source.RemoteDataSource
import com.example.cloudyapp.data.repo.remote.RemoteWeatherRepo
import com.example.cloudyapp.presentation.view.offline.OfflineScreen
import com.example.cloudyapp.presentation.view_model.home.HomeViewModel
import com.example.cloudyapp.utilites.AnimatedBackground
import com.example.cloudyapp.utilites.NetworkMonitor
import com.example.cloudyapp.utilites.WeatherState

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val localCont = LocalContext.current
    val repo = RemoteWeatherRepo(RemoteDataSource())
    val factory = HomeViewModel.HomeViewModelFactory(repo,localCont)
    val viewModel: HomeViewModel = viewModel(factory = factory)

    val networkMonitor = remember { NetworkMonitor(localCont) }
    val isConnected by networkMonitor.observeAsState(initial = true)

    if (!isConnected) {
        OfflineScreen()
        return
    }

    val getUnit = LocalPrefsData.getTemperature(localCont)

    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val hourlyState by viewModel.hourlyState.collectAsStateWithLifecycle()
    val dailyState by viewModel.dailyState.collectAsStateWithLifecycle()

     val lat = LocalPrefsData.getLat(localCont)
     val lon = LocalPrefsData.getLon(localCont)


    LaunchedEffect(Unit) {
        if (lat != null && lon != null) {
            viewModel.getCurrentWeather(lat, lon)
            viewModel.getHourlyWeather(lat, lon)
            viewModel.getDailyWeather(lat, lon)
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
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (weatherState as WeatherState.Error).message,
                    color = Color.Black
                )
            }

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
                        text = formatDate(weatherData.dt, weatherData.timezone, viewModel.language),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
            }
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
                                text = formatDate(weatherData.dt, weatherData.timezone, viewModel.language),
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
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = getTemperatureSymbol(getUnit, viewModel.language),
                                color = Color.White,
                                fontSize = 22.sp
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

                    DetailsCard(weatherData, viewModel)

                    Spacer(modifier = Modifier.height(100.dp))

                }

                }
            }
        }
    }