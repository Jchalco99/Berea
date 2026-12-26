package com.chalco.jose.berea.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chalco.jose.berea.data.local.CategoriaPregunta
import com.chalco.jose.berea.data.local.Pregunta
import com.chalco.jose.berea.data.model.Sugerencia
import com.chalco.jose.berea.data.model.UsuarioPerfil
import com.chalco.jose.berea.data.normalizarClaveRespuesta
import com.chalco.jose.berea.ui.components.EncabezadoOndaBerea
import com.chalco.jose.berea.ui.components.IMAGENES_PERSONAJES_ADMIN
import com.chalco.jose.berea.ui.components.LocalBereaToast
import com.chalco.jose.berea.ui.theme.BereaTheme
import com.chalco.jose.berea.ui.viewmodels.AdminViewModel

@Composable
fun PantallaPanelAdmin(
    perfil: UsuarioPerfil,
    adminViewModel: AdminViewModel,
    tabInicial: Int = 0,
    alVolver: () -> Unit
) {
    val toast = LocalBereaToast.current
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors
    var tabSeleccionada by remember { mutableIntStateOf(tabInicial) }
    val sugerencias = adminViewModel.sugerenciasPendientes
    val versionActual = adminViewModel.versionVolumenActual

    LaunchedEffect(Unit) {
        adminViewModel.limpiarMensajes()
        adminViewModel.iniciarObservacionAdmin(perfil.esAdmin)
        if (adminViewModel.preguntasVolumen.isEmpty()) {
            adminViewModel.cargarPreguntasVolumen(1)
        }
    }

    LaunchedEffect(adminViewModel.mensajeFeedback) {
        adminViewModel.mensajeFeedback?.let { msg ->
            toast.mostrarExito(msg)
            adminViewModel.limpiarMensajes()
        }
    }

    LaunchedEffect(adminViewModel.mensajeError) {
        adminViewModel.mensajeError?.let { msg ->
            toast.mostrarError(msg)
            adminViewModel.limpiarMensajes()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Cabecera Coral sólido con tabs segmentadas y onda SVG
        EncabezadoOndaBerea(colorFondo = berea.coral) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = alVolver,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Volver al perfil",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = "Administración",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )

                    Surface(
                        color = Color.White.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "v$versionActual → v${versionActual + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Tabs segmentadas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabSegmentadaAdmin(
                        texto = "Sugerencias (${sugerencias.size})",
                        activa = tabSeleccionada == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { tabSeleccionada = 0 }
                    )
                    TabSegmentadaAdmin(
                        texto = "Editar pregunta",
                        activa = tabSeleccionada == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { tabSeleccionada = 1 }
                    )
                }
            }
        }

        if (tabSeleccionada == 0) {
            SeccionSugerenciasAdmin(
                sugerencias = sugerencias,
                guardando = adminViewModel.guardando,
                alAprobarDirecto = { sug ->
                    adminViewModel.aprobarSugerenciaDirecta(sug, perfil.uid)
                },
                alEditar = { sug ->
                    adminViewModel.abrirSugerenciaEnEditor(sug) {
                        tabSeleccionada = 1
                    }
                },
                alDescartar = { sug ->
                    adminViewModel.descartarSugerencia(sug.id, perfil.uid)
                }
            )
        } else {
            SeccionEditarPreguntaAdmin(
                adminViewModel = adminViewModel,
                adminUid = perfil.uid
            )
        }
    }
}

