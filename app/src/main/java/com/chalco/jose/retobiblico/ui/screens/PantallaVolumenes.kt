package com.chalco.jose.retobiblico.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chalco.jose.retobiblico.data.VolumenCatalogo
import com.chalco.jose.retobiblico.ui.viewmodels.RetoViewModel

@Composable
fun PantallaVolumenes(
    viewModel: RetoViewModel,
    alJugarVolumen: (Int) -> Unit
) {
    val volumenes = viewModel.catalogoVolumenes
    val cargando = viewModel.cargandoCatalogo
    val descargandoId = viewModel.volumenDescargandoId
    val sinConexion = viewModel.sinConexion
    val mensajeError = viewModel.mensajeError

    LaunchedEffect(Unit) {
        viewModel.cargarCatalogo()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Text(
                text = "Elige tu Reto",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF673AB7),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Descarga una vez y juega siempre sin internet",
                fontSize = 15.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            if (sinConexion && volumenes.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(Color(0xFFFFF3E0), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Sin conexión: mostrando tus volúmenes guardados offline.",
                        fontSize = 13.sp,
                        color = Color(0xFFE65100)
                    )
                }
            }

            if (mensajeError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .background(Color(0xFFFFEBEE), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = mensajeError,
                        fontSize = 13.sp,
                        color = Color(0xFFC62828)
                    )
                }
            }

            when {
                cargando && volumenes.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color(0xFF673AB7))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Cargando volúmenes...",
                                fontSize = 15.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                volumenes.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (sinConexion) {
                                    "Conéctate a internet la primera vez para descargar tus volúmenes."
                                } else {
                                    "No hay volúmenes disponibles por el momento."
                                },
                                fontSize = 16.sp,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            Button(
                                onClick = { viewModel.cargarCatalogo() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Reintentar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(volumenes, key = { it.volumenId }) { volumen ->
                            TarjetaVolumen(
                                volumen = volumen,
                                estaDescargando = descargandoId == volumen.volumenId,
                                descargaBloqueada = descargandoId != null && descargandoId != volumen.volumenId,
                                alDescargar = { viewModel.descargarVolumen(volumen.volumenId) },
                                alJugar = { alJugarVolumen(volumen.volumenId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaVolumen(
    volumen: VolumenCatalogo,
    estaDescargando: Boolean,
    descargaBloqueada: Boolean,
    alDescargar: () -> Unit,
    alJugar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = volumen.titulo,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )

                val badgeColor = if (volumen.estaDescargado) Color(0xFFE8F5E9) else Color(0xFFEDE7F6)
                val badgeTextColor = if (volumen.estaDescargado) Color(0xFF2E7D32) else Color(0xFF5E35B1)
                val badgeLabel = if (volumen.estaDescargado) "Offline" else "En la nube"

                Box(
                    modifier = Modifier
                        .background(badgeColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeTextColor
                    )
                }
            }

            if (volumen.descripcion.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = volumen.descripcion,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${volumen.totalPreguntas} preguntas",
                fontSize = 13.sp,
                color = Color(0xFF673AB7),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                estaDescargando -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = Color(0xFF673AB7)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Descargando...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF673AB7)
                        )
                    }
                }

                volumen.estaDescargado -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = alJugar,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                        ) {
                            Text(
                                text = "Jugar",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        if (volumen.tieneActualizacion) {
                            OutlinedButton(
                                onClick = alDescargar,
                                enabled = !descargaBloqueada,
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Actualizar",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF673AB7)
                                )
                            }
                        }
                    }
                }

                else -> {
                    Button(
                        onClick = alDescargar,
                        enabled = !descargaBloqueada,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                    ) {
                        Text(
                            text = "Descargar",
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
