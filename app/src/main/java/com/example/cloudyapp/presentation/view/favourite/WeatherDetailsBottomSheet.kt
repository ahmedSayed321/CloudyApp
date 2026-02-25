package com.example.cloudyapp.presentation.view.favourite

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.cloudyapp.data.model.WeatherResponse

@OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
@Composable
fun WeatherDetailBottomSheet(
    weather: WeatherResponse?,
    onAddToFavorites: () -> Unit,
    onDismiss: () -> Unit
) {
    if (weather != null) {
        val iconCode = weather.weather.firstOrNull()?.icon ?: ""
        val imageUrl = "https://openweathermap.org/img/wn/$iconCode@4x.png"

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF1A1B3A),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 4.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.3f))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Weather Icon
                if (iconCode.isNotEmpty()) {
                    GlideImage(
                        model = imageUrl,
                        contentDescription = "Weather Icon",
                        modifier = Modifier.size(100.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // City Name
                Text(
                    text = weather.name,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Description
                Text(
                    text = weather.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() }
                        ?: "",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Temperature
                Text(
                    text = "${weather.main.temp.toInt()}°",
                    color = Color.White,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.08f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Feels Like
                        WeatherDetailColumn(
                            label = "Feels Like",
                            value = "${weather.main.feelsLike.toInt()}°"
                        )
                        // Humidity
                        WeatherDetailColumn(
                            label = "Humidity",
                            value = "${weather.main.humidity}%"
                        )
                        // Wind
                        WeatherDetailColumn(
                            label = "Wind",
                            value = "${weather.wind.speed} m/s"
                        )
                        // Pressure
                        WeatherDetailColumn(
                            label = "Pressure",
                            value = "${weather.main.pressure} hPa"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Add to Favorites Button
                Button(
                    onClick = onAddToFavorites,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E1371)
                    )
                ) {
                    Text(
                        text = "⭐  Add to Favorites",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun WeatherDetailColumn(
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 12.sp
        )
    }
}