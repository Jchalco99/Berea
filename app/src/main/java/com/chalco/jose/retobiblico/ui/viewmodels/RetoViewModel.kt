package com.chalco.jose.retobiblico.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chalco.jose.retobiblico.data.PreguntasPDF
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

    var opcionesMezcladas by mutableStateOf<List<String>>(emptyList())
        private set

    fun inicializarBaseDeDatos() {
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.obtenerTodasLasPreguntas().isEmpty()) {
                dao.insertarPreguntas(PreguntasPDF.listaVolumen1)
            }
        }
    }

    fun iniciarJuego(volumen: Int) {
        volumenActual = volumen // Guardamos el volumen que estamos jugando

        viewModelScope.launch(Dispatchers.IO) {
            val todasLasPreguntas = dao.obtenerPreguntasPorVolumen(volumen)

            if (todasLasPreguntas.isNotEmpty()) {
                val preguntasAgrupadasPorTarjeta = todasLasPreguntas.groupBy { it.numeroTarjeta }

                // NUEVO: Filtramos para dejar solo las tarjetas que NO están en nuestra memoria
                val tarjetasDisponibles = preguntasAgrupadasPorTarjeta.keys.filter { it !in tarjetasJugadas }

                if (tarjetasDisponibles.isEmpty()) {
                    // Si ya no quedan disponibles, ¡el juego terminó!
                    juegoTerminado = true
                } else {
                    // Elegimos una al azar de las que sobran
                    val numeroDeTarjetaElegida = tarjetasDisponibles.random()

                    // La anotamos en la memoria para que no vuelva a salir
                    tarjetasJugadas.add(numeroDeTarjetaElegida)

                    preguntasDeLaTarjeta = preguntasAgrupadasPorTarjeta[numeroDeTarjetaElegida] ?: emptyList()
                    cargarPreguntaPorIndice(0)
                }
            }
        }
    }

    fun avanzarSiguientePregunta() {
        val siguienteIndice = indicePreguntaActual + 1

        if (siguienteIndice < preguntasDeLaTarjeta.size) {
            cargarPreguntaPorIndice(siguienteIndice)
        } else {
            // Ya sacamos las 3 de esta tarjeta, pedimos otra de la baraja
            iniciarJuego(volumenActual)
        }
    }

    // Borra la memoria y vuelve a empezar
    fun reiniciarJuego() {
        tarjetasJugadas.clear()
        juegoTerminado = false
        iniciarJuego(volumenActual)
    }

    private fun cargarPreguntaPorIndice(indice: Int) {
        indicePreguntaActual = indice
        val pregunta = preguntasDeLaTarjeta[indice]
        preguntaActual = pregunta

        opcionesMezcladas = listOf(
            pregunta.respuestaCorrecta,
            pregunta.respuestaIncorrecta1,
            pregunta.respuestaIncorrecta2,
            pregunta.respuestaIncorrecta3
        ).shuffled()
    }
}
