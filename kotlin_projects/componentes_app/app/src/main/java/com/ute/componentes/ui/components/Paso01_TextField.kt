package com.ute.componentes.ui.components


import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField


import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color


import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp




// Ejercicio básico: promedio de dos notas con condicional
@Composable
fun Paso01_TextField() {
    var nota1 by remember { mutableStateOf("") }
    var nota2 by remember { mutableStateOf("") }


    // toDoubleOrNull() evita que la app truene si el campo está vacío o
    // tiene texto no numérico — devuelve null y usamos 0.0 como respaldo
    val n1 = nota1.toDoubleOrNull() ?: 0.0
    val n2 = nota2.toDoubleOrNull() ?: 0.0
    val promedio = (n1 + n2) / 2


    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Calculadora de promedio", style = MaterialTheme.typography.titleMedium)


        OutlinedTextField(
            value = nota1,
            onValueChange = { nota1 = it },
            label = { Text("Nota 1") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = nota2,
            onValueChange = { nota2 = it },
            label = { Text("Nota 2") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )


        Text("Promedio: %.2f".format(promedio))


        // Condicional simple: el texto y el color dependen del valor calculado
        Text(
            text  = if (promedio >= 7.0) "Aprobado ✓" else "Reprobado ✗",
            color = if (promedio >= 7.0) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error
        )
    }
}


