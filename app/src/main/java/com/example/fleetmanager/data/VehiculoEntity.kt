package com.example.fleetmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehiculos")
data class VehiculoEntity(
    @PrimaryKey val placa: String,
    val modelo: String,
    val anio: String = "2026",
    val tipo: String,
    val nombre: String?,
    val estado: String = "Activo",
    val kilometraje: String = "0",
    val fotos: String = ""
)
