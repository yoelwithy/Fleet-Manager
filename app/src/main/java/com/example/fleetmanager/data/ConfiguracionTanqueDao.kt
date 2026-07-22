package com.example.fleetmanager.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConfiguracionTanqueDao {

    // Retorna un Flow con la configuración del vehículo.
    // Si no existe registro para esa placa, emitirá 'null' automáticamente.
    @Query("SELECT * FROM configuracion_tanque WHERE vehiculoPlaca = :placa LIMIT 1")
    fun obtenerConfiguracion(placa: String): Flow<ConfiguracionTanqueEntity?>

    // Guarda o reemplaza la configuración (por si en el futuro quiere re-calibrar su tanque)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarConfiguracion(configuracion: ConfiguracionTanqueEntity)

    // Por si se elimina el vehículo o se quiere resetear el módulo
    @Query("DELETE FROM configuracion_tanque WHERE vehiculoPlaca = :placa")
    suspend fun eliminarConfiguracion(placa: String)
}