package com.example.cloudyapp.data.data_source.pref

import android.content.Context

object LocationPrefs {

    private const val PREF_NAME = "location_prefs"
    private const val KEY_LAT = "lat"
    private const val KEY_LON = "lon"

    fun saveLocation(context: Context, lat: Double, lon: Double) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_LAT, lat.toString())
            .putString(KEY_LON, lon.toString())
            .apply()
    }

    fun getLat(context: Context): Double? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAT, null)?.toDouble()
    }

    fun getLon(context: Context): Double? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LON, null)?.toDouble()
    }

    fun clear(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}