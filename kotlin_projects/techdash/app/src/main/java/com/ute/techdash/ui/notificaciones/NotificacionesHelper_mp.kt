package com.ute.techdash.ui.notificaciones

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Helper centralizado para emitir notificaciones locales de eventos, salas,
 * acreditaciones y sincronización de agenda (versión _mp).
 */
object NotificacionesHelperMp {

    private fun puedeNotificar(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun simple(
        context: Context,
        id: Int,
        titulo: String,
        mensaje: String,
        canal: String = CanalNotificacionMp.SESIONES
    ) {
        if (!puedeNotificar(context)) return

        val notif = NotificationCompat.Builder(context, canal)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    @SuppressLint("MissingPermission")
    fun conAccion(
        context: Context,
        id: Int,
        titulo: String,
        mensaje: String,
        textoAccion: String,
        intentAccion: Intent,
        canal: String = CanalNotificacionMp.SESIONES
    ) {
        if (!puedeNotificar(context)) return

        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intentAccion,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, canal)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .addAction(android.R.drawable.ic_menu_view, textoAccion, pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    @SuppressLint("MissingPermission")
    fun expandible(
        context: Context,
        id: Int,
        titulo: String,
        resumen: String,
        textoLargo: String,
        canal: String = CanalNotificacionMp.SESIONES
    ) {
        if (!puedeNotificar(context)) return

        val notif = NotificationCompat.Builder(context, canal)
            .setSmallIcon(android.R.drawable.ic_menu_today)
            .setContentTitle(titulo)
            .setContentText(resumen)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(textoLargo)
                    .setBigContentTitle(titulo)
                    .setSummaryText(resumen)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    @SuppressLint("MissingPermission")
    fun alertaAforoSala(
        context: Context,
        id: Int,
        sala: String,
        ocupados: Int,
        aforoMaximo: Int
    ) {
        if (!puedeNotificar(context)) return

        val porcentaje = if (aforoMaximo > 0) (ocupados * 100) / aforoMaximo else 100
        val notif = NotificationCompat.Builder(context, CanalNotificacionMp.AFORO_SALAS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Alerta de aforo: $sala")
            .setContentText("$ocupados / $aforoMaximo asistentes ($porcentaje% de capacidad)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    @SuppressLint("MissingPermission")
    fun conProgresoSincronizacion(
        context: Context,
        id: Int,
        titulo: String,
        progreso: Int,
        completa: Boolean = false
    ) {
        if (!puedeNotificar(context)) return

        val notif = NotificationCompat.Builder(context, CanalNotificacionMp.AVISOS_EVENTO)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(titulo)
            .setContentText(if (completa) "Agenda y acreditaciones sincronizadas" else "$progreso% completado")
            .setProgress(100, progreso.coerceIn(0, 100), false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(!completa)
            .setAutoCancel(completa)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    @SuppressLint("MissingPermission")
    fun conBotonesAcreditacion(
        context: Context,
        id: Int,
        titulo: String,
        mensaje: String,
        sesionId: Int
    ) {
        if (!puedeNotificar(context)) return

        val intentConfirmar = Intent(context, AccionesNotificacionReceiverMp::class.java).apply {
            action = AccionesNotificacionReceiverMp.ACCION_CONFIRMAR_ACREDITACION
            putExtra(AccionesNotificacionReceiverMp.EXTRA_SESION_ID, sesionId)
            putExtra(AccionesNotificacionReceiverMp.EXTRA_NOTIF_ID, id)
        }
        val intentPosponer = Intent(context, AccionesNotificacionReceiverMp::class.java).apply {
            action = AccionesNotificacionReceiverMp.ACCION_POSPONER_AVISO
            putExtra(AccionesNotificacionReceiverMp.EXTRA_SESION_ID, sesionId)
            putExtra(AccionesNotificacionReceiverMp.EXTRA_NOTIF_ID, id)
        }

        fun pendingBroadcast(intent: Intent, reqCode: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        val notif = NotificationCompat.Builder(context, CanalNotificacionMp.ACREDITACIONES)
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .addAction(
                android.R.drawable.ic_input_add,
                "Confirmar check-in",
                pendingBroadcast(intentConfirmar, sesionId * 10)
            )
            .addAction(
                android.R.drawable.ic_menu_recent_history,
                "Posponer",
                pendingBroadcast(intentPosponer, sesionId * 10 + 1)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    fun cancelar(context: Context, id: Int) {
        NotificationManagerCompat.from(context).cancel(id)
    }

    fun cancelarTodas(context: Context) {
        NotificationManagerCompat.from(context).cancelAll()
    }
}
