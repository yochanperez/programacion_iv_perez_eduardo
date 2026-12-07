package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// FUNCIÓN PARA CONTAR BLOQUES/TURNOS PARES E IMPARES DE CONFERENCIA (_mp)
fun contarTurnosConferencia_mp(totalBloques: Int): Pair<Int, Int> {
    var turnosPares = 0
    var turnosImpares = 0

    for (bloque in 1..totalBloques) {
        if (bloque % 2 == 0) {
            turnosPares++
        } else {
            turnosImpares++
        }
    }

    return Pair(turnosPares, turnosImpares)
}

// COMPOSABLE (_mp)
@Composable
fun ConteoTurnosConferencia_mp() {
    var totalBloquesTexto by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Conteo de bloques de conferencia (pares e impares)",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = totalBloquesTexto,
            onValueChange = { totalBloquesTexto = it },
            label = { Text("Total de bloques/ponencias desde 1 hasta...") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // BOTÓN PARA EJECUTAR EL CONTEO DE BLOQUES
        Button(
            onClick = {
                val limite = totalBloquesTexto.toIntOrNull()

                if (limite != null && limite > 0) {
                    val (pares, impares) = contarTurnosConferencia_mp(limite)

                    resultado = "Entre el bloque 1 y el $limite hay: $pares bloques pares y $impares bloques impares"
                    mensajeError = ""
                } else {
                    mensajeError = "Escribe un número entero de bloques mayor a 0"
                    resultado = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Contar bloques")
        }

        // MOSTRAR MENSAJE DE ERROR
        if (mensajeError.isNotEmpty()) {
            Text(
                text = mensajeError,
                color = MaterialTheme.colorScheme.error
            )
        }

        // MOSTRAR RESULTADO
        if (resultado.isNotEmpty()) {
            Text(
                text = resultado,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}