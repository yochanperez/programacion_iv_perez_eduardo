package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// Ejercicio básico (_mp): Scaffold mínimo con TopAppBar para asistencia/evaluación de ponencias
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EjercicioBasicoScaffold_mp() {
    var puntajePonencia1 by remember { mutableStateOf("") }
    var puntajePonencia2 by remember { mutableStateOf("") }
    val promedioConferencia = ((puntajePonencia1.toDoubleOrNull() ?: 0.0) + (puntajePonencia2.toDoubleOrNull() ?: 0.0)) / 2

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Evaluación de sesiones de conferencia (_mp)") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = puntajePonencia1,
                onValueChange = { puntajePonencia1 = it },
                label = { Text("Puntaje sesión 1 (0 - 10)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = puntajePonencia2,
                onValueChange = { puntajePonencia2 = it },
                label = { Text("Puntaje sesión 2 (0 - 10)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Text(
                if (promedioConferencia >= 7.0) "Ponencia aprobada ✓ (${"%.2f".format(promedioConferencia)})"
                else "Ponencia por revisar ✗ (${"%.2f".format(promedioConferencia)})"
            )
        }
    }
}