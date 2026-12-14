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

object NotificacionesHelper {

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

    // Notificación simple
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

    // Notificación con acción y deep link a una pantalla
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

    // Notificación expandible con texto largo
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

    // Notificación con barra de progreso
    @SuppressLint("MissingPermission")
    fun conProgreso(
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
            .setContentText(if (completa) "Completado" else "$progreso%")
            .setProgress(100, progreso.coerceIn(0, 100), false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(!completa)
            .setAutoCancel(completa)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    // Notificación con botones de acción (sin abrir la app)
    @SuppressLint("MissingPermission")
    fun conBotones(
        context: Context,
        id: Int,
        titulo: String,
        mensaje: String,
        tareaId: Int
    ) {
        if (!puedeNotificar(context)) return

        val intentCompletar = Intent(context, AccionesNotificacionReceiverMp::class.java).apply {
            action = AccionesNotificacionReceiverMp.ACCION_CONFIRMAR_ACREDITACION
            putExtra(AccionesNotificacionReceiverMp.EXTRA_SESION_ID, tareaId)
            putExtra(AccionesNotificacionReceiverMp.EXTRA_NOTIF_ID, id)
        }
        val intentEliminar = Intent(context, AccionesNotificacionReceiverMp::class.java).apply {
            action = AccionesNotificacionReceiverMp.ACCION_POSPONER_AVISO
            putExtra(AccionesNotificacionReceiverMp.EXTRA_SESION_ID, tareaId)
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
                "Completar",
                pendingBroadcast(intentCompletar, tareaId * 10)
            )
            .addAction(
                android.R.drawable.ic_delete,
                "Eliminar",
                pendingBroadcast(intentEliminar, tareaId * 10 + 1)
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