package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Ejercicio básico (_mp): lista de sesiones/bloques de conferencia, turno par o impar
@Composable
fun EjercicioBasicoLazyColumn_mp() {
    val sesionesConferencia = (1..20).map { "Sesión #$it · Sala Principal" }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(sesionesConferencia.indices.toList()) { indice ->
            val numeroBloque = indice + 1
            // Condicional simple por cada sesión de la agenda
            val esTurnoPar = numeroBloque % 2 == 0
            Text(
                text = "${sesionesConferencia[indice]} → ${if (esTurnoPar) "Turno Par (Tarde)" else "Turno Impar (Mañana)"}",
                color = if (esTurnoPar) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
    }
}