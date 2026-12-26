package com.chalco.jose.berea.data

import com.chalco.jose.berea.data.model.UsuarioPerfil
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class AuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val coleccionUsuarios = firestore.collection("usuarios")

    fun usuarioActualFirebase(): FirebaseUser? = auth.currentUser

    fun estadoUsuarioAuth(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun observarPerfil(uid: String): Flow<UsuarioPerfil?> = callbackFlow {
        val registration = coleccionUsuarios.document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    trySend(snapshot.aUsuarioPerfil())
                }
            }
        awaitClose { registration.remove() }
    }

    suspend fun iniciarSesionCorreo(correo: String, clave: String): UsuarioPerfil =
        withContext(Dispatchers.IO) {
            try {
                val result = auth.signInWithEmailAndPassword(correo.trim(), clave).awaitResult()
                val user = result.user ?: throw IllegalStateException("No se pudo iniciar sesión.")
                obtenerOCrearPerfil(user, nombreFallback = user.displayName, avatarFallback = "bereano.webp")
            } catch (e: Exception) {
                throw IllegalStateException(mapearErrorAuth(e), e)
            }
        }

    suspend fun registrarConCorreo(
        nombre: String,
        correo: String,
        clave: String,
        avatar: String
    ): UsuarioPerfil = withContext(Dispatchers.IO) {
        try {
            val nombreLimpio = nombre.trim()
            val result = auth.createUserWithEmailAndPassword(correo.trim(), clave).awaitResult()
            val user = result.user ?: throw IllegalStateException("No se pudo crear la cuenta.")

            if (nombreLimpio.isNotBlank()) {
                runCatching {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(nombreLimpio)
                        .build()
                    user.updateProfile(profileUpdates).awaitResult()
                }
            }

            obtenerOCrearPerfil(
                user = user,
                nombreFallback = nombreLimpio,
                avatarFallback = avatar.ifBlank { "bereano.webp" }
            )
        } catch (e: Exception) {
            throw IllegalStateException(mapearErrorAuth(e), e)
        }
    }

    suspend fun iniciarSesionConGoogle(idToken: String): UsuarioPerfil =
        withContext(Dispatchers.IO) {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).awaitResult()
                val user = result.user ?: throw IllegalStateException("No se pudo autenticar con Google.")
                obtenerOCrearPerfil(
                    user = user,
                    nombreFallback = user.displayName,
                    avatarFallback = "bereano.webp"
                )
            } catch (e: Exception) {
                throw IllegalStateException(mapearErrorAuth(e), e)
            }
        }

    suspend fun enviarRecuperacionClave(correo: String) = withContext(Dispatchers.IO) {
        try {
            auth.sendPasswordResetEmail(correo.trim()).awaitResult()
        } catch (e: Exception) {
            throw IllegalStateException(mapearErrorAuth(e), e)
        }
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    suspend fun obtenerOCrearPerfil(
        user: FirebaseUser,
        nombreFallback: String? = null,
        avatarFallback: String = "bereano.webp"
    ): UsuarioPerfil = withContext(Dispatchers.IO) {
        val docRef = coleccionUsuarios.document(user.uid)
        val snapshot = docRef.get().awaitResult()
        if (snapshot.exists()) {
            return@withContext snapshot.aUsuarioPerfil()
        }

        val nombre = nombreFallback?.takeIf { it.isNotBlank() }
            ?: user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
            ?: "Estudiante de Berea"

        val avatarValido = if (avatarFallback == "bereana.webp") "bereana.webp" else "bereano.webp"
        val nuevoPerfil = UsuarioPerfil(
            uid = user.uid,
            nombre = nombre.take(100),
            correo = user.email.orEmpty().take(150),
            rol = "usuario",
            avatar = avatarValido,
            estrellas = 0,
            puntaje = 0,
            racha = 0,
            progresoVolumenes = emptyMap()
        )

        docRef.set(
            mapOf(
                "uid" to nuevoPerfil.uid,
                "nombre" to nuevoPerfil.nombre,
                "correo" to nuevoPerfil.correo,
                "rol" to nuevoPerfil.rol,
                "avatar" to nuevoPerfil.avatar,
                "estrellas" to nuevoPerfil.estrellas,
                "puntaje" to nuevoPerfil.puntaje,
                "racha" to nuevoPerfil.racha,
                "progresoVolumenes" to nuevoPerfil.progresoVolumenes
            )
        ).awaitResult()

        nuevoPerfil
    }

    suspend fun actualizarAvatar(uid: String, avatar: String) = withContext(Dispatchers.IO) {
        val avatarValido = if (avatar == "bereana.webp") "bereana.webp" else "bereano.webp"
        coleccionUsuarios.document(uid)
            .update("avatar", avatarValido)
            .awaitResult()
    }

    private fun DocumentSnapshot.aUsuarioPerfil(): UsuarioPerfil {
        @Suppress("UNCHECKED_CAST")
        val progresoRaw = get("progresoVolumenes") as? Map<String, Any?> ?: emptyMap()
        val progreso = progresoRaw.mapValues { (_, v) -> (v as? Number)?.toInt() ?: 0 }

        return UsuarioPerfil(
            uid = getString("uid") ?: id,
            nombre = getString("nombre").orEmpty().ifBlank { "Estudiante de Berea" },
            correo = getString("correo").orEmpty(),
            rol = getString("rol") ?: "usuario",
            avatar = getString("avatar")?.takeIf { it.isNotBlank() } ?: "bereano.webp",
            estrellas = getLong("estrellas")?.toInt() ?: 0,
            puntaje = getLong("puntaje")?.toInt() ?: 0,
            racha = getLong("racha")?.toInt() ?: 0,
            progresoVolumenes = progreso
        )
    }

    private fun mapearErrorAuth(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres."
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos. Verifica tus datos."
        is FirebaseAuthInvalidUserException -> "No encontramos una cuenta con ese correo."
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta registrada con ese correo."
        is FirebaseNetworkException -> "Sin conexión a internet. Verifica tu red e intenta de nuevo."
        is FirebaseAuthException -> when (e.errorCode) {
            "ERROR_INVALID_EMAIL" -> "El formato del correo electrónico no es válido."
            "ERROR_TOO_MANY_REQUESTS" -> "Demasiados intentos. Espera un momento antes de reintentar."
            "ERROR_OPERATION_NOT_ALLOWED" -> "Este método de acceso aún no está habilitado en Firebase."
            else -> if (
                e.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true ||
                e.localizedMessage?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true
            ) {
                "Firebase Authentication aún no está habilitado en Firebase Console."
            } else {
                e.localizedMessage ?: "No se pudo completar la autenticación."
            }
        }
        else -> if (
            e.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true ||
            e.localizedMessage?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true
        ) {
            "Firebase Authentication aún no está habilitado en Firebase Console."
        } else {
            e.localizedMessage ?: "Ocurrió un error al autenticar."
        }
    }
}
