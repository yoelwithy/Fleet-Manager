package com.example.fleetmanager.di

import android.content.Context
import androidx.room.Room
import com.example.fleetmanager.data.AppDatabase
import com.example.fleetmanager.data.ConfiguracionTanqueDao
import com.example.fleetmanager.data.GastoCombustibleDao
import com.example.fleetmanager.data.MantenimientoDao
import com.example.fleetmanager.data.VehiculoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.example.fleetmanager.domain.VehiculoRepository
import com.example.fleetmanager.data.VehiculoRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "fleet_manager_database"
        )
            .fallbackToDestructiveMigration(true) // ¡Aquí está la magia!
            .build()
    }

    @Provides
    fun provideVehiculoDao(database: AppDatabase): VehiculoDao = database.vehiculoDao()

    @Provides
    fun provideMantenimientoDao(database: AppDatabase) = database.mantenimientoDao()

    @Provides
    fun provideGastoCombustibleDao(database: AppDatabase) = database.gastoCombustibleDao()

    @Provides
    @Singleton
    fun provideConfiguracionTanqueDao(database: AppDatabase): ConfiguracionTanqueDao {
        return database.configuracionTanqueDao()
    }

    @Provides
    @Singleton
    fun provideVehiculoRepository(
        vehiculoDao: VehiculoDao,
        mantenimientoDao: MantenimientoDao,
        gastoCombustibleDao: GastoCombustibleDao,
        configuracionTanqueDao: ConfiguracionTanqueDao // <--- Agrega este parámetro
    ): VehiculoRepository {
        return VehiculoRepositoryImpl(
            vehiculoDao = vehiculoDao,
            mantenimientoDao = mantenimientoDao,
            gastoCombustibleDao = gastoCombustibleDao,
            configuracionTanqueDao = configuracionTanqueDao // <--- Pásalo al constructor
        )
    }
}