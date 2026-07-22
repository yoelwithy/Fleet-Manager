package com.example.fleetmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fleetmanager.presentation.DetalleVehiculoScreen
import com.example.fleetmanager.presentation.SplashScreen
import com.example.fleetmanager.ui.theme.FleetManagerTheme
import dagger.hilt.android.AndroidEntryPoint
import com.example.fleetmanager.presentation.VehiculoScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FleetManagerTheme {
                // Aquí inicia el flujo de tu aplicación
                AppEntry()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppEntry() {
    var mostrarSplash by remember { mutableStateOf(true) }
    val navController = rememberNavController()

    if (mostrarSplash) {
        SplashScreen(onTimeout = { mostrarSplash = false })
    } else {
        // NavHost es el "contenedor" de tus pantallas
        NavHost(navController = navController, startDestination = "vehiculos") {

            // Pantalla de lista
            composable("vehiculos") {
                Scaffold(
                    topBar = { /* Tu TopBar actual */ }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        VehiculoScreen(
                            onVehiculoClick = { placa ->
                                // Navegamos al detalle pasando la placa
                                navController.navigate("detalle/$placa")
                            }
                        )
                    }
                }
            }

            // Pantalla de detalle
            composable("detalle/{placa}") { backStackEntry ->
                val placa = backStackEntry.arguments?.getString("placa") ?: ""
                DetalleVehiculoScreen(
                    placa = placa,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}