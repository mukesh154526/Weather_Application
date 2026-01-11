package com.example.weatherapp.data

data class WeatherResponse(
    val list: List<ForecastItem>,
    val city: City
)

data class ForecastItem(
    val dt_txt: String,
    val main: Main,
    val weather: List<Weather>
)

data class Main(
    val temp: Double
)

data class Weather(
    val main: String,
    val icon: String
)

data class City(
    val name: String
)
