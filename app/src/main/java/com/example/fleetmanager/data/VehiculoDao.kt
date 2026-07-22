package com.example.fleetmanager.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VehiculoDao {
    @Query("SELECT * FROM vehiculos")
    fun getAll(): Flow<List<VehiculoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehiculoEntity: VehiculoEntity)

    @Delete
    suspend fun delete(vehiculoEntity: VehiculoEntity)
}
