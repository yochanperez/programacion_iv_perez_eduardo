package com.ute.techdash.ui.notificaciones

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * Pantalla de pruebas para notificaciones locales orientadas a conferencias,
 * cambios de sala, alertas de aforo y acreditaciones (versión _mp).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaNotificacionesLocales_mp() {
    val context = LocalContext.current
    var permisoNotif by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    var progresoSync by remember { mutableIntStateOf(0) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoNotif = concedido
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Alertas del Evento",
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
            if (!permisoNotif) {
                item {
                    ElevatedCard(
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Permiso de notificaciones requerido",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }) {
                                Text("Conceder")
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        NotificacionesHelperMp.simple(
                            context = context,
                            id = 101,
                            titulo = "Inicio de ponencia en 10 min",
                            mensaje = "Auditorio Magna A · Dra. Elena Torres (09:00 - 10:30)"
                        )
                    },
                    enabled = permisoNotif,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Aviso de inicio de sesión")
                }
            }

            item {
                Button(
                    onClick = {
                        NotificacionesHelperMp.expandible(
                            context = context,
                            id = 102,
                            titulo = "Cambio de sala y horario",
                            resumen = "Workshop Kotlin Multiplatform movido",
                            textoLargo = "El Workshop 'Kotlin Multiplatform & Compose' con el Ing. Mateo Valdés " +
                                "se traslada del Laboratorio Cloud 3 a la Sala Innovación B. " +
                                "Nuevo horario: 11:30 - 13:30. Presenta tu credencial QR en puerta."
                        )
                    },
                    enabled = permisoNotif,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Notificación expandible de cambio")
                }
            }

            item {
                Button(
                    onClick = {
                        NotificacionesHelperMp.conBotonesAcreditacion(
                            context = context,
                            id = 103,
                            titulo = "Check-in: Mesa Redonda VIP",
                            mensaje = "Salón Ejecutivo VIP · ¿Confirmar acreditación en puerta?",
                            sesionId = 42
                        )
                    },
                    enabled = permisoNotif,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Notificación de acreditación con botones")
                }
            }

            item {
                Button(
                    onClick = {
                        NotificacionesHelperMp.alertaAforoSala(
                            context = context,
                            id = 104,
                            sala = "Auditorio Magna A",
                            ocupados = 185,
                            aforoMaximo = 200
                        )
                    },
                    enabled = permisoNotif,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Alerta de aforo crítico de sala")
                }
            }

            item {
                Column {
                    Text(
                        text = "Sincronización de agenda y acreditaciones: $progresoSync%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = progresoSync.toFloat(),
                        onValueChange = {
                            progresoSync = it.toInt()
                            if (permisoNotif) {
                                NotificacionesHelperMp.conProgresoSincronizacion(
                                    context = context,
                                    id = 105,
                                    titulo = "Sincronizando padrón de asistentes...",
                                    progreso = progresoSync,
                                    completa = progresoSync >= 100
                                )
                            }
                        },
                        valueRange = 0f..100f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