@Composable
private fun TabSegmentadaAdmin(
    texto: String,
    activa: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (activa) colors.surface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = if (activa) colors.onSurface else Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SeccionSugerenciasAdmin(
    sugerencias: List<Sugerencia>,
    guardando: Boolean,
    alAprobarDirecto: (Sugerencia) -> Unit,
    alEditar: (Sugerencia) -> Unit,
    alDescartar: (Sugerencia) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors

    if (sugerencias.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = berea.success,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Todo al día",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground
                )
                Text(
                    text = "No hay sugerencias pendientes de revisión en este momento.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = berea.textMuted
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(sugerencias, key = { it.id }) { sug ->
            TarjetaSugerenciaAdmin(
                sugerencia = sug,
                guardando = guardando,
                alAprobar = { alAprobarDirecto(sug) },
                alEditar = { alEditar(sug) },
                alDescartar = { alDescartar(sug) }
            )
        }
    }
}

@Composable
private fun TarjetaSugerenciaAdmin(
    sugerencia: Sugerencia,
    guardando: Boolean,
    alAprobar: () -> Unit,
    alEditar: () -> Unit,
    alDescartar: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors
    val iniciales = sugerencia.nombreUsuario
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "U" }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(berea.coralContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = iniciales,
                            style = MaterialTheme.typography.titleSmall,
                            color = berea.onCoralContainer
                        )
                    }
                    Column {
                        Text(
                            text = sugerencia.nombreUsuario,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Volumen ${sugerencia.volumenId} · Tarjeta ${sugerencia.numeroTarjeta}",
                            style = MaterialTheme.typography.labelSmall,
                            color = berea.textMuted
                        )
                    }
                }

                Surface(
                    color = berea.sunContainer,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "Pendiente",
                        style = MaterialTheme.typography.labelSmall,
                        color = berea.onSunContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Comparación Actual vs Propuesta
            if (sugerencia.textoActual.isNotBlank()) {
                Surface(
                    color = berea.surfaceContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ACTUAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = berea.textMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = sugerencia.textoActual,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface
                        )
                    }
                }
            }

            Surface(
                color = berea.successContainer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, berea.success),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "PROPUESTA (${sugerencia.tipo.replace('_', ' ').uppercase()})",
                        style = MaterialTheme.typography.labelSmall,
                        color = berea.onSuccessContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sugerencia.propuesta,
                        style = MaterialTheme.typography.bodySmall,
                        color = berea.onSuccessContainer
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = alAprobar,
                    enabled = !guardando,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = berea.success,
                        contentColor = berea.onSuccess
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Aprobar",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = alEditar,
                    enabled = !guardando,
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.primary)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Editar",
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedButton(
                    onClick = alDescartar,
                    enabled = !guardando,
                    modifier = Modifier.height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.outline)
                ) {
                    Text(
                        text = "Descartar",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SeccionEditarPreguntaAdmin(
    adminViewModel: AdminViewModel,
    adminUid: String
) {
    val preguntaActual = adminViewModel.preguntaEnEdicion
    if (preguntaActual != null) {
        FormularioEdicionPregunta(
            preguntaInicial = preguntaActual,
            versionActual = adminViewModel.versionVolumenActual,
            guardando = adminViewModel.guardando,
            alCancelar = { adminViewModel.seleccionarPregunta(null) },
            alGuardar = { editada ->
                adminViewModel.guardarEdicionPregunta(editada, adminUid)
            }
        )
        return
    }

    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors
    val busqueda = adminViewModel.busquedaPregunta.trim().lowercase()
    val filtradas = remember(adminViewModel.preguntasVolumen, busqueda) {
        if (busqueda.isEmpty()) {
            adminViewModel.preguntasVolumen
        } else {
            adminViewModel.preguntasVolumen.filter { p ->
                p.textoPregunta.lowercase().contains(busqueda) ||
                    p.respuestaCorrecta.lowercase().contains(busqueda) ||
                    p.numeroTarjeta.toString() == busqueda ||
                    p.remoteId.lowercase().contains(busqueda)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Volumen ${adminViewModel.volumenSeleccionadoId} (${adminViewModel.preguntasVolumen.size} preguntas)",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onBackground
            )
            OutlinedButton(
                onClick = { adminViewModel.cargarPreguntasVolumen(adminViewModel.volumenSeleccionadoId) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Recargar", style = MaterialTheme.typography.labelSmall)
            }
        }

        OutlinedTextField(
            value = adminViewModel.busquedaPregunta,
            onValueChange = { adminViewModel.actualizarBusqueda(it) },
            placeholder = { Text("Buscar por tarjeta, pregunta o respuesta...") },
            leadingIcon = {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = berea.textMuted)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outline
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (adminViewModel.cargandoPreguntas) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtradas, key = { it.remoteId }) { p ->
                    val cat = CategoriaPregunta.desdeClave(p.categoria)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { adminViewModel.seleccionarPregunta(p) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tarjeta ${p.numeroTarjeta} · ${p.remoteId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary
                                )
                                Surface(
                                    color = colors.primaryContainer,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = cat.etiqueta,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = p.textoPregunta,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "R: ${p.respuestaCorrecta}",
                                style = MaterialTheme.typography.labelMedium,
                                color = berea.turquoise
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormularioEdicionPregunta(
    preguntaInicial: Pregunta,
    versionActual: Int,
    guardando: Boolean,
    alCancelar: () -> Unit,
    alGuardar: (Pregunta) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors

    var textoPregunta by remember(preguntaInicial.remoteId) { mutableStateOf(preguntaInicial.textoPregunta) }
    var respuestaCorrecta by remember(preguntaInicial.remoteId) { mutableStateOf(preguntaInicial.respuestaCorrecta) }
    var claveRespuesta by remember(preguntaInicial.remoteId) { mutableStateOf(preguntaInicial.claveRespuesta) }
    var categoria by remember(preguntaInicial.remoteId) {
        mutableStateOf(CategoriaPregunta.desdeClave(preguntaInicial.categoria))
    }
    var referenciaBiblica by remember(preguntaInicial.remoteId) {
        mutableStateOf(preguntaInicial.referenciaBiblica.orEmpty())
    }
    var explicacionAdicional by remember(preguntaInicial.remoteId) {
        mutableStateOf(preguntaInicial.explicacionAdicional.orEmpty())
    }
    var nombreImagen by remember(preguntaInicial.remoteId) {
        mutableStateOf(preguntaInicial.nombreImagen.orEmpty())
    }
    var menuCategoriaAbierto by remember { mutableStateOf(false) }
    var menuImagenAbierto by remember { mutableStateOf(false) }

    val campoColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = berea.surfaceContainer,
        unfocusedContainerColor = berea.surfaceContainer,
        focusedBorderColor = colors.primary,
        unfocusedBorderColor = colors.outline
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edición de pregunta",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onSurface
                    )
                    Text(
                        text = "T${preguntaInicial.numeroTarjeta} · ${preguntaInicial.remoteId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary
                    )
                }

                OutlinedTextField(
                    value = textoPregunta,
                    onValueChange = { textoPregunta = it },
                    label = { Text("Pregunta") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = campoColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = respuestaCorrecta,
                    onValueChange = { respuestaCorrecta = it },
                    label = { Text("Respuesta correcta") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = campoColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = claveRespuesta,
                        onValueChange = { claveRespuesta = it },
                        label = { Text("claveRespuesta (anti-colisión)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = campoColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { claveRespuesta = normalizarClaveRespuesta(respuestaCorrecta) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoFixHigh,
                            contentDescription = "Auto-generar clave",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Selector de las 12 CategoriaPregunta oficiales
                ExposedDropdownMenuBox(
                    expanded = menuCategoriaAbierto,
                    onExpandedChange = { menuCategoriaAbierto = it }
                ) {
                    OutlinedTextField(
                        value = "${categoria.etiqueta} (${categoria.clave})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría (12 oficiales)") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCategoriaAbierto)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = campoColors,
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = menuCategoriaAbierto,
                        onDismissRequest = { menuCategoriaAbierto = false }
                    ) {
                        CategoriaPregunta.entries.forEach { opcion ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = opcion.etiqueta,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = if (opcion.padre != null) {
                                                "${opcion.clave} · padre: ${opcion.padre}"
                                            } else {
                                                opcion.clave
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = berea.textMuted
                                        )
                                    }
                                },
                                onClick = {
                                    categoria = opcion
                                    menuCategoriaAbierto = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = referenciaBiblica,
                    onValueChange = { referenciaBiblica = it },
                    label = { Text("Referencia bíblica") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = campoColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = explicacionAdicional,
                    onValueChange = { explicacionAdicional = it },
                    label = { Text("Explicación adicional") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = campoColors,
                    modifier = Modifier.fillMaxWidth()
                )

                // Selector opcional de personaje local (WebP)
                val etiquetaImagen = IMAGENES_PERSONAJES_ADMIN
                    .firstOrNull { it.first == nombreImagen }?.second ?: nombreImagen.ifBlank { "Sin imagen" }
                ExposedDropdownMenuBox(
                    expanded = menuImagenAbierto,
                    onExpandedChange = { menuImagenAbierto = it }
                ) {
                    OutlinedTextField(
                        value = etiquetaImagen,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Personaje (WebP local)") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuImagenAbierto)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = campoColors,
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = menuImagenAbierto,
                        onDismissRequest = { menuImagenAbierto = false }
                    ) {
                        IMAGENES_PERSONAJES_ADMIN.forEach { (archivo, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    nombreImagen = archivo
                                    menuImagenAbierto = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = alCancelar,
                        enabled = !guardando,
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            alGuardar(
                                preguntaInicial.copy(
                                    textoPregunta = textoPregunta,
                                    respuestaCorrecta = respuestaCorrecta,
                                    claveRespuesta = claveRespuesta.ifBlank {
                                        normalizarClaveRespuesta(respuestaCorrecta)
                                    },
                                    categoria = categoria.clave,
                                    referenciaBiblica = referenciaBiblica.ifBlank { null },
                                    explicacionAdicional = explicacionAdicional.ifBlank { null },
                                    nombreImagen = nombreImagen.ifBlank { null }
                                )
                            )
                        },
                        enabled = !guardando,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = berea.success,
                            contentColor = berea.onSuccess
                        )
                    ) {
                        if (guardando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = berea.onSuccess
                            )
                        } else {
                            Text(
                                text = "Guardar y publicar v${versionActual + 1}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
