package com.example.fleetmanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mantenimientos",
    foreignKeys = [
        ForeignKey(
            entity = VehiculoEntity::class,
            parentColumns = ["placa"],
            childColumns = ["vehiculoPlaca"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehiculoPlaca")] // Esto ayuda a que las consultas sean más rápidas
)
data class MantenimientoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehiculoPlaca: String,
    val tipoServicio: String,
    val detalle: String,
    val kilometraje: Int,
    val costo: Double,
    val fecha: Long
)