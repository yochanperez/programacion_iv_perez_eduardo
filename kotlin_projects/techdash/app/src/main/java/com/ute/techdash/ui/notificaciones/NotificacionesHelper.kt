// 📁 Nuevo archivo → notificaciones/NotificacionesHelper.kt
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificacionesHelper {

    // Notificación simple
    fun simple(
        context:  Context,
        id:       Int,
        titulo:   String,
        mensaje:  String,
        canal:    String = CanalNotificacion.GENERAL
    ) {
        val notif = NotificationCompat.Builder(context, canal)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)   // desaparece al tocarla
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    // Notificación con acción y deep link a una pantalla
    fun conAccion(
        context:       Context,
        id:            Int,
        titulo:        String,
        mensaje:       String,
        textoAccion:   String,
        intentAccion:  Intent
    ) {
        val pendingIntent = PendingIntent.getActivity(
            context, id, intentAccion,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CanalNotificacion.GENERAL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .addAction(R.drawable.ic_check, textoAccion, pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    // Notificación expandible con texto largo
    fun expandible(
        context:   Context,
        id:        Int,
        titulo:    String,
        resumen:   String,
        textoLargo: String
    ) {
        val notif = NotificationCompat.Builder(context, CanalNotificacion.GENERAL)
            .setSmallIcon(R.drawable.ic_notification)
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
    fun conProgreso(
        context:    Context,
        id:         Int,
        titulo:     String,
        progreso:   Int,    // 0..100
        completa:   Boolean = false
    ) {
        val notif = NotificationCompat.Builder(context, CanalNotificacion.DESCARGAS)
            .setSmallIcon(R.drawable.ic_download)
            .setContentTitle(titulo)
            .setContentText(if (completa) "Completado" else "$progreso%")
            .setProgress(100, progreso, false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(!completa)        // no deslizable hasta completar
            .setAutoCancel(completa)
            .build()

        NotificationManagerCompat.from(context).notify(id, notif)
    }

    // Notificación con botones de acción (sin abrir la app)
    fun conBotones(
        context:  Context,
        id:       Int,
        titulo:   String,
        mensaje:  String,
        tareaId:  Int
    ) {
        val intentCompletar = Intent(context, AccionesNotificacionReceiver::class.java).apply {
            action = "COMPLETAR_TAREA"
            putExtra("tarea_id", tareaId)
            putExtra("notif_id", id)
        }
        val intentEliminar  = Intent(context, AccionesNotificacionReceiver::class.java).apply {
            action = "ELIMINAR_TAREA"
            putExtra("tarea_id", tareaId)
            putExtra("notif_id", id)
        }

        fun pendingBroadcast(intent: Intent, reqCode: Int) =
            PendingIntent.getBroadcast(
                context, reqCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        val notif = NotificationCompat.Builder(context, CanalNotificacion.RECORDATORIOS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .addAction(R.drawable.ic_check,  "Completar",
                pendingBroadcast(intentCompletar, tareaId * 10))
            .addAction(R.drawable.ic_delete, "Eliminar",
                pendingBroadcast(intentEliminar, tareaId * 10 + 1))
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