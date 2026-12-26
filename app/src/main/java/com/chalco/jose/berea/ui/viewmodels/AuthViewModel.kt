package com.chalco.jose.berea.ui.viewmodels

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chalco.jose.berea.data.AppConfigRepository
import com.chalco.jose.berea.data.AuthRepository
import com.chalco.jose.berea.data.model.AppConfig
import com.chalco.jose.berea.data.model.UsuarioPerfil
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface EstadoAuth {
    data object Cargando : EstadoAuth
    data object NoAutenticado : EstadoAuth
    data class Autenticado(val perfil: UsuarioPerfil) : EstadoAuth
}

class AuthViewModel(
    context: Context,
    private val authRepository: AuthRepository,
    private val appConfigRepository: AppConfigRepository
) : ViewModel() {

    private val prefs = context.getSharedPreferences("berea_prefs", Context.MODE_PRIVATE)

    var estadoAuth by mutableStateOf<EstadoAuth>(EstadoAuth.Cargando)
        private set

    var appConfig by mutableStateOf(AppConfig(pistaBiblicaHabilitada = true))
        private set

    var temaOscuro by mutableStateOf(prefs.getBoolean(KEY_TEMA_OSCURO, false))
        private set

    var cargandoAccion by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var mensajeInfo by mutableStateOf<String?>(null)
        private set

    private var perfilObserverJob: Job? = null

    init {
        observarSesion()
        observarConfig()
    }

    private fun observarSesion() {
        viewModelScope.launch {
            authRepository.estadoUsuarioAuth().collectLatest { firebaseUser ->
                perfilObserverJob?.cancel()
                if (firebaseUser == null) {
                    estadoAuth = EstadoAuth.NoAutenticado
                } else {
                    if (estadoAuth !is EstadoAuth.Autenticado) {
                        estadoAuth = EstadoAuth.Cargando
                    }
                    try {
                        val perfil = authRepository.obtenerOCrearPerfil(firebaseUser)
                        estadoAuth = EstadoAuth.Autenticado(perfil)
                        perfilObserverJob = launch {
                            authRepository.observarPerfil(firebaseUser.uid).collectLatest { actualizado ->
                                if (actualizado != null) {
                                    estadoAuth = EstadoAuth.Autenticado(actualizado)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // Fallback offline con datos básicos de FirebaseAuth si Firestore no responde
                        val perfilOffline = UsuarioPerfil(
                            uid = firebaseUser.uid,
                            nombre = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                                ?: firebaseUser.email?.substringBefore("@")
                                ?: "Estudiante de Berea",
                            correo = firebaseUser.email.orEmpty(),
                            rol = "usuario",
                            avatar = "bereano.webp"
                        )
                        estadoAuth = EstadoAuth.Autenticado(perfilOffline)
                    }
                }
            }
        }
    }

    private fun observarConfig() {
        viewModelScope.launch {
            appConfigRepository.observarConfig().collectLatest { config ->
                appConfig = config
            }
        }
    }

    fun iniciarSesionCorreo(correo: String, clave: String) {
        if (correo.isBlank() || clave.isBlank()) {
            mensajeError = "Ingresa tu correo y contraseña."
            return
        }
        ejecutarAccion {
            val perfil = authRepository.iniciarSesionCorreo(correo, clave)
            estadoAuth = EstadoAuth.Autenticado(perfil)
        }
    }

    fun registrarCorreo(nombre: String, correo: String, clave: String, avatar: String) {
        if (nombre.isBlank()) {
            mensajeError = "Ingresa tu nombre para crear tu cuenta."
            return
        }
        if (correo.isBlank()) {
            mensajeError = "Ingresa tu correo electrónico."
            return
        }
        if (clave.length < 6) {
            mensajeError = "La contraseña debe tener al menos 6 caracteres."
            return
        }
        ejecutarAccion {
            val perfil = authRepository.registrarConCorreo(nombre, correo, clave, avatar)
            estadoAuth = EstadoAuth.Autenticado(perfil)
        }
    }

    fun iniciarSesionGoogle(idToken: String) {
        ejecutarAccion {
            val perfil = authRepository.iniciarSesionConGoogle(idToken)
            estadoAuth = EstadoAuth.Autenticado(perfil)
        }
    }

    fun recuperarClave(correo: String) {
        if (correo.isBlank()) {
            mensajeError = "Ingresa el correo electrónico de tu cuenta."
            return
        }
        ejecutarAccion {
            authRepository.enviarRecuperacionClave(correo)
            mensajeInfo = "Te enviamos un enlace a ${correo.trim()} para restablecer tu contraseña."
        }
    }

    fun mostrarErrorExterno(mensaje: String) {
        mensajeError = mensaje
        mensajeInfo = null
    }

    fun actualizarAvatar(avatar: String) {
        val actual = (estadoAuth as? EstadoAuth.Autenticado)?.perfil ?: return
        if (actual.avatar == avatar) return
        estadoAuth = EstadoAuth.Autenticado(actual.copy(avatar = avatar))
        viewModelScope.launch {
            runCatching {
                authRepository.actualizarAvatar(actual.uid, avatar)
            }.onFailure {
                mensajeError = "No se pudo guardar el avatar en la nube."
                estadoAuth = EstadoAuth.Autenticado(actual)
            }
        }
    }

    fun alternarTemaOscuro(activar: Boolean) {
        temaOscuro = activar
        prefs.edit().putBoolean(KEY_TEMA_OSCURO, activar).apply()
    }

    fun cerrarSesion() {
        perfilObserverJob?.cancel()
        authRepository.cerrarSesion()
        estadoAuth = EstadoAuth.NoAutenticado
        limpiarMensajes()
    }

    fun limpiarMensajes() {
        mensajeError = null
        mensajeInfo = null
    }

    private fun ejecutarAccion(bloque: suspend () -> Unit) {
        if (cargandoAccion) return
        cargandoAccion = true
        limpiarMensajes()
        viewModelScope.launch {
            try {
                bloque()
            } catch (e: Exception) {
                mensajeError = e.message ?: "Ocurrió un error inesperado."
            } finally {
                cargandoAccion = false
            }
        }
    }

    companion object {
        private const val KEY_TEMA_OSCURO = "tema_oscuro_calido"
    }
}
