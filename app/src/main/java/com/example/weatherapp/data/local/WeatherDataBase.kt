package com.example.weatherapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(entities = [WeatherEntity::class], version = 1, exportSchema = false)
    abstract class WeatherDataBase : RoomDatabase() {

        companion object {
            @Volatile
            private var INSTANCE: WeatherDataBase? = null

            fun getDatabase(context: Context): WeatherDataBase {
                return INSTANCE ?: synchronized(this) {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        WeatherDataBase::class.java,
                        "weather_database"
                    ).build()
                    INSTANCE = instance
                    instance
                }
            }
        }
    abstract fun weatherDao(): WeatherDao
    }
