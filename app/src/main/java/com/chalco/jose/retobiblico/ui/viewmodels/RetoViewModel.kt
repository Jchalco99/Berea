package com.chalco.jose.retobiblico.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chalco.jose.retobiblico.data.local.Pregunta
import com.chalco.jose.retobiblico.data.local.PreguntaDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RetoViewModel(private val dao: PreguntaDao) : ViewModel() {

    // Indica si ya nos quedamos sin tarjetas
    var juegoTerminado by mutableStateOf(false)
        private set

    // Memoria de tarjetas que ya salieron en esta partida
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

    fun iniciarJuego(volumen: Int) {
        if (volumen != volumenActual) {
            tarjetasJugadas.clear()
        }
        volumenActual = volumen
        juegoTerminado = false

        viewModelScope.launch(Dispatchers.IO) {
            val todasLasPreguntas = dao.obtenerPreguntasPorVolumen(volumen)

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
