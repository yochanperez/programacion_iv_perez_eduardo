package com.ute.techdash.ui.notificaciones

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver que procesa las acciones rápidas de acreditación y
 * recordatorios de sesiones desde la barra de notificaciones (versión _mp).
 */
class AccionesNotificacionReceiverMp : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val sesionId = intent.getIntExtra(EXTRA_SESION_ID, -1)
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)

        when (intent.action) {
            ACCION_CONFIRMAR_ACREDITACION -> {
                println("Check-in confirmado para la sesión $sesionId desde notificación")
                if (notifId != -1) {
                    NotificacionesHelperMp.cancelar(context, notifId)
                }
            }
            ACCION_POSPONER_AVISO -> {
                println("Aviso pospuesto 10 min para la sesión $sesionId desde notificación")
                if (notifId != -1) {
                    NotificacionesHelperMp.cancelar(context, notifId)
                }
            }
        }
    }

    companion object {
        const val ACCION_CONFIRMAR_ACREDITACION = "CONFIRMAR_ACREDITACION_MP"
        const val ACCION_POSPONER_AVISO = "POSPONER_AVISO_MP"
        const val EXTRA_SESION_ID = "sesion_id_mp"
        const val EXTRA_NOTIF_ID = "notif_id_mp"
    }
}
