package com.example.weatherapp.ViewModel

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import android.util.Log.e
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.WeatherResult
import com.example.weatherapp.data.local.WeatherDao
import com.example.weatherapp.data.local.WeatherEntity
import com.example.weatherapp.data.remote.WeatherRepository
import kotlinx.coroutines.launch

class
WeatherViewModel(
    val weatherRepository: WeatherRepository
) : ViewModel()
 {
    var forecast by mutableStateOf<List<WeatherEntity>>(emptyList())
     var dayForecast by mutableStateOf<List<String>>(emptyList())
     var showNoInternetDialog by mutableStateOf(false)
     var cityName by mutableStateOf("")
     var isError by mutableStateOf(false)
     var isLoading by mutableStateOf(false)


     fun dismissNoInternetDialog() {
         showNoInternetDialog = false
     }
      fun loadWeather(city: String, context : Context) {

         viewModelScope.launch {
             isLoading = true
             isError = false
             try {
                 when (val result = weatherRepository.fetchWeather(city)) {

                     is WeatherResult.Success -> {
                         updateForecast(result.data)
                         isError = false
                     }

                     is WeatherResult.Error -> {
                         isError = true
                     }
                     is WeatherResult.FallBack ->{
                         isError = true
                         if(forecast.isEmpty()) {
                             updateForecast(result.data)
                         }
                         if (!isInternetAvailable(context)) {
                             showNoInternetDialog = true
                         }
                     }

                     else -> {}
                 }

             } catch (e: Exception) {
                 isError = true
             } finally {
                 isLoading = false
             }
         }
     }

     private fun updateForecast(result:List<WeatherEntity> ){
         forecast = result
         dayForecast = result
             .filter { it.date.contains("12:00:00") }
             .take(3)
             .map { it.temperature.toString() }

         cityName = result.first().city
     }
 }

fun isInternetAvailable(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}


