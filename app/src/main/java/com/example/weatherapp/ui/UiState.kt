package com.example.weatherapp.ui

import com.example.weatherapp.data.local.WeatherEntity

sealed class UiState {
    object Loading : UiState()
    data class Success(val cities: List<WeatherEntity>) : UiState()
    data class Error(val message: String) : UiState()
}

sealed class Action {
    data class AddCity(val name: String) : Action()
    data class Refresh(val city: WeatherEntity) : Action()
    object Retry : Action()
    object Dismiss : Action()
}
