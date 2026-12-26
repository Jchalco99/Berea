package com.chalco.jose.berea.data

import com.chalco.jose.berea.data.model.AppConfig
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class AppConfigRepository(
    private val firestore: FirebaseFirestore
) {
    private val docConfig = firestore.collection("config").document("app")

    fun observarConfig(): Flow<AppConfig> = callbackFlow {
        val registration = docConfig.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(AppConfig(pistaBiblicaHabilitada = true))
                return@addSnapshotListener
            }
            val pista = snapshot?.getBoolean("pistaBiblicaHabilitada") ?: true
            trySend(AppConfig(pistaBiblicaHabilitada = pista))
        }
        awaitClose { registration.remove() }
    }

    suspend fun actualizarPistaBiblica(habilitada: Boolean) = withContext(Dispatchers.IO) {
        docConfig.set(
            mapOf("pistaBiblicaHabilitada" to habilitada),
            SetOptions.merge()
        ).awaitResult()
    }
}
