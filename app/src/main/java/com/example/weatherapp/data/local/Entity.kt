package com.example.weatherapp.data.local

import androidx.compose.ui.graphics.ImageBitmap
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_forecast")
data class WeatherEntity(
    @PrimaryKey val date: String,
    val city: String,
    val temperature: Double,
    val condition: String,
    val icon: String
)