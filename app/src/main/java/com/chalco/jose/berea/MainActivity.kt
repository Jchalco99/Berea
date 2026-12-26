package com.chalco.jose.berea

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.room.Room
import com.chalco.jose.berea.data.AdminRepository
import com.chalco.jose.berea.data.AppConfigRepository
import com.chalco.jose.berea.data.AuthRepository
import com.chalco.jose.berea.data.CargadorBiblia
import com.chalco.jose.berea.data.PreguntaRepository
import com.chalco.jose.berea.data.local.BereaDatabase
import com.chalco.jose.berea.data.model.UsuarioPerfil
import com.chalco.jose.berea.ui.components.BereaToastHost
import com.chalco.jose.berea.ui.components.BereaToastState
import com.chalco.jose.berea.ui.components.EncabezadoOndaBerea
import com.chalco.jose.berea.ui.components.LocalBereaToast
import com.chalco.jose.berea.ui.screens.PantallaJuego
import com.chalco.jose.berea.ui.screens.PantallaLogin
import com.chalco.jose.berea.ui.screens.PantallaPanelAdmin
import com.chalco.jose.berea.ui.screens.PantallaPerfil
import com.chalco.jose.berea.ui.screens.PantallaVolumenes
import com.chalco.jose.berea.ui.theme.BereaTheme
import com.chalco.jose.berea.ui.theme.BereaAppTheme
import com.chalco.jose.berea.ui.viewmodels.AdminViewModel
import com.chalco.jose.berea.ui.viewmodels.AuthViewModel
import com.chalco.jose.berea.ui.viewmodels.EstadoAuth
import com.chalco.jose.berea.ui.viewmodels.JuegoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val baseDeDatos = Room.databaseBuilder(
            applicationContext,
            BereaDatabase::class.java,
            "berea_db"
        )
            // Solo durante desarrollo mientras Room se mantiene en version = 1
            .fallbackToDestructiveMigration()
            .build()

        val firestore = Firebase.firestore
        val preguntaDao = baseDeDatos.preguntaDao()
        val volumenLocalDao = baseDeDatos.volumenLocalDao()

        val preguntaRepository = PreguntaRepository(
            firestore = firestore,
            preguntaDao = preguntaDao,
            volumenLocalDao = volumenLocalDao
        )
        val authRepository = AuthRepository(
            auth = FirebaseAuth.getInstance(),
            firestore = firestore
        )
        val appConfigRepository = AppConfigRepository(firestore = firestore)
        val adminRepository = AdminRepository(
            firestore = firestore,
            preguntaDao = preguntaDao,
            volumenLocalDao = volumenLocalDao
        )

        val juegoViewModel = JuegoViewModel(preguntaRepository)
        val authViewModel = AuthViewModel(
            context = applicationContext,
            authRepository = authRepository,
            appConfigRepository = appConfigRepository
        )
        val adminViewModel = AdminViewModel(
            adminRepository = adminRepository,
            appConfigRepository = appConfigRepository
        )

        val versiculoDao = baseDeDatos.versiculoDao()
        lifecycleScope.launch {
            CargadorBiblia.poblarBaseDeDatos(applicationContext, versiculoDao)
        }

        setContent {
            val toastState = remember { BereaToastState() }
            BereaAppTheme(darkTheme = authViewModel.temaOscuro) {
                CompositionLocalProvider(LocalBereaToast provides toastState) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (val estado = authViewModel.estadoAuth) {
                                is EstadoAuth.Cargando -> PantallaCargaBerea()
                                is EstadoAuth.NoAutenticado -> PantallaLogin(authViewModel = authViewModel)
                                is EstadoAuth.Autenticado -> BereaAppAutenticada(
                                    perfil = estado.perfil,
                                    juegoViewModel = juegoViewModel,
                                    authViewModel = authViewModel,
                                    adminViewModel = adminViewModel
                                )
                            }

                            BereaToastHost(
                                state = toastState,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PantallaCargaBerea() {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Berea",
                style = MaterialTheme.typography.displayLarge,
                color = colors.onPrimary
            )
            CircularProgressIndicator(color = colors.onPrimary)
        }
    }
}

private data class DestinoTab(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
)

private val TABS_PRINCIPALES = listOf(
    DestinoTab("jugar", "Jugar", Icons.Outlined.SportsEsports),
    DestinoTab("cartillas", "Cartillas", Icons.Outlined.Style),
    DestinoTab("biblia", "Biblia", Icons.AutoMirrored.Outlined.MenuBook),
    DestinoTab("perfil", "Perfil", Icons.Outlined.Person)
)

