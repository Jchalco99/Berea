package com.chalco.jose.berea.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chalco.jose.berea.data.VolumenCatalogo
import com.chalco.jose.berea.ui.components.EncabezadoOndaBerea
import com.chalco.jose.berea.ui.components.LocalBereaToast
import com.chalco.jose.berea.ui.theme.BereaTheme
import com.chalco.jose.berea.ui.viewmodels.JuegoViewModel

@Composable
fun PantallaVolumenes(
    viewModel: JuegoViewModel,
    alJugarVolumen: (Int) -> Unit
) {
    val toast = LocalBereaToast.current
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors
    val volumenes = viewModel.catalogoVolumenes
    val cargando = viewModel.cargandoCatalogo
    val descargandoId = viewModel.volumenDescargandoId
    val sinConexion = viewModel.sinConexion
    val mensajeError = viewModel.mensajeError

    LaunchedEffect(Unit) {
        viewModel.cargarCatalogo()
    }

    LaunchedEffect(mensajeError) {
        if (mensajeError != null) {
            toast.mostrarError(mensajeError)
            viewModel.limpiarError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        EncabezadoOndaBerea(colorFondo = colors.primary) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Elige tu Reto",
                    style = MaterialTheme.typography.displayMedium,
                    color = colors.onPrimary
                )
                Text(
                    text = "Descarga una vez y juega siempre sin internet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary.copy(alpha = 0.9f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            if (sinConexion && volumenes.isNotEmpty()) {
                Surface(
                    color = berea.sunContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 10.dp)
                ) {
                    Text(
                        text = "Sin conexión: mostrando tus volúmenes guardados offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = berea.onSunContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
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
                            CircularProgressIndicator(color = colors.primary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Cargando volúmenes...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = berea.textMuted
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
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onBackground,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )
                            Button(
                                onClick = { viewModel.cargarCatalogo() },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Reintentar", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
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
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = volumen.titulo,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )

                val badgeColor = if (volumen.estaDescargado) berea.successContainer else colors.primaryContainer
                val badgeTextColor = if (volumen.estaDescargado) berea.onSuccessContainer else colors.onPrimaryContainer
                val badgeLabel = if (volumen.estaDescargado) "Offline · v${volumen.versionLocal}" else "En la nube"

                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (volumen.descripcion.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = volumen.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = berea.textMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${volumen.totalPreguntas} preguntas",
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary
            )

            Spacer(modifier = Modifier.height(14.dp))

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
                            color = colors.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Descargando...",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primary
                        )
                    }
                }

                volumen.estaDescargado -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = alJugar,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                        ) {
                            Text(
                                text = "Jugar",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onPrimary
                            )
                        }

                        if (volumen.tieneActualizacion) {
                            OutlinedButton(
                                onClick = alDescargar,
                                enabled = !descargaBloqueada,
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, berea.coral)
                            ) {
                                Text(
                                    text = "Actualizar v${volumen.versionRemota}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = berea.coral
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
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                    ) {
                        Text(
                            text = "Descargar",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onPrimary
                        )
                    }
                }
            }
        }
    }
}
