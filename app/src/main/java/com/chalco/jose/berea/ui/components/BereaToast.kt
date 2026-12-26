package com.chalco.jose.berea.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chalco.jose.berea.ui.theme.BereaTheme
import kotlinx.coroutines.delay

enum class TipoToastBerea {
    ERROR,
    EXITO,
    INFO
}

data class MensajeToastBerea(
    val id: Long,
    val texto: String,
    val tipo: TipoToastBerea
)

@Stable
class BereaToastState {
    private var contadorId by mutableLongStateOf(0L)

    var actual by mutableStateOf<MensajeToastBerea?>(null)
        private set

    fun mostrarError(texto: String) = mostrar(texto, TipoToastBerea.ERROR)

    fun mostrarExito(texto: String) = mostrar(texto, TipoToastBerea.EXITO)

    fun mostrarInfo(texto: String) = mostrar(texto, TipoToastBerea.INFO)

    fun cerrar() {
        actual = null
    }

    private fun mostrar(texto: String, tipo: TipoToastBerea) {
        if (texto.isBlank()) return
        contadorId += 1L
        actual = MensajeToastBerea(
            id = contadorId,
            texto = texto,
            tipo = tipo
        )
    }
}

val LocalBereaToast = staticCompositionLocalOf<BereaToastState> {
    error("LocalBereaToast no fue provisto en la jerarquía Compose.")
}

/**
 * Toast flotante Color-Block de Berea:
 * - Aparece en la parte inferior respetando la barra gestual.
 * - Se cierra automáticamente tras 3.8 s o deslizando horizontalmente con el dedo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BereaToastHost(
    state: BereaToastState,
    modifier: Modifier = Modifier
) {
    val mensaje = state.actual

    LaunchedEffect(mensaje?.id) {
        if (mensaje != null) {
            delay(3800L)
            if (state.actual?.id == mensaje.id) {
                state.cerrar()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = mensaje != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            if (mensaje != null) {
                key(mensaje.id) {
                    val dismissState = rememberSwipeToDismissBoxState()

                    LaunchedEffect(dismissState.currentValue) {
                        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                            state.cerrar()
                        }
                    }

                    val colors = MaterialTheme.colorScheme
                    val berea = BereaTheme.colors
                    val (bg, fg, icono) = when (mensaje.tipo) {
                        TipoToastBerea.ERROR -> Triple(colors.error, Color.White, Icons.Outlined.ErrorOutline)
                        TipoToastBerea.EXITO -> Triple(berea.success, Color.White, Icons.Outlined.CheckCircle)
                        TipoToastBerea.INFO -> Triple(colors.primary, Color.White, Icons.Outlined.Info)
                    }

                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {},
                        enableDismissFromStartToEnd = true,
                        enableDismissFromEndToStart = true
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = icono,
                                    contentDescription = null,
                                    tint = fg,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = mensaje.texto,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = fg,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { state.cerrar() },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Cerrar aviso",
                                        tint = fg.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
