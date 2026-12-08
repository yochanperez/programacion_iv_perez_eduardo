package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// Ejercicio básico: NavigationBar que cambia entre suma y resta
@Composable
fun EjercicioBasicoNavigationBar() {
    var operacion by remember { mutableStateOf("suma") }
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }

    val numA = a.toDoubleOrNull() ?: 0.0
    val numB = b.toDoubleOrNull() ?: 0.0
    // El resultado depende de qué pestaña está activa
    val resultado = if (operacion == "suma") numA + numB else numA - numB

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = operacion == "suma",
                    onClick  = { operacion = "suma" },
                    icon     = { Icon(Icons.Default.Add, contentDescription = "Suma") },
                    label    = { Text("Suma") }
                )
                NavigationBarItem(
                    selected = operacion == "resta",
                    onClick  = { operacion = "resta" },
                    icon     = { Icon(Icons.Default.Remove, contentDescription = "Resta") },
                    label    = { Text("Resta") }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = a,
                onValueChange = { a = it },
                label = { Text("Número A") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = b,
                onValueChange = { b = it },
                label = { Text("Número B") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Text(
                text = "Resultado (${operacion}): $resultado",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}