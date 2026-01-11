package com.example.weatherapp.data

import com.example.weatherapp.data.local.WeatherEntity

sealed class WeatherResult {
    data class Success(val data: List<WeatherEntity>) : WeatherResult()
    data class Error(val message: String) : WeatherResult()
    data class FallBack(val data :List<WeatherEntity>) : WeatherResult()
}
