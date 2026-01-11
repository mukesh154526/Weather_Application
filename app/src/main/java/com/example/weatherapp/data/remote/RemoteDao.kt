package com.example.weatherapp.data.remote


import RetrofitClient.weatherApi
import android.R
import android.util.Log
import android.util.Log.e
import com.example.weatherapp.data.WeatherResult
import com.example.weatherapp.data.local.WeatherDao
import com.example.weatherapp.data.local.WeatherEntity

class WeatherRepository(
    private val dao: WeatherDao
) {
    companion object {
        private const val API_KEY = "e774fc1686f8d00d09893d5d9bfd9fc5"
    }

    suspend fun fetchWeather(city: String): WeatherResult {
        return try {
            val response = weatherApi.getForecast(city, API_KEY)
            if(response!=null) {

                val dailyForecast = response.list
                    .map {
                        WeatherEntity(
                            date = it.dt_txt,
                            city = response.city.name,
                            temperature = it.main.temp,
                            condition = it.weather.first().main,
                            icon = it.weather.first().icon
                        )
                    }
                dao.clearAll()
                dao.insertForecast(dailyForecast)
                WeatherResult.Success(dailyForecast)
            }
            else {
                Log.d("WeatherRepository", "Error fetching weather: $response")
                WeatherResult.Error("No weather data found")
            }

        } catch (e: Exception) {
            // Offline fallback
            Log.d("WeatherRepository", "Error fetching weather: ${e.message}")
            WeatherResult.FallBack(dao.getForecast())
        }
    }
}
