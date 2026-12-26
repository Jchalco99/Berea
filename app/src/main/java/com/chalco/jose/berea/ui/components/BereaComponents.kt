package com.chalco.jose.berea.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Encabezado sólido Color-Block que termina en la onda orgánica SVG de Berea
 * (sin degradados ni esquinas inferiores rígidas).
 *
 * Trazo SVG de referencia (viewBox 0 0 390 48):
 * M0,18 C65,44 130,-4 195,22 C260,46 325,4 390,26 L390,48 L0,48 Z
 */
@Composable
fun EncabezadoOndaBerea(
    colorFondo: Color,
    modifier: Modifier = Modifier,
    colorOndaDestino: Color = MaterialTheme.colorScheme.background,
    alturaOnda: Dp = 36.dp,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorFondo)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = contenido
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(alturaOnda)
        ) {
            val sx = size.width / 390f
            val sy = size.height / 48f
            val path = Path().apply {
                moveTo(0f, 18f * sy)
                cubicTo(
                    65f * sx, 44f * sy,
                    130f * sx, -4f * sy,
                    195f * sx, 22f * sy
                )
                cubicTo(
                    260f * sx, 46f * sy,
                    325f * sx, 4f * sy,
                    390f * sx, 26f * sy
                )
                lineTo(size.width, size.height + 2f)
                lineTo(0f, size.height + 2f)
                close()
            }
            drawPath(path = path, color = colorOndaDestino)
        }
    }
}

/**
 * Renderiza un personaje WebP local desde `app/src/main/assets/imagenes/<nombreArchivo>`.
 */
@Composable
fun ImagenPersonajeAsset(
    nombreArchivo: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val bitmap = remember(nombreArchivo) {
        try {
            context.assets.open("imagenes/$nombreArchivo").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        } catch (_: Exception) {
            null
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)
        )
    }
}

/**
 * Avatar circular con anillo de color sólido y fondo lavanda claro consistente con los WebP.
 */
@Composable
fun AvatarBereano(
    avatar: String,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    ringColor: Color = MaterialTheme.colorScheme.secondary,
    ringWidth: Dp = 4.dp,
    contentDescription: String = "Avatar de Berea"
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(ringColor)
            .padding(ringWidth),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color(0xFFF2F4FF))
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            ImagenPersonajeAsset(
                nombreArchivo = avatar.ifBlank { "bereano.webp" },
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Logotipo vectorial "G" multicolor de Google dibujado en Canvas (sin assets externos).
 */
@Composable
fun GoogleLogoIcon(modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.21f
        val inset = stroke / 2f
        val arcSize = androidx.compose.ui.geometry.Size(w - stroke, h - stroke)
        val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
        val style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)

        // Rojo superior
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = style
        )
        // Amarillo izquierdo
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 135f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = style
        )
        // Verde inferior
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 35f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = style
        )
        // Azul derecho
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 45f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = style
        )
        // Barra horizontal azul
        drawLine(
            color = Color(0xFF4285F4),
            start = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.50f),
            end = androidx.compose.ui.geometry.Offset(w - inset * 0.2f, h * 0.50f),
            strokeWidth = stroke
        )
    }
}

val AVATARES_DISPONIBLES = listOf(
    "bereano.webp" to "Bereano",
    "bereana.webp" to "Bereana"
)

val IMAGENES_PERSONAJES_ADMIN = listOf(
    "" to "Sin imagen",
    "bereano.webp" to "Bereano",
    "bereana.webp" to "Bereana",
    "david.webp" to "David",
    "esther.webp" to "Esther",
    "jesus.webp" to "Jesús",
    "moises.webp" to "Moisés",
    "pablo.webp" to "Pablo",
    "rut.webp" to "Rut"
)
