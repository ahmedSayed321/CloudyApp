package com.example.cloudyapp.presentation.map

import android.annotation.SuppressLint
import android.content.Context
import android.widget.Toast
import com.google.android.gms.maps.model.LatLng

@SuppressLint("MissingPermission")
fun fetchCurrentLocation(
    context: Context,
    onLocationFetched: (LatLng) -> Unit
) {
    val fusedLocationClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)

    fusedLocationClient.getCurrentLocation(
        com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
        null
    ).addOnSuccessListener { location ->
        if (location != null) {
            onLocationFetched(LatLng(location.latitude, location.longitude))
        } else {
            Toast.makeText(context, "Waiting for GPS...", Toast.LENGTH_SHORT).show()
        }
    }
}