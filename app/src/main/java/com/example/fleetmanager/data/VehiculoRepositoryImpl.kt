package com.example.fleetmanager.data

import com.example.fleetmanager.domain.VehiculoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class VehiculoRepositoryImpl @Inject constructor(
    private val vehiculoDao: VehiculoDao,
    private val mantenimientoDao: MantenimientoDao,
    private val gastoCombustibleDao: GastoCombustibleDao,
    private val configuracionTanqueDao: ConfiguracionTanqueDao,
) : VehiculoRepository {
    //Funcione para el vehículo
    override fun obtenerVehiculos(placa: String): Flow<List<VehiculoEntity>> {
        return vehiculoDao.getAll()
    }

    override suspend fun agregarVehiculo(vehiculo: VehiculoEntity) {
        vehiculoDao.insert(vehiculo)
    }

    override suspend fun eliminarVehiculo(vehiculo: VehiculoEntity) {
        vehiculoDao.delete(vehiculo)
    }

    //Funcione para el Mantenimiento
    override suspend fun agregarMantenimiento(mantenimiento: MantenimientoEntity) {
        mantenimientoDao.insert(mantenimiento)
    }

    override fun obtenerMantenimientos(placa: String): Flow<List<MantenimientoEntity>> {
        return mantenimientoDao.getMantenimientosByPlaca(placa)
    }

    override suspend fun eliminarMantenimiento(mantenimiento: MantenimientoEntity) {
        mantenimientoDao.delete(mantenimiento)
    }

    override suspend fun obtenerTotalMantenimiento(placa: String): Double {
        return mantenimientoDao.getTotalGastado(placa)
    }

    override suspend fun actualizarMantenimiento(mantenimiento: MantenimientoEntity) {
        return mantenimientoDao.update(mantenimiento)
    }

    //Funciones para el gasto de combustible
    override suspend fun agregarGastoCombustible(gasto: GastoCombustibleEntity) {
        return gastoCombustibleDao.insert(gasto)
    }

    override fun obtenerGastosCombustible(placa: String): Flow<List<GastoCombustibleEntity>> {
        return gastoCombustibleDao.getGastosByPlaca(placa)
    }

    override suspend fun eliminarGastoCombustible(gasto: GastoCombustibleEntity) {
        return gastoCombustibleDao.delete(gasto)
    }

    override suspend fun actualizarGastoCombustible(gasto: GastoCombustibleEntity) {
        return gastoCombustibleDao.update(gasto)
    }

    override suspend fun obtenerTotalCombustible(placa: String): Double {
        return gastoCombustibleDao.getTotalGastado(placa)
    }

    override fun obtenerConfiguracionTanque(placa: String): Flow<ConfiguracionTanqueEntity?> {
        return configuracionTanqueDao.obtenerConfiguracion(placa)
    }

    override suspend fun guardarConfiguracionTanque(configuracion: ConfiguracionTanqueEntity) {
        configuracionTanqueDao.guardarConfiguracion(configuracion)
    }

    }


