package com.example.weatherapp.data.repo

import com.example.weatherapp.BuildConfig
import com.example.weatherapp.data.local.WeatherDao
import com.example.weatherapp.data.local.WeatherEntity
import com.example.weatherapp.data.remote.WeatherApi
import kotlinx.coroutines.flow.Flow

class CityNotFoundException : Exception()

class WeatherRepository(
    private val api: WeatherApi,
    private val dao: WeatherDao
) {
    // UI always reads from the database
    val cities: Flow<List<WeatherEntity>> = dao.observeAll()

    // network (2 steps) -> save into Room -> Flow emits automatically
    suspend fun addCity(query: String) {
        val geo = api.geocode(query.trim(), 1, BuildConfig.API_KEY).firstOrNull()
            ?: throw CityNotFoundException()
        val w = api.currentWeather(geo.lat, geo.lon, "metric", BuildConfig.API_KEY)
        dao.insert(
            WeatherEntity(
                city = geo.name,
                country = geo.country,
                lat = geo.lat,
                lon = geo.lon,
                tempC = w.main.temperature,
                description = w.weather.firstOrNull()?.description ?: "-",
                humidity = w.main.humidity,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun refresh(entity: WeatherEntity) {
        val w = api.currentWeather(entity.lat, entity.lon, "metric", BuildConfig.API_KEY)
        dao.update(
            entity.copy(
                tempC = w.main.temperature,
                description = w.weather.firstOrNull()?.description ?: "-",
                humidity = w.main.humidity,
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
