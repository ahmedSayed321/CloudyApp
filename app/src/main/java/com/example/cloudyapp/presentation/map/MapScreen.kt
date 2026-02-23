package com.example.cloudyapp.presentation.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import android.location.Address
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*
import com.google.android.gms.maps.CameraUpdateFactory


@Composable
fun MapScreen(
    onLocationSelected: (LatLng) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val lat = LocalPrefsData.getLat(context)
    val lon = LocalPrefsData.getLon(context)

    val currentLocation = LatLng(lat ?: 30.0444, lon ?: 31.2357)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(currentLocation, 10f)
    }

    var markerPosition by remember { mutableStateOf(currentLocation) }


    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Address>>(emptyList()) }
    var showResults by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            onMapClick = { latLng ->
                markerPosition = latLng
                onLocationSelected(latLng)
            }
        ) {
            Marker(state = MarkerState(position = markerPosition))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.Gray
                )

                Spacer(modifier = Modifier.width(8.dp))

                TextField(
                    value = searchQuery,
                    onValueChange = { query ->
                        searchQuery = query

                        if (query.length > 2) {
                            coroutineScope.launch(Dispatchers.IO) {
                                try {
                                    val geocoder = Geocoder(context, Locale.getDefault())
                                    val results =
                                        geocoder.getFromLocationName(query, 5)

                                    withContext(Dispatchers.Main) {
                                        searchResults = results ?: emptyList()
                                        showResults = true
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) {
                                        searchResults = emptyList()
                                    }
                                }
                            }
                        } else {
                            showResults = false
                        }
                    },
                    placeholder = { Text("Search for city...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        searchQuery = ""
                        showResults = false
                    }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                }
            }

            if (showResults && searchResults.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        searchResults.forEach { address ->

                            val displayName =
                                address.locality
                                    ?: address.adminArea
                                    ?: address.countryName
                                    ?: "Unknown"

                            Text(
                                text = displayName,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {

                                        val latLng = LatLng(
                                            address.latitude,
                                            address.longitude
                                        )

                                        markerPosition = latLng
                                        onLocationSelected(latLng)

                                        coroutineScope.launch {
                                            cameraPositionState.animate(
                                                CameraUpdateFactory.newLatLngZoom(
                                                    latLng,
                                                    10f
                                                )
                                            )
                                        }

                                        searchQuery = displayName
                                        showResults = false
                                    }
                                    .padding(12.dp)
                            )

                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
//
//@Composable
//fun MapScreen(
//    onLocationSelected: (LatLng) -> Unit
//) {
//    val context = LocalContext.current
//
//    val lat = LocalPrefsData.getLat(context)
//    val lon = LocalPrefsData.getLon(context)
//
//    val currentLocation = LatLng(lat!!, lon!!)
//
//    val cameraPositionState = rememberCameraPositionState {
//        position = CameraPosition.fromLatLngZoom(currentLocation, 10f)
//    }
//
//    var markerPosition by remember { mutableStateOf(currentLocation) }
//
//    GoogleMap(
//        modifier = Modifier.fillMaxSize(),
//        cameraPositionState = cameraPositionState,
//        onMapClick = { latLng ->
//            markerPosition = latLng
//            onLocationSelected(latLng)
//        }
//    ) {
//        Marker(state = MarkerState(position = markerPosition))
//    }
//}

