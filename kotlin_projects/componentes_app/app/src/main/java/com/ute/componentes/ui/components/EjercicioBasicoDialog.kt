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

// Ejercicio básico: AlertDialog con mensaje condicional
@Composable
fun EjercicioBasicoDialog() {
    var edadTexto      by remember { mutableStateOf("") }
    var mostrarDialogo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = edadTexto,
            onValueChange = { edadTexto = it },
            label = { Text("Edad") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        Button(onClick = { mostrarDialogo = true }) {
            Text("Verificar")
        }
    }

    if (mostrarDialogo) {
        val edad = edadTexto.toIntOrNull() ?: 0
        // El texto del diálogo cambia según la condición
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Resultado") },
            text  = {
                Text(
                    if (edad >= 18) "Eres mayor de edad."
                    else "Eres menor de edad."
                )
            },
            confirmButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("OK") }
            }
        )
    }
}