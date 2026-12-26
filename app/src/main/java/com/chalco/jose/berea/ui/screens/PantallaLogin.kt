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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.chalco.jose.berea.ui.components.AVATARES_DISPONIBLES
import com.chalco.jose.berea.ui.components.AvatarBereano
import com.chalco.jose.berea.ui.components.EncabezadoOndaBerea
import com.chalco.jose.berea.ui.components.GoogleLogoIcon
import com.chalco.jose.berea.ui.components.LocalBereaToast
import com.chalco.jose.berea.ui.theme.BereaTheme
import com.chalco.jose.berea.ui.viewmodels.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

@Composable
fun PantallaLogin(authViewModel: AuthViewModel) {
    val context = LocalContext.current
    val toast = LocalBereaToast.current
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors

    var modoRegistro by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var claveVisible by remember { mutableStateOf(false) }
    var avatarElegido by remember { mutableStateOf("bereano.webp") }
    var mostrarDialogoRecuperar by remember { mutableStateOf(false) }
    var correoRecuperar by remember { mutableStateOf("") }

    val cargando = authViewModel.cargandoAccion
    val mensajeError = authViewModel.mensajeError
    val mensajeInfo = authViewModel.mensajeInfo

    LaunchedEffect(mensajeError) {
        if (mensajeError != null) {
            toast.mostrarError(mensajeError)
            authViewModel.limpiarMensajes()
        }
    }

    LaunchedEffect(mensajeInfo) {
        if (mensajeInfo != null) {
            toast.mostrarExito(mensajeInfo)
            authViewModel.limpiarMensajes()
        }
    }

    val lanzarGoogleSignIn: () -> Unit = {
        authViewModel.limpiarMensajes()
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId == 0) {
            authViewModel.mostrarErrorExterno(
                "Google Sign-In aún no está configurado en google-services.json. Habilita Google en Firebase Console y regenera el archivo."
            )
        } else {
            val webClientId = context.getString(resId)
            scope.launch {
                try {
                    val credentialManager = CredentialManager.create(context)
                    val googleIdOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(webClientId)
                        .setAutoSelectEnabled(false)
                        .build()
                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()
                    val result = credentialManager.getCredential(
                        context = context,
                        request = request
                    )
                    val credential = result.credential
                    if (credential is CustomCredential &&
                        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                    ) {
                        val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                        authViewModel.iniciarSesionGoogle(googleCred.idToken)
                    } else {
                        authViewModel.mostrarErrorExterno("No se recibió una credencial válida de Google.")
                    }
                } catch (_: GetCredentialCancellationException) {
                    // El usuario cerró el selector de cuentas
                } catch (e: Exception) {
                    authViewModel.mostrarErrorExterno(
                        e.localizedMessage ?: "No se pudo iniciar sesión con Google."
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Encabezado Índigo sólido con puntos decorativos y onda SVG orgánica
        EncabezadoOndaBerea(colorFondo = colors.primary) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = if (modoRegistro) 12.dp else 16.dp)
            ) {
                // Puntos decorativos sólidos Color-Block
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 18.dp, y = 12.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(berea.sun)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-24).dp, y = 36.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(berea.coral)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 34.dp, y = (-26).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(berea.turquoiseContainer)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-40).dp, y = (-38).dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(berea.sun)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AvatarBereano(
                        avatar = if (modoRegistro) avatarElegido else "bereano.webp",
                        size = if (modoRegistro) 84.dp else 108.dp,
                        ringColor = berea.sun,
                        ringWidth = 5.dp,
                        contentDescription = "Personaje de Berea"
                    )
                    Spacer(modifier = Modifier.height(if (modoRegistro) 8.dp else 12.dp))
                    Text(
                        text = "Berea",
                        style = MaterialTheme.typography.displayLarge,
                        color = colors.onPrimary
                    )
                    Text(
                        text = if (modoRegistro) "Crea tu cuenta para empezar" else "Aprende la Biblia jugando",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimary.copy(alpha = 0.92f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tarjeta blanca de acceso
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedButton(
                    onClick = lanzarGoogleSignIn,
                    enabled = !cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = berea.surfaceContainer,
                        contentColor = colors.onSurface
                    )
                ) {
                    GoogleLogoIcon(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Continuar con Google",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outline)
                    Text(
                        text = "o con tu correo",
                        style = MaterialTheme.typography.bodySmall,
                        color = berea.textMuted
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = colors.outline)
                }

                val campoColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = berea.surfaceContainer,
                    unfocusedContainerColor = berea.surfaceContainer,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface
                )

                if (modoRegistro) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Elige tu avatar",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AVATARES_DISPONIBLES.forEach { (archivo, etiqueta) ->
                                val activo = avatarElegido == archivo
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
                                        .clickable { avatarElegido = archivo }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    AvatarBereano(
                                        avatar = archivo,
                                        size = 38.dp,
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

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Nombre",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurface
                        )
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            placeholder = { Text("Tu nombre") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = campoColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Correo electrónico",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        placeholder = { Text("tu@correo.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        colors = campoColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Contraseña",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface
                    )
                    OutlinedTextField(
                        value = clave,
                        onValueChange = { clave = it },
                        placeholder = { Text(if (modoRegistro) "Mínimo 6 caracteres" else "Ingresa tu contraseña") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { claveVisible = !claveVisible }) {
                                Icon(
                                    imageVector = if (claveVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (claveVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                    tint = berea.textMuted
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = campoColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (!modoRegistro) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Text(
                            text = "¿Olvidaste tu contraseña?",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    correoRecuperar = correo
                                    authViewModel.limpiarMensajes()
                                    mostrarDialogoRecuperar = true
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (modoRegistro) {
                            authViewModel.registrarCorreo(nombre, correo, clave, avatarElegido)
                        } else {
                            authViewModel.iniciarSesionCorreo(correo, clave)
                        }
                    },
                    enabled = !cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    if (cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = colors.onPrimary
                        )
                    } else {
                        Text(
                            text = if (modoRegistro) "Crear cuenta" else "Iniciar sesión",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (modoRegistro) "¿Ya tienes cuenta?" else "¿Aún no tienes cuenta?",
                style = MaterialTheme.typography.bodyMedium,
                color = berea.textMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (modoRegistro) "Iniciar sesión" else "Crear cuenta",
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        modoRegistro = !modoRegistro
                        authViewModel.limpiarMensajes()
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (mostrarDialogoRecuperar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRecuperar = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Recuperar contraseña",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Te enviaremos un enlace por correo para que elijas una nueva contraseña.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = berea.textMuted
                    )
                    OutlinedTextField(
                        value = correoRecuperar,
                        onValueChange = { correoRecuperar = it },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        authViewModel.recuperarClave(correoRecuperar)
                        mostrarDialogoRecuperar = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
                ) {
                    Text("Enviar enlace")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRecuperar = false }) {
                    Text("Cancelar", color = berea.textMuted)
                }
            }
        )
    }
}
