package com.example.cloudyapp.data.data_source.pref

import android.content.Context

object LocalPrefsData {

    private const val PREF_NAME = "location_prefs"
    private const val KEY_LAT = "lat"
    private const val KEY_LON = "lon"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_TEMP = "temperature_unit"
    private const val KEY_WIND = "wind_unit"
    private const val KEY_LOCATION = "location_type"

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

    fun saveLanguage(context: Context, value: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, value)
            .apply()
    }

    fun getLanguage(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, "en") ?: "en"
    }

    fun saveTemperature(context: Context, value: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TEMP, value)
            .apply()
    }

    fun getTemperature(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TEMP, "metric") ?: "metric"
    }

    fun saveWindUnit(context: Context, value: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WIND, value)
            .apply()
    }

    fun getWindUnit(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WIND, "meter_sec") ?: "meter_sec"
    }

    fun saveLocationType(context: Context, value: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LOCATION, value)
            .apply()
    }

    fun getLocationType(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LOCATION, "gps") ?: "gps"
    }

    fun isGpsSelected(context: Context): Boolean {
        return getLocationType(context) == "gps"
    }

    fun isMapSelected(context: Context): Boolean {
        return getLocationType(context) == "map"
    }
}