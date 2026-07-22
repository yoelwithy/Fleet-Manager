package com.example.fleetmanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "configuracion_tanque",
    foreignKeys = [
        ForeignKey(
            entity = VehiculoEntity::class,
            parentColumns = ["placa"],
            childColumns = ["vehiculoPlaca"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehiculoPlaca")]
)
data class ConfiguracionTanqueEntity(
    @PrimaryKey val vehiculoPlaca: String, // La placa es la clave única (1 configuración por vehículo)
    val capacidadMaxima: Float,            // Ejemplo: 45.0 L
    val costoPorLitro: Float,              // Ejemplo: 0.50 $
    val porcentajeActual: Float            // Ejemplo: 50.0 %
)