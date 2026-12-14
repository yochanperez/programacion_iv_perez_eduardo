package com.ute.techdash.ui.notificaciones

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.os.Build

/**
 * Identificadores de canales de notificación para gestión de eventos y conferencias (versión _mp).
 */
object CanalNotificacionMp {
    const val SESIONES       = "canal_sesiones_mp"
    const val AFORO_SALAS    = "canal_aforo_salas_mp"
    const val ACREDITACIONES = "canal_acreditaciones_mp"
    const val AVISOS_EVENTO  = "canal_avisos_evento_mp"
}

/**
 * Crea y registra los canales de notificación del congreso en Android 8.0+ (API 26+).
 */
fun crearCanalesNotificacionMp(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

    val manager = context.getSystemService(
        Context.NOTIFICATION_SERVICE
    ) as NotificationManager

    val canales = listOf(
        NotificationChannel(
            CanalNotificacionMp.SESIONES,
            "Sesiones y Ponencias",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Recordatorios de inicio de ponencias y cambios de horario"
        },

        NotificationChannel(
            CanalNotificacionMp.AFORO_SALAS,
            "Alertas de Aforo de Salas",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos cuando una sala supera el umbral de ocupación o cierra acceso"
            enableLights(true)
            lightColor = Color.RED
            enableVibration(true)
        },

        NotificationChannel(
            CanalNotificacionMp.ACREDITACIONES,
            "Acreditaciones y Check-in",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Confirmaciones de acreditación de asistentes y sincronización de pases"
            enableVibration(true)
        },

        NotificationChannel(
            CanalNotificacionMp.AVISOS_EVENTO,
            "Avisos Urgentes del Congreso",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Progreso de sincronización de agenda, listados y avisos operativos"
        }
    )

    canales.forEach { manager.createNotificationChannel(it) }
}
