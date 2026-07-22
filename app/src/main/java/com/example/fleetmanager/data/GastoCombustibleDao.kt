package com.example.fleetmanager.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoCombustibleDao {
    @Insert
    suspend fun insert(gasto: GastoCombustibleEntity)

    // Consultar gastos de un vehículo ordenados por fecha
    @Query("SELECT * FROM gastos_combustible WHERE vehiculoPlaca = :placa ORDER BY fecha DESC")
    fun getGastosByPlaca(placa: String): Flow<List<GastoCombustibleEntity>>

    @Delete
    suspend fun delete(gasto: GastoCombustibleEntity)

    @Update
    suspend fun update(gasto: GastoCombustibleEntity)

    @Query("SELECT SUM(montoPagado) FROM gastos_combustible WHERE vehiculoPlaca = :placa")
    suspend fun getTotalGastado(placa: String): Double

}