package com.ute.techdash.ui.notificaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Pantalla de configuración FCM para suscribirse a topics de tracks,
 * salas y alertas operativas del congreso (versión _mp).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConfigFCM_mp() {
    val repo = remember { TokenFcmRepositoryMp() }
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    var token by remember { mutableStateOf("") }
    var suscripciones by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(Unit) {
        token = repo.obtenerToken() ?: ""
    }

    val topicsEvento = remember {
        listOf(
            "track_ia_keynotes" to "Track IA y Keynotes (Auditorio Magna A)",
            "track_mobile_cloud" to "Track Mobile & Cloud (Lab Cloud 3)",
            "sala_innovacion_b" to "Avisos de Sala Innovación B",
            "alertas_aforo_staff" to "Alertas de aforo y control de acceso"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Push del Congreso (FCM)",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Token del dispositivo (Staff / Asistente)",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = token.ifEmpty { "Obteniendo token FCM..." },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (token.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(token))
                                    println("Token FCM copiado: $token")
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Copiar token")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Topics por Track y Sala",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            items(topicsEvento) { (topicId, nombre) ->
                val estasSuscrito = topicId in suscripciones
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(nombre, fontWeight = FontWeight.Medium)
                            Text(
                                text = if (estasSuscrito) "Suscrito ($topicId)" else "No suscrito",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (estasSuscrito) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = estasSuscrito,
                            onCheckedChange = { activar ->
                                scope.launch {
                                    if (activar) {
                                        repo.suscribirA(topicId)
                                        suscripciones = suscripciones + topicId
                                    } else {
                                        repo.desuscribirDe(topicId)
                                        suscripciones = suscripciones - topicId
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
