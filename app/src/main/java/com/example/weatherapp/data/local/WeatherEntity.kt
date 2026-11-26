package com.example.weatherapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather")
data class WeatherEntity(
    @PrimaryKey val city: String,
    val country: String,
    val lat: Double,
    val lon: Double,
    val tempC: Double,
    val description: String,
    val humidity: Int,
    val updatedAt: Long
)
