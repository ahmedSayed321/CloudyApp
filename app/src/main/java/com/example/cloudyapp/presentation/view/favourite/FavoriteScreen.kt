//package com.example.cloudyapp.presentation.view.favourite
//
//import androidx.compose.animation.animateColorAsState
//import androidx.compose.animation.core.tween
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Add
//import androidx.compose.material.icons.filled.Delete
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalLayoutDirection
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextOverflow
//import androidx.compose.ui.unit.LayoutDirection
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
//import com.bumptech.glide.integration.compose.GlideImage
//import com.example.cloudyapp.data.model.FavoritePlace
//import com.example.cloudyapp.data.repo.LocalWeatherRepo
//import com.example.cloudyapp.data.repo.RemoteWeatherRepo
//import com.example.cloudyapp.presentation.view_model.home.FavoriteViewModel
//import com.example.cloudyapp.presentation.view_model.home.FavoriteViewModelFactory
//import com.example.cloudyapp.utilites.AnimatedBackground
//import com.example.cloudyapp.R
//import com.example.cloudyapp.presentation.view.favourite.WeatherDetailBottomSheet
//import com.example.cloudyapp.presentation.view.home.formatNumberToArabic
//import com.example.cloudyapp.presentation.view.home.formatTimeFromTimestamp
//import com.example.cloudyapp.presentation.view_model.home.FavoritesUiState
//import com.example.cloudyapp.presentation.view_model.home.WeatherDetailUiState

