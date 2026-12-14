package com.ute.techdash.ui.permisos

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ute.techdash.utils.PermisosHelper_mp

data class ConfigPermisoMp(
    val permiso: String,
    val nombre: String,
    val descripcion: String,
    val icono: ImageVector,
    val obligatorio: Boolean = true
)

/**
 * Pantalla de verificación de permisos requeridos para el personal del evento
 * (escáner QR, ubicación de sede, notificaciones de aforo y audio) (versión _mp).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPermisos_mp(onTodosConcedidos: () -> Unit = {}) {
    val context = LocalContext.current

    val configuraciones = remember {
        buildList {
            add(
                ConfigPermisoMp(
                    permiso = Manifest.permission.CAMERA,
                    nombre = "Cámara (Escáner QR)",
                    descripcion = "Necesaria para acreditar asistentes y validar gafetes en puerta.",
                    icono = Icons.Default.QrCodeScanner,
                    obligatorio = true
                )
            )
            add(
                ConfigPermisoMp(
                    permiso = Manifest.permission.ACCESS_FINE_LOCATION,
                    nombre = "Ubicación de sede",
                    descripcion = "Para ubicar pabellones y asignar puntos de acceso del recinto.",
                    icono = Icons.Default.LocationOn,
                    obligatorio = true
                )
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(
                    ConfigPermisoMp(
                        permiso = Manifest.permission.POST_NOTIFICATIONS,
                        nombre = "Alertas de aforo y salas",
                        descripcion = "Para recibir avisos de cupo crítico y cambios de horario.",
                        icono = Icons.Default.NotificationsActive,
                        obligatorio = false
                    )
                )
            }
            add(
                ConfigPermisoMp(
                    permiso = Manifest.permission.RECORD_AUDIO,
                    nombre = "Micrófono de sala",
                    descripcion = "Para notas de coordinación y pruebas de audio en ponencias.",
                    icono = Icons.Default.Mic,
                    obligatorio = false
                )
            )
        }
    }

    var estadoPermisos by remember {
        mutableStateOf(
            configuraciones.associate { cfg ->
                cfg.permiso to PermisosHelper_mp.tienePermiso(context, cfg.permiso)
            }
        )
    }

    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        estadoPermisos = estadoPermisos + resultados
    }

    val obligatoriosConcedidos = configuraciones
        .filter { it.obligatorio }
        .all { estadoPermisos[it.permiso] == true }

    LaunchedEffect(obligatoriosConcedidos) {
        if (obligatoriosConcedidos) onTodosConcedidos()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Permisos del Staff", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Habilita los permisos necesarios para operar el control de acceso y salas del evento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(configuraciones) { cfg ->
                    val concedido = estadoPermisos[cfg.permiso] == true

                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (concedido) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = cfg.icono,
                                    contentDescription = null,
                                    tint = if (concedido) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(cfg.nombre, fontWeight = FontWeight.SemiBold)
                                    if (cfg.obligatorio) {
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "*",
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = cfg.descripcion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            if (concedido) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Concedido",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                OutlinedButton(
                                    onClick = { lanzador.launch(arrayOf(cfg.permiso)) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text("Permitir", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "* Permisos obligatorios para puerta de acceso",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(8.dp))

                    val pendientes = configuraciones.filter {
                        estadoPermisos[it.permiso] != true
                    }

                    AnimatedVisibility(visible = pendientes.isNotEmpty()) {
                        Button(
                            onClick = {
                                lanzador.launch(pendientes.map { it.permiso }.toTypedArray())
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("Conceder ${pendientes.size} permiso(s) pendiente(s)")
                        }
                    }

                    AnimatedVisibility(visible = obligatoriosConcedidos) {
                        Button(
                            onClick = onTodosConcedidos,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("Continuar al panel del evento")
                        }
                    }
                }
            }
        }
    }
}
