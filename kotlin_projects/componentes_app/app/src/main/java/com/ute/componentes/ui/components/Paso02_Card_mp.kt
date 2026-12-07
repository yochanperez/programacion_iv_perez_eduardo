package com.ute.componentes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.componentes.models.Asistente_mp
import com.ute.componentes.models.asistentesDeMuestra_mp

// ── Composable reutilizable (_mp) — tarjeta de asistente o ponente en conferencia ──
@Composable
fun TarjetaAsistente_mp(
    asistente: Asistente_mp,
    onClick: () -> Unit = {},
    onCheckIn: () -> Unit = {},
    onConfirmar: () -> Unit = {}
) {
    // ElevatedCard con onClick → toda la tarjeta es presionable
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── Avatar con inicial ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = asistente.nombre.first().uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.width(12.dp))

            // ── Datos del asistente / ponente ──────────────────────────────
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = asistente.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = asistente.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                // AssistChip — código de credencial / ticket de la conferencia
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            text = asistente.codigoTicket,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }

            // ── Acciones rápidas de acreditación ───────────────────────────
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onConfirmar) {
                    Icon(
                        imageVector = if (asistente.confirmado) Icons.Default.Favorite
                        else Icons.Default.FavoriteBorder,
                        contentDescription = if (asistente.confirmado) "Quitar confirmación"
                        else "Confirmar asistencia",
                        tint = if (asistente.confirmado)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onCheckIn) {
                    Icon(
                        imageVector = Icons.Default.EventAvailable,
                        contentDescription = "Acreditar en sala",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// ── Screen del paso 2 (_mp): muestra tarjetas de asistentes con datos estáticos ──
@Composable
fun Paso02_CardScreen_mp() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Paso 2 · Card y ElevatedCard en Conferencias (_mp)",
            style = MaterialTheme.typography.titleMedium
        )
        HorizontalDivider()

        Text(
            text = "ElevatedCard — asistente / ponente interactivo",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Mostramos los primeros 3 asistentes de la lista de muestra _mp
        asistentesDeMuestra_mp.take(3).forEach { asistente ->
            TarjetaAsistente_mp(
                asistente = asistente,
                onClick = { /* En el Paso 6: navegar al detalle de acreditación */ },
                onCheckIn = { /* En el Paso 6: mostrar snackbar de check-in */ },
                onConfirmar = { /* En el Paso 3: alternar confirmación */ }
            )
        }

        HorizontalDivider()
        Text(
            text = "Comparación de variantes para salas y pases",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Card plana
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Card — agenda general sin elevación",
                modifier = Modifier.padding(16.dp)
            )
        }

        // ElevatedCard
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "ElevatedCard — ponencia destacada con sombra",
                modifier = Modifier.padding(16.dp)
            )
        }

        // OutlinedCard
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "OutlinedCard — sala auxiliar con borde",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso02_Preview_mp() {
    MaterialTheme { Paso02_CardScreen_mp() }
}