//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun FavouriteScreen(
//    localWeatherRepo: LocalWeatherRepo,
//    remoteWeatherRepo: RemoteWeatherRepo,
//    modifier: Modifier = Modifier,
//    onNavigateToMap: () -> Unit
//) {
//    val viewModel: FavoriteViewModel = viewModel(
//        factory = FavoriteViewModelFactory(localWeatherRepo, remoteWeatherRepo)
//    )
//
//    val favorites by viewModel.favoritePlaces.collectAsState()
//    val weatherDetail by viewModel.weatherDetail.collectAsState()
//    val showBottomSheet by viewModel.showBottomSheet.collectAsState()
//
//    Box(modifier = modifier.fillMaxSize()) {
//        AnimatedBackground(modifier = Modifier.fillMaxSize()) {
//            if (favorites.isEmpty()) {
//                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                        Text(
//                            text = "⭐",
//                            fontSize = 48.sp
//                        )
//                        Spacer(modifier = Modifier.height(16.dp))
//                        Text(
//                            text = stringResource(R.string.no_fav_place),
//                            color = Color.White,
//                            fontSize = 18.sp,
//                            fontWeight = FontWeight.Medium
//                        )
//                        Spacer(modifier = Modifier.height(8.dp))
//                        Text(
//                            text = "Tap + to add a favorite location",
//                            color = Color.White.copy(alpha = 0.6f),
//                            fontSize = 14.sp
//                        )
//                    }
//                }
//            } else {
//                LazyColumn(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .padding(horizontal = 16.dp, vertical = 24.dp),
//                    verticalArrangement = Arrangement.spacedBy(12.dp),
//                    contentPadding = PaddingValues(bottom = 80.dp)
//                ) {
//                    items(
//                        items = favorites,
//                        key = { it.id }
//                    ) { place ->
//                        SwipeToDeleteFavoriteItem(
//                            place = place,
//                            onDelete = { viewModel.removeFavorite(place) },
//                            viewModel = viewModel
//                        )
//                    }
//                }
//            }
//        }
//
//        FloatingActionButton(
//            onClick = { onNavigateToMap() },
//            containerColor = Color.White,
//            contentColor = Color(0xFF2E1371),
//            shape = CircleShape,
//            modifier = Modifier
//                .align(Alignment.BottomEnd)
//                .padding(20.dp)
//                .size(56.dp)
//        ) {
//            Icon(
//                imageVector = Icons.Default.Add,
//                contentDescription = "Add to favorites"
//            )
//        }
//
//        if (showBottomSheet && weatherDetail != null) {
//            WeatherDetailBottomSheet(
//                weather = weatherDetail,
//                onAddToFavorites = {
//                    val loc = viewModel.selectedLocation.value
//                    if (loc != null && weatherDetail != null) {
//                        viewModel.addWeatherToFavorites(weatherDetail!!, loc.first, loc.second)
//                    }
//                },
//                onDismiss = { viewModel.dismissBottomSheet() }
//            )
//        }
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun SwipeToDeleteFavoriteItem(
//    place: FavoritePlace,
//    onDelete: () -> Unit,
//    viewModel: FavoriteViewModel
//) {
//    var showDeleteDialog by remember { mutableStateOf(false) }
//
//    if (showDeleteDialog) {
//        AlertDialog(
//            onDismissRequest = { showDeleteDialog = false },
//            containerColor = Color(0xFF1E2A5E),
//            titleContentColor = Color.White,
//            textContentColor = Color.White.copy(alpha = 0.8f),
//            title = { Text(stringResource(R.string.delete_fav_title)) },
//            text = { Text("${stringResource(R.string.are_you_sure_you_want)} ${place.cityName} ${stringResource(R.string.from_fav)}") },
//            confirmButton = {
//                TextButton(
//                    onClick = {
//                        showDeleteDialog = false
//                        onDelete()
//                    },
//                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF5252))
//                ) {
//                    Text(stringResource(R.string.delete))
//                }
//            },
//            dismissButton = {
//                TextButton(
//                    onClick = { showDeleteDialog = false },
//                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
//                ) {
//                    Text(stringResource(R.string.cancel))
//                }
//            }
//        )
//    }
//
//    val layoutDirection = LocalLayoutDirection.current
//
//    // Determine swipe direction based on layout direction
//    val allowedDirection = if (layoutDirection == LayoutDirection.Rtl) {
//        SwipeToDismissBoxValue.EndToStart
//    } else {
//        SwipeToDismissBoxValue.StartToEnd
//    }
//
//    val dismissState = rememberSwipeToDismissBoxState(
//        confirmValueChange = { dismissValue ->
//            if (dismissValue == allowedDirection) {
//                showDeleteDialog = true
//                false // Don't actually dismiss, let the dialog handle it
//            } else {
//                false
//            }
//        }
//    )
//
//    SwipeToDismissBox(
//        state = dismissState,
//        backgroundContent = {
//            val isSettled = dismissState.targetValue == SwipeToDismissBoxValue.Settled
//                    && dismissState.currentValue == SwipeToDismissBoxValue.Settled
//
//            // Red delete background — fully hidden when not swiping
//            val color by animateColorAsState(
//                targetValue = if (isSettled) Color.Transparent else Color(0xFFFF5252),
//                animationSpec = tween(200),
//                label = "swipeColor"
//            )
//
//            val alignment = if (layoutDirection == LayoutDirection.Rtl) {
//                Alignment.CenterEnd
//            } else {
//                Alignment.CenterStart
//            }
//
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .clip(RoundedCornerShape(20.dp))
//                    .background(color)
//                    .padding(horizontal = 24.dp),
//                contentAlignment = alignment
//            ) {
//                // Only show the icon when actively swiping
//                if (!isSettled) {
//                    Icon(
//                        imageVector = Icons.Default.Delete,
//                        contentDescription = "Delete",
//                        tint = Color.White,
//                        modifier = Modifier.size(28.dp)
//                    )
//                }
//            }
//        },
//        content = {
//            FavoritePlaceItem(place = place, viewModel = viewModel)
//        },
//        enableDismissFromStartToEnd = layoutDirection != LayoutDirection.Rtl,
//        enableDismissFromEndToStart = layoutDirection == LayoutDirection.Rtl
//    )
//}
//
//@OptIn(ExperimentalGlideComposeApi::class)
//@Composable
//fun FavoritePlaceItem(
//    place: FavoritePlace,
//    viewModel: FavoriteViewModel
//) {
//    val weather = place.weatherResponse
//    val iconCode = weather.weather.firstOrNull()?.icon ?: ""
//    val imageUrl = "https://openweathermap.org/img/wn/$iconCode@2x.png"
//
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(20.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = Color.White.copy(alpha = 0.15f)
//        ),
//        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            // Left section: City name + weather details
//            Column(
//                modifier = Modifier.weight(1f),
//                verticalArrangement = Arrangement.spacedBy(6.dp)
//            ) {
//                // City name
//                Text(
//                    text = place.cityName,
//                    color = Color.White,
//                    fontSize = 20.sp,
//                    fontWeight = FontWeight.Bold,
//                    maxLines = 1,
//                    overflow = TextOverflow.Ellipsis
//                )
//
//                // Temperature
//                Text(
//                    text = "${
//                        if(viewModel.language == "ar") formatNumberToArabic(place.weatherResponse.main.temp)
//                        else
//                            place.weatherResponse.main.temp.toInt()
//                    }°",
//                    color = Color.White,
//                    fontSize = 36.sp,
//                    fontWeight = FontWeight.Light
//                )
//
//                // Min / Max temperature placeholder
//
//                    Text(
//                        text = stringResource(R.string.sunrise) +": ${formatTimeFromTimestamp(
//                            place.weatherResponse.sys.sunrise,
//                            place.weatherResponse.timezone,
//                            viewModel.language
//                        )}°",
//                        color = Color.White.copy(alpha = 0.7f),
//                        fontSize = 13.sp
//                    )
//                    Text(
//                        text = stringResource(R.string.sunset) +": ${formatTimeFromTimestamp(
//                            place.weatherResponse.sys.sunset,
//                            place.weatherResponse.timezone,
//                            viewModel.language
//                        )}°",
//                        color = Color.White.copy(alpha = 0.7f),
//                        fontSize = 13.sp
//                    )
//
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                // Wind speed & Humidity row
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(16.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    // Wind
//                    Row(
//                        horizontalArrangement = Arrangement.spacedBy(4.dp),
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = "💨",
//                            fontSize = 14.sp
//                        )
//                        Text(
//                            text = if (viewModel.language == "ar")
//                                formatNumberToArabic(place.weatherResponse.clouds.all.toDouble()) + "%"
//                            else place.weatherResponse.clouds.all.toString() + "%",
//                            color = Color.White.copy(alpha = 0.7f),
//                            fontSize = 12.sp
//                        )
//                    }
//
//                    // Humidity
//                    Row(
//                        horizontalArrangement = Arrangement.spacedBy(4.dp),
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//                        Text(
//                            text = "💧",
//                            fontSize = 14.sp
//                        )
//                        Text(
//                            text =  if (viewModel.language == "ar")
//                                formatNumberToArabic(place.weatherResponse.wind.speed) + " م/ث"
//                            else place.weatherResponse.wind.speed.toString() + " m/s",
//                            color = Color.White.copy(alpha = 0.7f),
//                            fontSize = 12.sp
//                        )
//                    }
//                }
//            }
//
//            // Right section: Weather icon
//            if (iconCode.isNotEmpty()) {
//                GlideImage(
//                    model = imageUrl,
//                    contentDescription = "Weather Icon",
//                    modifier = Modifier
//                        .size(80.dp)
//                        .padding(4.dp)
//                )
//            }
//        }
//    }
//}

package com.example.cloudyapp.presentation.view.favourite

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.cloudyapp.R
import com.example.cloudyapp.data.model.FavoritePlace
import com.example.cloudyapp.data.repo.LocalWeatherRepo
import com.example.cloudyapp.data.repo.RemoteWeatherRepo
import com.example.cloudyapp.presentation.view.home.formatNumberToArabic
import com.example.cloudyapp.presentation.view.home.formatTimeFromTimestamp
import com.example.cloudyapp.presentation.view_model.home.FavoriteViewModel
import com.example.cloudyapp.presentation.view_model.home.FavoriteViewModelFactory
import com.example.cloudyapp.presentation.view_model.home.FavoritesUiState
import com.example.cloudyapp.presentation.view_model.home.WeatherDetailUiState
import com.example.cloudyapp.utilites.AnimatedBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouriteScreen(
    localWeatherRepo: LocalWeatherRepo,
    remoteWeatherRepo: RemoteWeatherRepo,
    modifier: Modifier = Modifier,
    onNavigateToMap: () -> Unit
) {
    val viewModel: FavoriteViewModel = viewModel(
        factory = FavoriteViewModelFactory(localWeatherRepo, remoteWeatherRepo)
    )

    val favoritesState by viewModel.favoritesState.collectAsState()
    val weatherDetailState by viewModel.weatherDetailState.collectAsState()
    val showBottomSheet by viewModel.showBottomSheet.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedBackground(modifier = Modifier.fillMaxSize()) {

            when (val state = favoritesState) {

                is FavoritesUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                is FavoritesUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "❌", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = state.message,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                is FavoritesUiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "⭐", fontSize = 48.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = stringResource(R.string.no_fav_place),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tap + to add a favorite location",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(items = state.data, key = { it.id }) { place ->
                                SwipeToDeleteFavoriteItem(
                                    place = place,
                                    onDelete = { viewModel.removeFavorite(place) },
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }

        if (weatherDetailState is WeatherDetailUiState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }

        FloatingActionButton(
            onClick = { onNavigateToMap() },
            containerColor = Color.White,
            contentColor = Color(0xFF2E1371),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(56.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add to favorites")
        }

        if (showBottomSheet && weatherDetailState is WeatherDetailUiState.Success) {
            val weather = (weatherDetailState as WeatherDetailUiState.Success).data
            WeatherDetailBottomSheet(
                weather = weather,
                onAddToFavorites = {
                    val loc = viewModel.selectedLocation.value
                    if (loc != null) {
                        viewModel.addWeatherToFavorites(weather, loc.first, loc.second)
                    }
                },
                onDismiss = { viewModel.dismissBottomSheet() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteFavoriteItem(
    place: FavoritePlace,
    onDelete: () -> Unit,
    viewModel: FavoriteViewModel
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color(0xFF1E2A5E),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.8f),
            title = { Text(stringResource(R.string.delete_fav_title)) },
            text = {
                Text("${stringResource(R.string.are_you_sure_you_want)} ${place.cityName} ${stringResource(R.string.from_fav)}")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF5252))
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    val layoutDirection = LocalLayoutDirection.current

    val allowedDirection = if (layoutDirection == LayoutDirection.Rtl) {
        SwipeToDismissBoxValue.EndToStart
    } else {
        SwipeToDismissBoxValue.StartToEnd
    }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            if (dismissValue == allowedDirection) {
                showDeleteDialog = true
                false
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val isSettled = dismissState.targetValue == SwipeToDismissBoxValue.Settled
                    && dismissState.currentValue == SwipeToDismissBoxValue.Settled

            val color by animateColorAsState(
                targetValue = if (isSettled) Color.Transparent else Color(0xFFFF5252),
                animationSpec = tween(200),
                label = "swipeColor"
            )

            val alignment = if (layoutDirection == LayoutDirection.Rtl) {
                Alignment.CenterEnd
            } else {
                Alignment.CenterStart
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(color)
                    .padding(horizontal = 24.dp),
                contentAlignment = alignment
            ) {
                if (!isSettled) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        content = {
            FavoritePlaceItem(place = place, viewModel = viewModel)
        },
        enableDismissFromStartToEnd = layoutDirection != LayoutDirection.Rtl,
        enableDismissFromEndToStart = layoutDirection == LayoutDirection.Rtl
    )
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun FavoritePlaceItem(
    place: FavoritePlace,
    viewModel: FavoriteViewModel
) {
    val weather = place.weatherResponse
    val iconCode = weather.weather.firstOrNull()?.icon ?: ""
    val imageUrl = "https://openweathermap.org/img/wn/$iconCode@2x.png"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = place.cityName,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${
                        if (viewModel.language == "ar") formatNumberToArabic(place.weatherResponse.main.temp)
                        else place.weatherResponse.main.temp.toInt()
                    }°",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Light
                )

                Text(
                    text = stringResource(R.string.sunrise) + ": ${
                        formatTimeFromTimestamp(
                            place.weatherResponse.sys.sunrise,
                            place.weatherResponse.timezone,
                            viewModel.language
                        )
                    }",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
                Text(
                    text = stringResource(R.string.sunset) + ": ${
                        formatTimeFromTimestamp(
                            place.weatherResponse.sys.sunset,
                            place.weatherResponse.timezone,
                            viewModel.language
                        )
                    }",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "💨", fontSize = 14.sp)
                        Text(
                            text = if (viewModel.language == "ar")
                                formatNumberToArabic(place.weatherResponse.clouds.all.toDouble()) + "%"
                            else place.weatherResponse.clouds.all.toString() + "%",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "💧", fontSize = 14.sp)
                        Text(
                            text = if (viewModel.language == "ar")
                                formatNumberToArabic(place.weatherResponse.wind.speed) + " م/ث"
                            else place.weatherResponse.wind.speed.toString() + " m/s",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (iconCode.isNotEmpty()) {
                GlideImage(
                    model = imageUrl,
                    contentDescription = "Weather Icon",
                    modifier = Modifier
                        .size(80.dp)
                        .padding(4.dp)
                )
            }
        }
    }
}