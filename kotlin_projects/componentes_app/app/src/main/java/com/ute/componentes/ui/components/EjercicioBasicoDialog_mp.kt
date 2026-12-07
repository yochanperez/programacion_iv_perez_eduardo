package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// Ejercicio básico (_mp): AlertDialog con mensaje condicional para acreditación de conferencias
@Composable
fun EjercicioBasicoDialog_mp() {
    var aforoInscritoTexto by remember { mutableStateOf("") }
    var mostrarDialogo     by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = aforoInscritoTexto,
            onValueChange = { aforoInscritoTexto = it },
            label = { Text("Asistentes registrados en sala") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        Button(onClick = { mostrarDialogo = true }) {
            Text("Verificar aforo")
        }
    }

    if (mostrarDialogo) {
        val asistentes = aforoInscritoTexto.toIntOrNull() ?: 0
        // El texto del diálogo cambia según la capacidad de la sala de conferencias
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Estado de acreditación") },
            text = {
                Text(
                    if (asistentes >= 18) "Cupo mínimo alcanzado para iniciar la conferencia."
                    else "Aforo insuficiente: faltan asistentes para abrir la sesión."
                )
            },
            confirmButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("OK") }
            }
        )
    }
}