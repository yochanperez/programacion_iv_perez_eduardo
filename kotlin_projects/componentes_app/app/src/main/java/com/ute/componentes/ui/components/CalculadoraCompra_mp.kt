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

// Función independiente para gestión de eventos y conferencias (_mp)
fun calcularPresupuestoSala_mp(
    tarifaHoraSala: Double,
    horasReserva: Int,
    tipoOrganizador: Int
): Double {
    val subtotal = tarifaHoraSala * horasReserva

    // Porcentaje según categoría del organizador del evento
    val porcentajeOrganizador = when (tipoOrganizador) {
        1 -> 0.0   // Externo / Corporativo (0%)
        2 -> 0.05  // Comunidad Académica / Ponente (5%)
        3 -> 0.15  // Patrocinador Oficial del Congreso (15%)
        else -> 0.0
    }

    // Descuento adicional acumulado del 5% si el alquiler de sala supera los $200
    val porcentajeAdicional = if (subtotal > 200.0) 0.05 else 0.0

    val porcentajeTotal = porcentajeOrganizador + porcentajeAdicional
    val montoDescuento = subtotal * porcentajeTotal

    return subtotal - montoDescuento
}

@Composable
fun CalculadoraReservaSala_mp() {
    var tarifaHoraSala by remember { mutableStateOf("") }
    var horasReserva by remember { mutableStateOf("") }
    var tipoOrganizador by remember { mutableStateOf("") }

    var resultado by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Calculadora de reserva de sala para conferencias (_mp)",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = tarifaHoraSala,
            onValueChange = { tarifaHoraSala = it },
            label = { Text("Tarifa por hora del auditorio/sala ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = horasReserva,
            onValueChange = { horasReserva = it },
            label = { Text("Horas de duración de la conferencia") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = tipoOrganizador,
            onValueChange = { tipoOrganizador = it },
            label = { Text("Organizador (1 = Externo, 2 = Ponente, 3 = Patrocinador)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val tarifa = tarifaHoraSala.toDoubleOrNull()
                val horas = horasReserva.toIntOrNull()
                val organizador = tipoOrganizador.toIntOrNull()

                when {
                    tarifa == null || tarifa <= 0.0 -> {
                        resultado = "Error: Ingrese una tarifa por hora válida y mayor a 0."
                        esError = true
                    }
                    horas == null || horas <= 0 -> {
                        resultado = "Error: Ingrese una cantidad entera de horas mayor a 0."
                        esError = true
                    }
                    organizador == null || organizador !in 1..3 -> {
                        resultado = "Error: Tipo de organizador no válido. Use 1 (Externo), 2 (Ponente) o 3 (Patrocinador)."
                        esError = true
                    }
                    else -> {
                        val subtotal = tarifa * horas
                        val totalFinal = calcularPresupuestoSala_mp(tarifa, horas, organizador)
                        val descuentoAplicado = subtotal - totalFinal

                        resultado = buildString {
                            appendLine("Subtotal reserva de sala: $%.2f".format(subtotal))
                            appendLine("Descuento por convenio: $%.2f".format(descuentoAplicado))
                            append("Total presupuesto sala: $%.2f".format(totalFinal))
                        }
                        esError = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular presupuesto de sala")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = if (esError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}