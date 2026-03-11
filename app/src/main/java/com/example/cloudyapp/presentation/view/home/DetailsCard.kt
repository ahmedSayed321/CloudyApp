package com.example.cloudyapp.presentation.view.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cloudyapp.R
import com.example.cloudyapp.data.model.WeatherResponse
import com.example.cloudyapp.presentation.view_model.home.HomeViewModel

@Composable
fun DetailsCard (weatherData: WeatherResponse, viewModel: HomeViewModel) {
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

}