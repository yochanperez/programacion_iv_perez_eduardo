package com.ute.techdash.ui.notificaciones

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

/**
 * Repositorio para gestionar el token FCM del dispositivo y las suscripciones
 * a topics de tracks, salas y alertas del congreso (versión _mp).
 */
class TokenFcmRepositoryMp {

    suspend fun obtenerToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun suscribirA(topic: String): Boolean {
        return try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            println("Suscrito al topic del evento: $topic")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun desuscribirDe(topic: String): Boolean {
        return try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
            println("Desuscrito del topic del evento: $topic")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