@Composable
private fun BereaAppAutenticada(
    perfil: UsuarioPerfil,
    juegoViewModel: JuegoViewModel,
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    val mostrarBarraInferior = rutaActual in TABS_PRINCIPALES.map { it.ruta }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (mostrarBarraInferior) {
                BarraNavegacionBerea(
                    rutaActual = rutaActual,
                    alSeleccionarRuta = { ruta ->
                        if (ruta != rutaActual) {
                            navController.navigate(ruta) {
                                popUpTo("jugar") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { paddingInterno ->
        NavHost(
            navController = navController,
            startDestination = "jugar",
            modifier = Modifier.padding(bottom = paddingInterno.calculateBottomPadding())
        ) {
            composable("jugar") {
                PantallaVolumenes(
                    viewModel = juegoViewModel,
                    alJugarVolumen = { volumenId ->
                        juegoViewModel.iniciarJuego(volumenId)
                        navController.navigate("juego")
                    }
                )
            }

            composable("cartillas") {
                PantallaProximamente(
                    titulo = "Cartillas",
                    subtitulo = "Modo Estudio y Repaso",
                    descripcion = "Aquí explorarás cada volumen por tarjetas numeradas (1..50) con sus 3 preguntas, estado Dominada / Por repasar y enlace directo al versículo.",
                    colorEncabezado = BereaTheme.colors.coral
                )
            }

            composable("biblia") {
                PantallaProximamente(
                    titulo = "Biblia RV1960",
                    subtitulo = "100% disponible offline",
                    descripcion = "En el Paso 4 activaremos el lector completo (Libro → Capítulo), buscador de texto y salto directo desde cada cita bíblica.",
                    colorEncabezado = BereaTheme.colors.turquoise
                )
            }

            composable("perfil") {
                PantallaPerfil(
                    perfil = perfil,
                    authViewModel = authViewModel,
                    adminViewModel = adminViewModel,
                    alAbrirPanelAdmin = { tabInicial ->
                        navController.navigate("admin_panel/$tabInicial")
                    }
                )
            }

            composable("juego") {
                PantallaJuego(
                    viewModel = juegoViewModel,
                    pistaBiblicaHabilitada = authViewModel.appConfig.pistaBiblicaHabilitada,
                    usuarioPerfil = perfil,
                    adminViewModel = adminViewModel,
                    alVolver = { navController.popBackStack() }
                )
            }

            composable(
                route = "admin_panel/{tab}",
                arguments = listOf(navArgument("tab") { type = NavType.IntType })
            ) { entry ->
                val tabInicial = entry.arguments?.getInt("tab") ?: 0
                if (perfil.esAdmin) {
                    PantallaPanelAdmin(
                        perfil = perfil,
                        adminViewModel = adminViewModel,
                        tabInicial = tabInicial,
                        alVolver = { navController.popBackStack() }
                    )
                } else {
                    navController.popBackStack()
                }
            }
        }
    }
}

@Composable
private fun BarraNavegacionBerea(
    rutaActual: String?,
    alSeleccionarRuta: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors

    Surface(color = colors.surface) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = colors.outline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TABS_PRINCIPALES.forEach { tab ->
                    val activo = rutaActual == tab.ruta
                    val (bgActivo, fgActivo) = when (tab.ruta) {
                        "cartillas" -> berea.coralContainer to berea.onCoralContainer
                        "biblia" -> berea.turquoiseContainer to berea.onTurquoiseContainer
                        else -> colors.primaryContainer to colors.onPrimaryContainer
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (activo) bgActivo else Color.Transparent)
                            .clickable { alSeleccionarRuta(tab.ruta) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = tab.icono,
                            contentDescription = tab.etiqueta,
                            tint = if (activo) fgActivo else berea.textMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.etiqueta,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activo) fgActivo else berea.textMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PantallaProximamente(
    titulo: String,
    subtitulo: String,
    descripcion: String,
    colorEncabezado: Color
) {
    val colors = MaterialTheme.colorScheme
    val berea = BereaTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        EncabezadoOndaBerea(colorFondo = colorEncabezado) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = colors.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "Próximamente · Paso 4",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface
                    )
                    Text(
                        text = descripcion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = berea.textMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}
