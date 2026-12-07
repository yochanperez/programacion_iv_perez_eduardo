package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

// Ejercicio (_mp): cálculo del área de una sala/escenario trapezoidal para conferencias
@Composable
fun EjercicioTrapecio_mp() {

    var anchoFondoSala by remember { mutableStateOf("") }
    var anchoEscenario by remember { mutableStateOf("") }
    var fondoSalaMetros by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Calculadora de área de sala trapezoidal para conferencias (_mp)",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = anchoFondoSala,
            onValueChange = { anchoFondoSala = it },
            label = { Text("Ancho posterior de la sala (m)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = anchoEscenario,
            onValueChange = { anchoEscenario = it },
            label = { Text("Ancho frontal / escenario (m)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = fondoSalaMetros,
            onValueChange = { fondoSalaMetros = it },
            label = { Text("Profundidad de la sala (m)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val areaSala = calcularAreaSalaConferencia_mp(
                    baseMayor = anchoFondoSala.toDoubleOrNull(),
                    baseMenor = anchoEscenario.toDoubleOrNull(),
                    altura = fondoSalaMetros.toDoubleOrNull()
                )

                resultado = if (areaSala != null) {
                    "Área útil de la sala de conferencias: %.2f m²".format(areaSala)
                } else {
                    "Ingrese medidas numéricas mayores que cero para la sala"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular área de sala")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

fun calcularAreaSalaConferencia_mp(
    baseMayor: Double?,
    baseMenor: Double?,
    altura: Double?
): Double? {
    if (baseMayor == null || baseMenor == null || altura == null) return null
    if (baseMayor <= 0 || baseMenor <= 0 || altura <= 0) return null

    return ((baseMayor + baseMenor) * altura) / 2.0
}