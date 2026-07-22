package com.example.fleetmanager.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MantenimientoDao {
    @Insert
    suspend fun insert(mantenimiento: MantenimientoEntity)

    // Consultar todos los mantenimientos de un vehículo por su placa
    @Query("SELECT * FROM mantenimientos WHERE vehiculoPlaca = :placa ORDER BY fecha DESC")
    fun getMantenimientosByPlaca(placa: String): Flow<List<MantenimientoEntity>>

    @Delete
    suspend fun delete(mantenimiento: MantenimientoEntity)

    @Update
    suspend fun update(mantenimiento: MantenimientoEntity)

    @Query("SELECT SUM(costo) FROM mantenimientos WHERE vehiculoPlaca = :placa")
    suspend fun getTotalGastado(placa: String): Double
}