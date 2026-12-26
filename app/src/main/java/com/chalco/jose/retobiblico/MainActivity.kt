package com.chalco.jose.retobiblico

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.chalco.jose.retobiblico.data.CargadorBiblia
import com.chalco.jose.retobiblico.data.PreguntaRepository
import com.chalco.jose.retobiblico.data.local.RetoBiblicoDatabase
import com.chalco.jose.retobiblico.ui.screens.PantallaJuego
import com.chalco.jose.retobiblico.ui.screens.PantallaPrincipal
import com.chalco.jose.retobiblico.ui.screens.PantallaVolumenes
import com.chalco.jose.retobiblico.ui.theme.RetoBiblicoTheme
import com.chalco.jose.retobiblico.ui.viewmodels.RetoViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val baseDeDatos = Room.databaseBuilder(
            applicationContext,
            RetoBiblicoDatabase::class.java,
            "reto_biblico_db"
        )
            // Solo durante desarrollo mientras Room se mantiene en version = 1
            .fallbackToDestructiveMigration()
            .build()

        val repository = PreguntaRepository(
            firestore = Firebase.firestore,
            preguntaDao = baseDeDatos.preguntaDao(),
            volumenLocalDao = baseDeDatos.volumenLocalDao()
        )
        val viewModel = RetoViewModel(repository)

        val versiculoDao = baseDeDatos.versiculoDao()

        lifecycleScope.launch {
            CargadorBiblia.poblarBaseDeDatos(applicationContext, versiculoDao)
        }

        setContent {
            RetoBiblicoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RetoBiblicoApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun RetoBiblicoApp(viewModel: RetoViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "inicio") {

        composable("inicio") {
            PantallaPrincipal(
                alPresionarJugar = {
                    navController.navigate("volumenes")
                }
            )
        }

        composable("volumenes") {
            PantallaVolumenes(
                viewModel = viewModel,
                alJugarVolumen = { volumenId ->
                    viewModel.iniciarJuego(volumenId)
                    navController.navigate("juego")
                }
            )
        }

        composable("juego") {
            PantallaJuego(viewModel = viewModel)
        }
    }
}
