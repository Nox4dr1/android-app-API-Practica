package com.example.api_practica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface EspecieCacheDao {

    @Query("SELECT * FROM especies_cache WHERE consulta = :consulta ORDER BY orden")
    suspend fun buscar(consulta: String): List<EspecieCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(lista: List<EspecieCacheEntity>)
}