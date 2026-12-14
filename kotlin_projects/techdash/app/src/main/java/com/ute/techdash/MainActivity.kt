package com.ute.techdash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash.notificaciones.crearCanalesNotificacion
import com.ute.techdash.ui.NavGraphMp
import com.ute.techdash.ui.media.PantallaAudio
import com.ute.techdash.ui.notificaciones.PantallaConfigFCM
import com.ute.techdash.ui.notificaciones.PantallaNotificacionesLocales
import com.ute.techdash.ui.notificaciones.crearCanalesNotificacionMp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        crearCanalesNotificacion(this)
        crearCanalesNotificacionMp(this)
        setContent {
            MaterialTheme {
                TechDashApp()
            }
        }
    }
}

@Composable
fun TechDashApp() {
    val navController = rememberNavController()
    var modoEventosMp by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !modoEventosMp,
                    onClick = { modoEventosMp = false },
                    label = { Text("Modo Base") }
                )
                FilterChip(
                    selected = modoEventosMp,
                    onClick = { modoEventosMp = true },
                    label = { Text("Eventos & Conferencias (_mp)") }
                )
            }
        }

        if (modoEventosMp) {
            NavGraphMp(modifier = Modifier.weight(1f))
        } else {
            // Si ya tienes ConectividadRepository y BannerConectividad en tu paquete,
            // colócalos aquí arriba fuera del NavHost para que envuelvan toda la app.
            NavHost(
                navController = navController,
                startDestination = "dashboard",
                modifier = Modifier.weight(1f)
            ) {
                composable("dashboard") { PantallaDashboard(navController) }
                composable("notificaciones") { PantallaNotificacionesLocales() }
                composable("fcm") { PantallaConfigFCM() }
                composable("streaming") { PantallaAudio() }
                // Descomenta o añade tus pantallas cuando estén en este paquete:
                // composable("gps") { PantallaGPS() }
                // composable("sensores") { PantallaSensores() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDashboard(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("TechDash", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaModulo(
                titulo = "GPS y Ubicación",
                subtitulo = "Coordenadas en tiempo real",
                icono = Icons.Default.LocationOn,
                color = MaterialTheme.colorScheme.primaryContainer,
                onClick = { navController.navigate("gps") }
            )
            TarjetaModulo(
                titulo = "Sensores del dispositivo",
                subtitulo = "Acelerómetro, giroscopio y luz",
                icono = Icons.Default.Sensors,
                color = MaterialTheme.colorScheme.secondaryContainer,
                onClick = { navController.navigate("sensores") }
            )
            TarjetaModulo(
                titulo = "Media y Streaming",
                subtitulo = "Video y audio online",
                icono = Icons.Default.PlayCircle,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                onClick = { navController.navigate("streaming") }
            )
            TarjetaModulo(
                titulo = "Notificaciones locales",
                subtitulo = "Canales, botones, progreso y alertas",
                icono = Icons.Default.NotificationsActive,
                color = MaterialTheme.colorScheme.surfaceVariant,
                onClick = { navController.navigate("notificaciones") }
            )
            TarjetaModulo(
                titulo = "Configuración FCM",
                subtitulo = "Token del dispositivo y suscripción a topics",
                icono = Icons.Default.CloudQueue,
                color = MaterialTheme.colorScheme.secondaryContainer,
                onClick = { navController.navigate("fcm") }
            )
        }
    }
}

@Composable
private fun TarjetaModulo(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, modifier = Modifier.size(28.dp))
            }
            Column {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}