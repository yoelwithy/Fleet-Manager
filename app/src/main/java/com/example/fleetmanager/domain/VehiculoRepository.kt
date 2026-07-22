package com.example.fleetmanager.domain

import com.example.fleetmanager.data.ConfiguracionTanqueEntity
import com.example.fleetmanager.data.VehiculoEntity
import com.example.fleetmanager.data.MantenimientoEntity
import com.example.fleetmanager.data.GastoCombustibleEntity
import kotlinx.coroutines.flow.Flow

interface VehiculoRepository {
    // Vehículos existentes
    fun obtenerVehiculos(placa: String): Flow<List<VehiculoEntity>>
    suspend fun agregarVehiculo(vehiculo: VehiculoEntity)
    suspend fun eliminarVehiculo(vehiculo: VehiculoEntity)

    // Mantenimiento
    suspend fun agregarMantenimiento(mantenimiento: MantenimientoEntity)
    fun obtenerMantenimientos(placa: String): Flow<List<MantenimientoEntity>>
    suspend fun eliminarMantenimiento(mantenimiento: MantenimientoEntity)
    suspend fun actualizarMantenimiento(mantenimiento: MantenimientoEntity)
    suspend fun obtenerTotalMantenimiento(placa: String): Double


    // Combustible
    suspend fun agregarGastoCombustible(gasto: GastoCombustibleEntity)
    fun obtenerGastosCombustible(placa: String): Flow<List<GastoCombustibleEntity>>
    suspend fun eliminarGastoCombustible(gasto: GastoCombustibleEntity)
    suspend fun actualizarGastoCombustible(gasto: GastoCombustibleEntity)
    suspend fun obtenerTotalCombustible(placa: String): Double
    // Tanque Combustible
    fun obtenerConfiguracionTanque(placa: String): Flow<ConfiguracionTanqueEntity?>
    suspend fun guardarConfiguracionTanque(configuracion: ConfiguracionTanqueEntity)
}