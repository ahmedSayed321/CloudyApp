package com.example.cloudyapp.presentation.view.favourite

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.repo.LocalWeatherRepo
import com.example.cloudyapp.presentation.view_model.home.FavoriteViewModel
import com.example.cloudyapp.presentation.view_model.home.FavoriteViewModelFactory
import com.example.cloudyapp.utilites.AnimatedBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouriteScreen(
    localWeatherRepo: LocalWeatherRepo,
    modifier: Modifier,
    onAddClick: () -> Unit = {}
) {
    val factory = FavoriteViewModelFactory(localWeatherRepo)
    val viewModel: FavoriteViewModel = viewModel(factory = factory)

    val favorites by viewModel.favoritePlaces.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {

        AnimatedBackground(modifier = Modifier.fillMaxSize()) { // ✅ مش modifier
            if (favorites.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(), // ✅ مش modifier
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No favorite places yet!", color = Color.White)
                }
            } else {
                LazyColumn(
                    modifier = Modifier // ✅ مش modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(favorites) { place ->
                        FavoritePlaceItem(
                            place = place,
                            onDelete = { viewModel.removeFavorite(place) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            containerColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                tint = Color.Black,
                contentDescription = "Add to favorites"
            )
        }
    }
}

@Composable
fun FavoritePlaceItem(
    place: FavoritePlace,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = place.cityName,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Lat: ${place.lat}, Lon: ${place.lon}",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red
                )
            }
        }
    }
}