package com.example.weatherapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.repo.CityNotFoundException
import com.example.weatherapp.data.repo.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class WeatherViewModel(private val repo: WeatherRepository) : ViewModel() {

    private val busy = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private var lastAction: Action? = null

    val uiState: StateFlow<UiState> = combine(
        repo.cities.catch { error.value = "Veritabanı hatası" },
        busy,
        error
    ) { list, isBusy, err ->
        when {
            err != null -> UiState.Error(err)
            isBusy -> UiState.Loading
            else -> UiState.Success(list)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun onAction(action: Action) {
        when (action) {
            is Action.AddCity -> { lastAction = action; run { repo.addCity(action.name) } }
            is Action.Refresh -> { lastAction = action; run { repo.refresh(action.city) } }
            Action.Retry -> lastAction?.let { onAction(it) } ?: run { error.value = null }
            Action.Dismiss -> error.value = null
        }
    }

    private fun run(block: suspend () -> Unit) {
        viewModelScope.launch {
            error.value = null
            busy.value = true
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = e.toUserMessage()
            } finally {
                busy.value = false
            }
        }
    }

    private fun Exception.toUserMessage(): String = when (this) {
        is CityNotFoundException -> "Şehir bulunamadı."
        is IOException -> "İnternet bağlantısı yok."
        is HttpException -> when (code()) {
            401 -> "API key geçersiz."
            429 -> "Çok fazla istek, biraz bekle."
            else -> "Sunucu hatası (${code()})."
        }
        else -> "Beklenmeyen hata: ${message}"
    }
}
