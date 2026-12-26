package com.chalco.jose.berea.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chalco.jose.berea.data.model.UsuarioPerfil
import com.chalco.jose.berea.ui.components.AVATARES_DISPONIBLES
import com.chalco.jose.berea.ui.components.AvatarBereano
import com.chalco.jose.berea.ui.components.EncabezadoOndaBerea
import com.chalco.jose.berea.ui.components.LocalBereaToast
import com.chalco.jose.berea.ui.theme.BereaTheme
import com.chalco.jose.berea.ui.viewmodels.AdminViewModel
import com.chalco.jose.berea.ui.viewmodels.AuthViewModel

@Composable
fun PantallaPerfil(
    perfil: UsuarioPerfil,
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel,
    alAbrirPanelAdmin: (Int) -> Unit
) {
    val toast = LocalBereaToast.current
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors
    val pistaHabilitada = authViewModel.appConfig.pistaBiblicaHabilitada
    val sugerenciasPendientes = adminViewModel.sugerenciasPendientes.size

    LaunchedEffect(perfil.esAdmin) {
        adminViewModel.iniciarObservacionAdmin(perfil.esAdmin)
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

    LaunchedEffect(authViewModel.mensajeError) {
        authViewModel.mensajeError?.let { msg ->
            toast.mostrarError(msg)
            authViewModel.limpiarMensajes()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Hero sólido Índigo con onda SVG
        EncabezadoOndaBerea(colorFondo = colors.primary) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = 4.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(berea.sun)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-32).dp, y = (-6).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(berea.coral)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AvatarBereano(
                        avatar = perfil.avatar,
                        size = 72.dp,
                        ringColor = berea.coral,
                        ringWidth = 4.dp,
                        contentDescription = "Avatar de ${perfil.nombre}"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = perfil.nombre,
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.onPrimary
                        )
                        val subtituloRol = if (perfil.esAdmin) {
                            "Estudiante de Berea · Admin"
                        } else {
                            "Estudiante de Berea"
                        }
                        Text(
                            text = subtituloRol,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onPrimary.copy(alpha = 0.9f)
                        )
                        if (perfil.correo.isNotBlank()) {
                            Text(
                                text = perfil.correo,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onPrimary.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 3 tarjetas de resumen color-block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TarjetaEstadisticaBerea(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Outlined.Star,
                    valor = perfil.estrellas.toString(),
                    etiqueta = "Estrellas",
                    colorFondo = berea.sunContainer,
                    colorContenido = berea.onSunContainer
                )
                TarjetaEstadisticaBerea(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Outlined.EmojiEvents,
                    valor = perfil.puntaje.toString(),
                    etiqueta = "Puntaje",
                    colorFondo = colors.primaryContainer,
                    colorContenido = colors.onPrimaryContainer
                )
                TarjetaEstadisticaBerea(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Outlined.LocalFireDepartment,
                    valor = "${perfil.racha} días",
                    etiqueta = "Racha",
                    colorFondo = berea.coralContainer,
                    colorContenido = berea.onCoralContainer
                )
            }

            // Preferencias
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Preferencias",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DarkMode,
                                    contentDescription = null,
                                    tint = colors.primary
                                )
                                Text(
                                    text = "Modo oscuro cálido",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.onSurface
                                )
                            }
                            Switch(
                                checked = authViewModel.temaOscuro,
                                onCheckedChange = { authViewModel.alternarTemaOscuro(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = colors.primary
                                )
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = colors.outline
                        )

                        Text(
                            text = "Tu avatar",
                            style = MaterialTheme.typography.labelMedium,
                            color = berea.textMuted,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AVATARES_DISPONIBLES.forEach { (archivo, etiqueta) ->
                                val activo = perfil.avatar == archivo
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (activo) colors.primaryContainer else berea.surfaceContainer
                                        )
                                        .border(
                                            width = if (activo) 2.dp else 1.dp,
                                            color = if (activo) colors.primary else colors.outline,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { authViewModel.actualizarAvatar(archivo) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    AvatarBereano(
                                        avatar = archivo,
                                        size = 34.dp,
                                        ringColor = if (activo) colors.primary else colors.outline,
                                        ringWidth = 2.dp,
                                        contentDescription = etiqueta
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = etiqueta,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (activo) colors.onPrimaryContainer else colors.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tarjeta de Administración (solo visible para rol == "admin")
            if (perfil.esAdmin) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = null,
                                tint = berea.turquoise
                            )
                            Text(
                                text = "Administración",
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pista bíblica habilitada",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Muestra la cita antes de responder",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = berea.textMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = pistaHabilitada,
                                onCheckedChange = { adminViewModel.alternarPistaBiblica(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = berea.turquoise
                                )
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = colors.outline
                        )

                        FilaAccionAdmin(
                            icono = Icons.Outlined.RateReview,
                            titulo = "Sugerencias de corrección ($sugerenciasPendientes pendientes)",
                            colorIcono = berea.coral,
                            onClick = { alAbrirPanelAdmin(0) }
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = colors.outline
                        )

                        FilaAccionAdmin(
                            icono = Icons.Outlined.EditNote,
                            titulo = "Editar preguntas y categorías",
                            colorIcono = colors.primary,
                            onClick = { alAbrirPanelAdmin(1) }
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { authViewModel.cerrarSesion() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.surface,
                    contentColor = colors.error
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cerrar sesión",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TarjetaEstadisticaBerea(
    icono: ImageVector,
    valor: String,
    etiqueta: String,
    colorFondo: Color,
    colorContenido: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colorFondo,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = etiqueta,
                tint = colorContenido,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                color = colorContenido,
                textAlign = TextAlign.Center
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = colorContenido
            )
        }
    }
}

@Composable
private fun FilaAccionAdmin(
    icono: ImageVector,
    titulo: String,
    colorIcono: Color,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = colorIcono,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = titulo,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = colors.primary
        )
    }
}
