package com.example.fleetmanager.presentation// Cambia esto por tu paquete real

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled. DirectionsCar // Icono para Sedan
import androidx.compose.material.icons.filled.AirportShuttle // Icono para Camioneta
import androidx.compose.material.icons.filled.Motorcycle    // Icono para Moto
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.fleetmanager.R

// Definimos una clase sellada para restringir las opciones
sealed class TipoVehiculo(val nombre: String, val imageResId: Int) {
    object Sedan : TipoVehiculo("Sedan", R.drawable.sedan_bg)
    object Camioneta : TipoVehiculo("Camioneta", R.drawable.camioneta_bg)
    object Moto : TipoVehiculo("Moto", R.drawable.moto_bg)

    companion object {
        // Esta función ayuda a convertir el String que guardas en la BD
        // de vuelta a uno de estos objetos
        fun fromString(tipo: String): TipoVehiculo {
            return when (tipo) {
                "Camioneta" -> Camioneta
                "Moto" -> Moto
                else -> Sedan // Por defecto, o si el string no coincide
            }
        }

        // Lista para usar en el DropdownMenu del formulario
        val opciones = listOf(Sedan.nombre, Camioneta.nombre, Moto.nombre)
    }
}