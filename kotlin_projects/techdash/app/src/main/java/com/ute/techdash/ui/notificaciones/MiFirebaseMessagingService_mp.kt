package com.ute.techdash.ui.notificaciones

import android.app.ActivityManager
import android.content.Intent
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ute.techdash.MainActivity

/**
 * Servicio FCM para recibir avisos push en tiempo real sobre cambios de sala,
 * horarios de ponencias y alertas de aforo del congreso (versión _mp).
 */
class MiFirebaseMessagingServiceMp : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val titulo = message.notification?.title
            ?: message.data["titulo"]
            ?: "Aviso del Congreso"
        val cuerpo = message.notification?.body
            ?: message.data["cuerpo"]
            ?: ""
        val sala = message.data["sala"]
        val destino = message.data["destino"]

        val mensajeFinal = if (!sala.isNullOrBlank()) "[$sala] $cuerpo" else cuerpo

        if (isAppEnPrimerPlano()) {
            mostrarNotificacionLocal(titulo, mensajeFinal, destino)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        println("Nuevo token FCM (evento _mp): $token")
    }

    private fun mostrarNotificacionLocal(
        titulo: String,
        cuerpo: String,
        destino: String?
    ) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            destino?.let { putExtra("destino", it) }
        }
        NotificacionesHelperMp.conAccion(
            context = this,
            id = System.currentTimeMillis().toInt(),
            titulo = titulo,
            mensaje = cuerpo,
            textoAccion = "Ver agenda",
            intentAccion = intent,
            canal = CanalNotificacionMp.SESIONES
        )
    }

    private fun isAppEnPrimerPlano(): Boolean {
        val activityManager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val appProcesses = activityManager.runningAppProcesses ?: return false
        return appProcesses.any {
            it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
                it.processName == packageName
        }
    }
}
