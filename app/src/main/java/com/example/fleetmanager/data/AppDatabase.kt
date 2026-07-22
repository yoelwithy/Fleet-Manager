package com.example.fleetmanager.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fleetmanager.data.MantenimientoEntity
import com.example.fleetmanager.data.VehiculoEntity
import com.example.fleetmanager.data.GastoCombustibleEntity


@Database(
    entities = [
        VehiculoEntity::class,
        MantenimientoEntity::class,
        GastoCombustibleEntity::class,
        ConfiguracionTanqueEntity::class
    ],
    version = 4
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehiculoDao(): VehiculoDao
    abstract fun mantenimientoDao(): MantenimientoDao
    abstract fun gastoCombustibleDao(): GastoCombustibleDao

    abstract fun configuracionTanqueDao(): ConfiguracionTanqueDao
}