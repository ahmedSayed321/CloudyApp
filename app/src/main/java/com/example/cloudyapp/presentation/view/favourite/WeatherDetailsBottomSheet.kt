package com.example.cloudyapp.presentation.view.favourite

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cloudyapp.data.model.WeatherResponse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailBottomSheet(
    weather: WeatherResponse?,
    onAddToFavorites: () -> Unit,
    onDismiss: () -> Unit
) {
    if (weather != null) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(text = weather.name, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Temperature: ${weather.main.temp}°")
                Text(text = "Feels Like: ${weather.main.feelsLike}°")
                Text(text = "Humidity: ${weather.main.humidity}%")
                Text(text = "Wind: ${weather.wind.speed} m/s")
                Text(text = "Description: ${weather.weather.firstOrNull()?.description ?: ""}")

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAddToFavorites,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Add to Favorites")
                }
            }
        }
    }
}