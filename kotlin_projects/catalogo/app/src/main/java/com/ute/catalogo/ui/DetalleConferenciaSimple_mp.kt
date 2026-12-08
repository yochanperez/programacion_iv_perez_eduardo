// ui/DetalleConferenciaSimple_mp.kt
package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.catalogo.model.conferenciasDeMuestra_mp
import com.ute.catalogo.ui.theme.CatalogoTheme

@Composable
fun DetalleConferenciaSimple_mp(
    conferenciaId: Int,
    onVolver: () -> Unit
) {
    val conferencia = conferenciasDeMuestra_mp.find { it.id == conferenciaId }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (conferencia == null) {
            Text("Conferencia #$conferenciaId no encontrada")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = conferencia.tituloCharla,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("Ponente: ${conferencia.ponente}")
                Text("Track: ${conferencia.track}")
                Text("Sala / Auditorio: ${conferencia.salaAuditorio}")
                Text("Horario: ${conferencia.horario}")
                Text("Tipo de pase: ${conferencia.tipoPase}")
                Text(
                    text = "Ticket: $${"%.2f".format(conferencia.precioTicket)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Cupos disponibles: ${conferencia.cuposDisponibles} / ${conferencia.aforoMaximo}")
                OutlinedButton(
                    onClick = onVolver,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Volver a la agenda")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleConferenciaSimple_mp_Preview() {
    CatalogoTheme {
        val primerId = conferenciasDeMuestra_mp.firstOrNull()?.id ?: 1
        DetalleConferenciaSimple_mp(conferenciaId = primerId, onVolver = {})
    }
}