package com.ute.techdash_mp.notificaciones

import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.firebase.messaging.FirebaseMessaging
import com.ute.techdash_mp.utils.PreferenciasRepository
import kotlinx.coroutines.tasks.await

class TokenFcmRepository(
    private val preferencias: PreferenciasRepository  // DataStore de página 19
) {
    private val tokenKey = stringPreferencesKey("fcm_token")

    // Obtener token actual
    suspend fun obtenerToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            null
        }
    }


    suspend fun suscribirA(topic: String) {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            println("Suscrito al topic: $topic")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun desuscribirDe(topic: String) {
        try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}