package com.example.weatherapp.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Step 1: geocoding response (only the fields we need)
@Serializable
data class GeoDto(
    val name: String,
    val lat: Double,
    val lon: Double,
    val country: String
)

// Step 2: current weather response
@Serializable
data class WeatherResponse(
    val name: String,
    val main: MainDto,
    val weather: List<ConditionDto>
)

@Serializable
data class MainDto(
    @SerialName("temp") val temperature: Double,
    val humidity: Int
)

@Serializable
data class ConditionDto(val description: String)
