package com.example.weatherapp.screen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.AbsoluteCutCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherapp.R
import com.example.weatherapp.ViewModel.WeatherViewModel
import com.example.weatherapp.ViewModel.WeatherViewModelFactory
import com.example.weatherapp.data.local.WeatherDataBase
import com.example.weatherapp.data.local.WeatherEntity
import com.example.weatherapp.data.remote.WeatherRepository
import com.example.weatherapp.ui.theme.WeatherAppTheme

class MainActivity : ComponentActivity() {
    private lateinit var weatherViewModel: WeatherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = WeatherDataBase.getDatabase(this).weatherDao()
        val repository = WeatherRepository(dao)
        val factory = WeatherViewModelFactory(repository)
        weatherViewModel = ViewModelProvider(this, factory)[WeatherViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = weatherViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier, viewModel: WeatherViewModel) {
    var query by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(30.dp),
    ) {
        CustomTextView(
            text = stringResource(R.string.app_welcome),
            fontSize = 23.sp,
            modifier = Modifier.padding(top = 24.dp),
            fontWeight = FontWeight.Bold,
        )

        Box(modifier = Modifier.padding(top = 30.dp, bottom = 20.dp)) {
            SimpleSearchBar(
                query = query,
                onQueryChange = { query = it },
                onSearch = {
                    viewModel.loadWeather(query, context)
                    query = ""
                }
            )
        }

        NoInternetDialog(
            show = viewModel.showNoInternetDialog,
            onDismiss = { viewModel.dismissNoInternetDialog() }
        )

        LaunchedEffect(viewModel.isError) {
            if (viewModel.isError) {
                Toast.makeText(
                    context,
                    "Unable to fetch weather. Showing previous city data.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        if (viewModel.isLoading) {
            val keyboardController = LocalSoftwareKeyboardController.current
            keyboardController?.hide()
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = modifier.padding(140.dp, 70.dp)) {
                    CircularProgressIndicator()
                }
                CustomTextView(stringResource(R.string.loading_weather))
            }
        } else {
            if (viewModel.cityName.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = stringResource(R.string.location_icon_desc)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    CustomTextView(
                        text = stringResource(R.string.selected_city, viewModel.cityName),
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                val dayList = listOf(
                    stringResource(R.string.day_today),
                    stringResource(R.string.day_tomorrow),
                    stringResource(R.string.day_after_tomorrow)
                )
                DayForecastTempView(dayList, viewModel.dayForecast)

                Spacer(Modifier.heightIn(10.dp))
                CustomTextView(
                    text = stringResource(R.string.minute_forecast),
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                MinuteForecastingView(viewModel.forecast)
            } else {
                Box(modifier = Modifier.padding(30.dp, 180.dp)) {
                    CustomTextView(
                        text = stringResource(R.string.choose_city),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(R.color.black)
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherItem(item: WeatherEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(modifier = Modifier.padding(10.dp)) {
            Column {
                AnnotedTextView(title = stringResource(R.string.label_date), value = item.date)
                AnnotedTextView(title = stringResource(R.string.label_temperature), value = "${item.temperature}°C")
                AnnotedTextView(title = stringResource(R.string.label_condition), value = item.condition)
            }
        }
    }
}

@Composable
fun SimpleSearchBar(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = stringResource(R.string.search_placeholder))
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        shape = AbsoluteCutCornerShape(2.dp),
    )
}

@Composable
fun AnnotedTextView(title: String, value: String) {
    Text(
        buildAnnotatedString {
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                append("$title: ")
            }
            append(value)
        }
    )
}