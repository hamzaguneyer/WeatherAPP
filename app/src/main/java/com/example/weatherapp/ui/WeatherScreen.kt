package com.example.weatherapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun WeatherScreen(state: UiState, onAction: (Action) -> Unit) {
    var input by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp).statusBarsPadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Şehir") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { onAction(Action.AddCity(input)); input = "" },
                enabled = input.isNotBlank() && state !is UiState.Loading
            ) { Text("Ekle") }
        }
        Spacer(Modifier.height(16.dp))

        when (state) {
            UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }
            is UiState.Error -> Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onAction(Action.Retry) }) { Text("Retry") }
                    OutlinedButton(onClick = { onAction(Action.Dismiss) }) { Text("Kapat") }
                }
            }
            is UiState.Success ->
                if (state.cities.isEmpty()) {
                    Text("Henüz şehir yok. Bir şehir ekle.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.cities, key = { it.city }) { c ->
                            Card(Modifier.fillMaxWidth()) {
                                Row(
                                    Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${c.city}, ${c.country}", style = MaterialTheme.typography.titleMedium)
                                        Text("${"%.1f".format(c.tempC)}°C · ${c.description}")
                                        Text("Nem: %${c.humidity}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    TextButton(onClick = { onAction(Action.Refresh(c)) }) { Text("Yenile") }
                                }
                            }
                        }
                    }
                }
        }
    }
}
