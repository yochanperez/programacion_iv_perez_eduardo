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

// Ejercicio básico (_mp): NavigationBar que alterna entre sumar y restar cupos de conferencia
@Composable
fun EjercicioBasicoNavigationBar_mp() {
    var modoOperacion by remember { mutableStateOf("ingresos") }
    var cuposBase by remember { mutableStateOf("") }
    var cuposAjuste by remember { mutableStateOf("") }

    val base = cuposBase.toDoubleOrNull() ?: 0.0
    val ajuste = cuposAjuste.toDoubleOrNull() ?: 0.0
    // El resultado depende de qué pestaña del aforo de conferencias está activa
    val cuposFinales = if (modoOperacion == "ingresos") base + ajuste else base - ajuste
    val etiquetaModo = if (modoOperacion == "ingresos") "Sumar cupos" else "Restar cupos"

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = modoOperacion == "ingresos",
                    onClick = { modoOperacion = "ingresos" },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Sumar cupos") },
                    label = { Text("Sumar cupos") }
                )
                NavigationBarItem(
                    selected = modoOperacion == "retiros",
                    onClick = { modoOperacion = "retiros" },
                    icon = { Icon(Icons.Default.Remove, contentDescription = "Restar cupos") },
                    label = { Text("Restar cupos") }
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
                value = cuposBase,
                onValueChange = { cuposBase = it },
                label = { Text("Aforo inicial de la sala") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = cuposAjuste,
                onValueChange = { cuposAjuste = it },
                label = { Text("Asistentes a sumar o restar") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Text(
                text = "Cupos calculados ($etiquetaModo): $cuposFinales",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}