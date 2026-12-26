package com.chalco.jose.berea.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chalco.jose.berea.data.model.Sugerencia
import com.chalco.jose.berea.data.model.UsuarioPerfil
import com.chalco.jose.berea.ui.components.EncabezadoOndaBerea
import com.chalco.jose.berea.ui.theme.BereaTheme
import com.chalco.jose.berea.ui.viewmodels.AdminViewModel
import com.chalco.jose.berea.ui.viewmodels.JuegoViewModel

@Composable
fun PantallaJuego(
    viewModel: JuegoViewModel,
    pistaBiblicaHabilitada: Boolean = true,
    usuarioPerfil: UsuarioPerfil? = null,
    adminViewModel: AdminViewModel? = null,
    alVolver: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors
    val pregunta = viewModel.preguntaActual
    val indiceActual = viewModel.indicePreguntaActual
    val totalPreguntas = viewModel.preguntasDeLaTarjeta.size
    val respuestaRevelada = viewModel.respuestaRevelada

    var mostrarDialogoReporte by remember { mutableStateOf(false) }
    var textoPropuesta by remember { mutableStateOf("") }
    var reporteEnviado by remember { mutableStateOf(false) }

    LaunchedEffect(pregunta?.remoteId) {
        reporteEnviado = false
        textoPropuesta = ""
    }

    if (viewModel.juegoTerminado) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            EncabezadoOndaBerea(colorFondo = colors.primary) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = alVolver,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "¡Felicidades!",
                        style = MaterialTheme.typography.displayMedium,
                        color = colors.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Text(
                        text = "Has completado todas las tarjetas de este volumen con éxito.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = colors.onBackground,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                    Button(
                        onClick = { viewModel.reiniciarJuego() },
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                    ) {
                        Text("Volver a intentar", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        return
    }

    if (pregunta == null) {
        LaunchedEffect(Unit) {
            viewModel.iniciarJuego(volumen = 1)
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aún no hay preguntas descargadas para este volumen.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onBackground,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        EncabezadoOndaBerea(colorFondo = colors.primary) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = alVolver,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Tarjeta ${pregunta.numeroTarjeta} · ${indiceActual + 1}/$totalPreguntas",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onPrimary
                )
                Spacer(modifier = Modifier.size(40.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val mostrarCita = !pregunta.referenciaBiblica.isNullOrBlank() &&
                        (pistaBiblicaHabilitada || respuestaRevelada)

                    if (mostrarCita) {
                        Surface(
                            color = berea.turquoiseContainer,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.padding(bottom = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = berea.onTurquoiseContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = pregunta.referenciaBiblica.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = berea.onTurquoiseContainer
                                )
                            }
                        }
                    }

                    Text(
                        text = pregunta.textoPregunta,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        color = colors.onSurface,
                        modifier = Modifier.padding(bottom = 28.dp)
                    )

                    if (!respuestaRevelada) {
                        Button(
                            onClick = { viewModel.revelarRespuesta() },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                text = "Ver respuesta",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        Surface(
                            color = berea.successContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, berea.success),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Respuesta correcta",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = berea.onSuccessContainer,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                Text(
                                    text = pregunta.respuestaCorrecta,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = berea.onSuccessContainer,
                                    textAlign = TextAlign.Center
                                )
                                pregunta.explicacionAdicional?.takeIf { it.isNotBlank() }?.let { explicacion ->
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = explicacion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = berea.onSuccessContainer,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = { viewModel.avanzarSiguientePregunta() },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                text = "Siguiente pregunta",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (usuarioPerfil != null && adminViewModel != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = { mostrarDialogoReporte = true },
                                enabled = !reporteEnviado
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = null,
                                    tint = if (reporteEnviado) berea.success else berea.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (reporteEnviado) "Sugerencia enviada" else "Reportar error o sugerir mejora",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (reporteEnviado) berea.success else berea.textMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoReporte && usuarioPerfil != null && adminViewModel != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoReporte = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Sugerir corrección",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Tarjeta ${pregunta.numeroTarjeta} · Volumen ${pregunta.volumen}",
                        style = MaterialTheme.typography.labelSmall,
                        color = berea.textMuted
                    )
                    OutlinedTextField(
                        value = textoPropuesta,
                        onValueChange = { textoPropuesta = it },
                        label = { Text("¿Qué deberíamos corregir?") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sugerencia = Sugerencia(
                            uid = usuarioPerfil.uid,
                            nombreUsuario = usuarioPerfil.nombre,
                            volumenId = pregunta.volumen,
                            numeroTarjeta = pregunta.numeroTarjeta,
                            remoteId = pregunta.remoteId,
                            tipo = "correccion_explicacion",
                            textoActual = pregunta.explicacionAdicional ?: pregunta.respuestaCorrecta,
                            propuesta = textoPropuesta.trim()
                        )
                        adminViewModel.enviarSugerenciaUsuario(sugerencia) {
                            reporteEnviado = true
                            mostrarDialogoReporte = false
                        }
                    },
                    enabled = textoPropuesta.isNotBlank() && !adminViewModel.guardando,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = berea.coral)
                ) {
                    Text("Enviar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoReporte = false }) {
                    Text("Cancelar", color = berea.textMuted)
                }
            }
        )
    }
}
