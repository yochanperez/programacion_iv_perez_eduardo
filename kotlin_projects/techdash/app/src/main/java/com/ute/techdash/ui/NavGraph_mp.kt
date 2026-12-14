package com.ute.techdash.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash.ui.ajustes.PantallaAjustes_mp
import com.ute.techdash.ui.hardware.DashboardHardware_mp
import com.ute.techdash.ui.hardware.PantallaMenu_mp
import com.ute.techdash.ui.hardware.gps.PantallaGPS_mp
import com.ute.techdash.ui.hardware.sensores.PantallaSensores_mp
import com.ute.techdash.ui.media.PantallaAudioMp
import com.ute.techdash.ui.media.PantallaStreamingMp
import com.ute.techdash.ui.multimedia.PantallaMultimedia_mp
import com.ute.techdash.ui.notificaciones.PantallaConfigFCM_mp
import com.ute.techdash.ui.notificaciones.PantallaNotificacionesLocales_mp
import com.ute.techdash.ui.permisos.PantallaPermisos_mp

/**
 * Grafo de navegación independiente para las pantallas _mp de gestión de eventos
 * y conferencias.
 */
@Composable
fun NavGraphMp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "dashboard_mp",
        modifier = modifier
    ) {
        composable("dashboard_mp") { PantallaDashboardMp(navController) }
        composable("gps_mp") { PantallaGPS_mp() }
        composable("sensores_mp") { PantallaSensores_mp() }
        composable("hardware_mp") { DashboardHardware_mp() }
        composable("menu_hardware_mp") { PantallaMenu_mp(navController) }
        composable("streaming_mp") { PantallaStreamingMp() }
        composable("audio_mp") { PantallaAudioMp() }
        composable("multimedia_mp") { PantallaMultimedia_mp() }
        composable("notificaciones_mp") { PantallaNotificacionesLocales_mp() }
        composable("fcm_mp") { PantallaConfigFCM_mp() }
        composable("permisos_mp") {
            PantallaPermisos_mp(onTodosConcedidos = { navController.popBackStack() })
        }
        composable("ajustes_mp") { PantallaAjustes_mp() }
    }
}
