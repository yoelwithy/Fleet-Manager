package com.example.fleetmanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "gastos_combustible",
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
data class GastoCombustibleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehiculoPlaca: String,
    val kilometrajeActual: Int,
    val litrosCargados: Double,
    val montoPagado: Double,
    val fecha: Long
)