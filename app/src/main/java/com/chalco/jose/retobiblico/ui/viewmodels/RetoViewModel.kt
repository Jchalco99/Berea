package com.chalco.jose.retobiblico.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chalco.jose.retobiblico.data.PreguntaRepository
import com.chalco.jose.retobiblico.data.VolumenCatalogo
import com.chalco.jose.retobiblico.data.local.Pregunta
import kotlinx.coroutines.launch

class RetoViewModel(private val repository: PreguntaRepository) : ViewModel() {

    // Estado del catálogo y descargas
    var catalogoVolumenes by mutableStateOf<List<VolumenCatalogo>>(emptyList())
        private set

    var cargandoCatalogo by mutableStateOf(false)
        private set

    var volumenDescargandoId by mutableStateOf<Int?>(null)
        private set

    var sinConexion by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    // Estado de la partida
    var juegoTerminado by mutableStateOf(false)
        private set

    private val tarjetasJugadas = mutableSetOf<Int>()
    private var volumenActual = 1

    var preguntasDeLaTarjeta by mutableStateOf<List<Pregunta>>(emptyList())
        private set

    var indicePreguntaActual by mutableIntStateOf(0)
        private set

    var preguntaActual by mutableStateOf<Pregunta?>(null)
        private set

    var respuestaRevelada by mutableStateOf(false)
        private set

    fun cargarCatalogo() {
        if (cargandoCatalogo) return
        cargandoCatalogo = true
        mensajeError = null

        viewModelScope.launch {
            try {
                val resultado = repository.obtenerCatalogoVolumenes()
                catalogoVolumenes = resultado.volumenes
                sinConexion = resultado.sinConexion
            } catch (e: Exception) {
                mensajeError = e.localizedMessage ?: "No se pudo cargar el catálogo."
            } finally {
                cargandoCatalogo = false
            }
        }
    }

    fun descargarVolumen(volumenId: Int) {
        if (volumenDescargandoId != null) return
        val titulo = catalogoVolumenes.firstOrNull { it.volumenId == volumenId }?.titulo
        volumenDescargandoId = volumenId
        mensajeError = null

        viewModelScope.launch {
            try {
                repository.descargarVolumen(volumenId, tituloFallback = titulo)
                val resultado = repository.obtenerCatalogoVolumenes()
                catalogoVolumenes = resultado.volumenes
                sinConexion = resultado.sinConexion
            } catch (e: Exception) {
                mensajeError = "Error al descargar el Volumen $volumenId. Verifica tu conexión."
            } finally {
                volumenDescargandoId = null
            }
        }
    }

    fun limpiarError() {
        mensajeError = null
    }

    fun iniciarJuego(volumen: Int) {
        if (volumen != volumenActual) {
            tarjetasJugadas.clear()
        }
        volumenActual = volumen
        juegoTerminado = false

        viewModelScope.launch {
            val todasLasPreguntas = repository.obtenerPreguntasLocales(volumen)

            if (todasLasPreguntas.isEmpty()) {
                preguntasDeLaTarjeta = emptyList()
                indicePreguntaActual = 0
                preguntaActual = null
                respuestaRevelada = false
                return@launch
            }

            val preguntasAgrupadasPorTarjeta = todasLasPreguntas.groupBy { it.numeroTarjeta }
            val tarjetasDisponibles = preguntasAgrupadasPorTarjeta.keys.filter { it !in tarjetasJugadas }

            if (tarjetasDisponibles.isEmpty()) {
                juegoTerminado = true
            } else {
                val numeroDeTarjetaElegida = tarjetasDisponibles.random()
                tarjetasJugadas.add(numeroDeTarjetaElegida)

                preguntasDeLaTarjeta = preguntasAgrupadasPorTarjeta[numeroDeTarjetaElegida] ?: emptyList()
                cargarPreguntaPorIndice(0)
            }
        }
    }

    fun revelarRespuesta() {
        respuestaRevelada = true
    }

    fun avanzarSiguientePregunta() {
        val siguienteIndice = indicePreguntaActual + 1

        if (siguienteIndice < preguntasDeLaTarjeta.size) {
            cargarPreguntaPorIndice(siguienteIndice)
        } else {
            iniciarJuego(volumenActual)
        }
    }

    fun reiniciarJuego() {
        tarjetasJugadas.clear()
        juegoTerminado = false
        respuestaRevelada = false
        iniciarJuego(volumenActual)
    }

    private fun cargarPreguntaPorIndice(indice: Int) {
        indicePreguntaActual = indice
        preguntaActual = preguntasDeLaTarjeta[indice]
        respuestaRevelada = false
    }
}
