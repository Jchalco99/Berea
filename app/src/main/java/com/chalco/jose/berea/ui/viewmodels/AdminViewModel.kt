package com.chalco.jose.berea.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chalco.jose.berea.data.AdminRepository
import com.chalco.jose.berea.data.AppConfigRepository
import com.chalco.jose.berea.data.local.Pregunta
import com.chalco.jose.berea.data.model.Sugerencia
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AdminViewModel(
    private val adminRepository: AdminRepository,
    private val appConfigRepository: AppConfigRepository
) : ViewModel() {

    var sugerenciasPendientes by mutableStateOf<List<Sugerencia>>(emptyList())
        private set

    var volumenSeleccionadoId by mutableIntStateOf(1)
        private set

    var versionVolumenActual by mutableIntStateOf(1)
        private set

    var preguntasVolumen by mutableStateOf<List<Pregunta>>(emptyList())
        private set

    var cargandoPreguntas by mutableStateOf(false)
        private set

    var busquedaPregunta by mutableStateOf("")
        private set

    var preguntaEnEdicion by mutableStateOf<Pregunta?>(null)
        private set

    var sugerenciaAsociada by mutableStateOf<Sugerencia?>(null)
        private set

    var guardando by mutableStateOf(false)
        private set

    var mensajeFeedback by mutableStateOf<String?>(null)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    private var sugerenciasJob: Job? = null

    fun iniciarObservacionAdmin(esAdmin: Boolean) {
        if (!esAdmin) {
            sugerenciasJob?.cancel()
            sugerenciasPendientes = emptyList()
            return
        }
        if (sugerenciasJob?.isActive == true) return
        sugerenciasJob = viewModelScope.launch {
            adminRepository.observarSugerenciasPendientes().collectLatest { lista ->
                sugerenciasPendientes = lista
            }
        }
    }

    fun alternarPistaBiblica(habilitada: Boolean) {
        mensajeError = null
        viewModelScope.launch {
            try {
                appConfigRepository.actualizarPistaBiblica(habilitada)
                mensajeFeedback = if (habilitada) {
                    "Pista bíblica activada para todos los usuarios."
                } else {
                    "Pista bíblica desactivada."
                }
            } catch (e: Exception) {
                mensajeError = e.localizedMessage ?: "No se pudo actualizar la configuración."
            }
        }
    }

    fun cargarPreguntasVolumen(volumenId: Int = volumenSeleccionadoId) {
        volumenSeleccionadoId = volumenId
        cargandoPreguntas = true
        mensajeError = null
        viewModelScope.launch {
            try {
                val (version, preguntas) = adminRepository.obtenerPreguntasRemotasDeVolumen(volumenId)
                versionVolumenActual = version
                preguntasVolumen = preguntas.sortedWith(
                    compareBy<Pregunta> { it.numeroTarjeta }.thenBy { it.remoteId }
                )
            } catch (e: Exception) {
                mensajeError = e.localizedMessage ?: "No se pudieron cargar las preguntas del volumen."
            } finally {
                cargandoPreguntas = false
            }
        }
    }

    fun actualizarBusqueda(texto: String) {
        busquedaPregunta = texto
    }

    fun seleccionarPregunta(pregunta: Pregunta?) {
        preguntaEnEdicion = pregunta
        if (pregunta == null) {
            sugerenciaAsociada = null
        }
    }

    fun abrirSugerenciaEnEditor(sugerencia: Sugerencia, alAbrirTabEditar: () -> Unit) {
        sugerenciaAsociada = sugerencia
        volumenSeleccionadoId = sugerencia.volumenId
        mensajeError = null
        alAbrirTabEditar()
        viewModelScope.launch {
            cargandoPreguntas = true
            try {
                val (version, preguntas) = adminRepository.obtenerPreguntasRemotasDeVolumen(sugerencia.volumenId)
                versionVolumenActual = version
                preguntasVolumen = preguntas.sortedWith(
                    compareBy<Pregunta> { it.numeroTarjeta }.thenBy { it.remoteId }
                )
                val encontrada = preguntas.firstOrNull { it.remoteId == sugerencia.remoteId }
                if (encontrada != null) {
                    val preeditada = when (sugerencia.tipo) {
                        "correccion_respuesta" -> encontrada.copy(respuestaCorrecta = sugerencia.propuesta)
                        "correccion_explicacion" -> encontrada.copy(explicacionAdicional = sugerencia.propuesta)
                        "correccion_pregunta" -> encontrada.copy(textoPregunta = sugerencia.propuesta)
                        else -> encontrada
                    }
                    preguntaEnEdicion = preeditada
                } else {
                    mensajeError = "No se encontró la pregunta '${sugerencia.remoteId}'."
                }
            } catch (e: Exception) {
                mensajeError = e.localizedMessage ?: "No se pudo cargar la pregunta sugerida."
            } finally {
                cargandoPreguntas = false
            }
        }
    }

    fun guardarEdicionPregunta(
        preguntaEditada: Pregunta,
        adminUid: String,
        onExito: (() -> Unit)? = null
    ) {
        if (guardando) return
        if (preguntaEditada.textoPregunta.isBlank() || preguntaEditada.respuestaCorrecta.isBlank()) {
            mensajeError = "La pregunta y la respuesta correcta son obligatorias."
            return
        }
        guardando = true
        mensajeError = null
        mensajeFeedback = null
        viewModelScope.launch {
            try {
                val nuevaVersion = adminRepository.guardarEdicionPreguntaYSubirVersion(
                    volumenId = preguntaEditada.volumen,
                    preguntaEditada = preguntaEditada,
                    sugerenciaIdAAprobar = sugerenciaAsociada?.id,
                    adminUid = adminUid
                )
                versionVolumenActual = nuevaVersion
                preguntasVolumen = preguntasVolumen.map {
                    if (it.remoteId == preguntaEditada.remoteId) preguntaEditada else it
                }
                preguntaEnEdicion = null
                sugerenciaAsociada = null
                mensajeFeedback = "Pregunta actualizada y publicada en v$nuevaVersion."
                onExito?.invoke()
            } catch (e: Exception) {
                mensajeError = e.localizedMessage ?: "No se pudo guardar la edición."
            } finally {
                guardando = false
            }
        }
    }

    fun aprobarSugerenciaDirecta(sugerencia: Sugerencia, adminUid: String) {
        if (guardando) return
        guardando = true
        mensajeError = null
        mensajeFeedback = null
        viewModelScope.launch {
            try {
                val (_, preguntas) = adminRepository.obtenerPreguntasRemotasDeVolumen(sugerencia.volumenId)
                val objetivo = preguntas.firstOrNull { it.remoteId == sugerencia.remoteId }
                if (objetivo == null) {
                    adminRepository.actualizarEstadoSugerencia(sugerencia.id, "aprobada", adminUid)
                    mensajeFeedback = "Sugerencia marcada como aprobada."
                } else {
                    val editada = when (sugerencia.tipo) {
                        "correccion_respuesta" -> objetivo.copy(respuestaCorrecta = sugerencia.propuesta)
                        "correccion_pregunta" -> objetivo.copy(textoPregunta = sugerencia.propuesta)
                        else -> objetivo.copy(explicacionAdicional = sugerencia.propuesta)
                    }
                    val nuevaVersion = adminRepository.guardarEdicionPreguntaYSubirVersion(
                        volumenId = sugerencia.volumenId,
                        preguntaEditada = editada,
                        sugerenciaIdAAprobar = sugerencia.id,
                        adminUid = adminUid
                    )
                    versionVolumenActual = nuevaVersion
                    mensajeFeedback = "Sugerencia aprobada y publicada en v$nuevaVersion."
                }
            } catch (e: Exception) {
                mensajeError = e.localizedMessage ?: "Error al aprobar la sugerencia."
            } finally {
                guardando = false
            }
        }
    }

    fun descartarSugerencia(sugerenciaId: String, adminUid: String) {
        mensajeError = null
        viewModelScope.launch {
            try {
                adminRepository.actualizarEstadoSugerencia(sugerenciaId, "descartada", adminUid)
                mensajeFeedback = "Sugerencia descartada."
            } catch (e: Exception) {
                mensajeError = e.localizedMessage ?: "No se pudo descartar la sugerencia."
            }
        }
    }

    fun enviarSugerenciaUsuario(
        sugerencia: Sugerencia,
        onExito: () -> Unit
    ) {
        if (sugerencia.propuesta.isBlank()) {
            mensajeError = "Escribe tu propuesta o comentario antes de enviar."
            return
        }
        guardando = true
        mensajeError = null
        mensajeFeedback = null
        viewModelScope.launch {
            try {
                adminRepository.enviarSugerencia(sugerencia)
                mensajeFeedback = "¡Gracias! Tu sugerencia fue enviada para revisión."
                onExito()
            } catch (e: Exception) {
                mensajeError = e.localizedMessage ?: "No se pudo enviar la sugerencia."
            } finally {
                guardando = false
            }
        }
    }

    fun limpiarMensajes() {
        mensajeFeedback = null
        mensajeError = null
    }
}
