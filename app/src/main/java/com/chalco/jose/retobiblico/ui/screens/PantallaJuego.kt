package com.chalco.jose.retobiblico.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chalco.jose.retobiblico.ui.viewmodels.RetoViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PantallaJuego(viewModel: RetoViewModel) {
    val pregunta = viewModel.preguntaActual
    val opciones = viewModel.opcionesMezcladas
    val indiceActual = viewModel.indicePreguntaActual
    val totalPreguntas = viewModel.preguntasDeLaTarjeta.size

    var opcionSeleccionada by remember { mutableStateOf<String?>(null) }
    var mostrarExplicacion by remember { mutableStateOf(false) }

    if (viewModel.juegoTerminado) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xFFF3F4F6)).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "¡Felicidades!",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF673AB7),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    text = "Has completado todas las tarjetas de este volumen con éxito.",
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(bottom = 40.dp)
                )
                Button(
                    onClick = {
                        opcionSeleccionada = null
                        viewModel.reiniciarJuego()
                    },
                    modifier = Modifier.fillMaxWidth(0.7f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                ) {
                    Text("Volver a intentar", fontSize = 18.sp, color = Color.White)
                }
            }
        }
        return
    }

    if (pregunta == null) {
        LaunchedEffect(Unit) {
            viewModel.iniciarJuego(volumen = 1)
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Mezclando tarjetas...", fontSize = 20.sp)
        }
        return
    }

    // CONTENEDOR RAÍZ: Cubre el 100% de la pantalla sin márgenes
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
    ) {
        // ================= CAPA 1: EL JUEGO =================
        // Aquí sí aplicamos el padding para que la tarjeta no pegue a los bordes del celular
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF673AB7))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "TARJETA ${pregunta.numeroTarjeta} - PREGUNTA ${indiceActual + 1}/$totalPreguntas",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        pregunta.referenciaBiblica?.let { referencia ->
                            Text(
                                text = referencia,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }

                        Text(
                            text = pregunta.textoPregunta,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(bottom = 32.dp)
                        )

                        opciones.forEach { opcion ->
                            val colorFondoBoton = if (opcionSeleccionada == null) {
                                Color(0xFFEEEEEE)
                            } else {
                                if (opcion == pregunta.respuestaCorrecta) Color(0xFF4CAF50)
                                else if (opcion == opcionSeleccionada) Color(0xFFF44336)
                                else Color(0xFFE0E0E0)
                            }

                            val colorTexto = if (opcionSeleccionada == null) Color.Black else Color.White

                            Button(
                                onClick = {
                                    if (opcionSeleccionada == null) {
                                        opcionSeleccionada = opcion

                                        if (opcion == pregunta.respuestaCorrecta) {
                                            kotlinx.coroutines.GlobalScope.launch {
                                                delay(1200)
                                                opcionSeleccionada = null
                                                viewModel.avanzarSiguientePregunta()
                                            }
                                        } else {
                                            // Activamos el modal
                                            mostrarExplicacion = true
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colorFondoBoton),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .height(56.dp)
                            ) {
                                Text(
                                    text = opcion,
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center,
                                    color = colorTexto
                                )
                            }
                        }
                    }
                }
            }
        }

        // ================= CAPA 2: EL MODAL PERSONALIZADO =================
        // Al estar fuera del padding de arriba, este Box oscuro cubre toda la pantalla real
        if (mostrarExplicacion) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .wrapContentHeight(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "¡Incorrecto!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF44336),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = "La respuesta correcta era:",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = pregunta.respuestaCorrecta,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4CAF50),
                            modifier = Modifier.padding(bottom = 16.dp),
                            textAlign = TextAlign.Center
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF9FAFB), RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Explicación bíblica:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF673AB7),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Text(
                                    text = pregunta.explicacionAdicional ?: "Sin explicación adicional.",
                                    fontSize = 15.sp,
                                    color = Color.DarkGray,
                                    lineHeight = 22.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                mostrarExplicacion = false
                                opcionSeleccionada = null
                                viewModel.avanzarSiguientePregunta()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                        ) {
                            Text(
                                text = "Siguiente pregunta",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
