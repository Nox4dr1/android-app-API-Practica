package com.example.api_practica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TaxonCacheDao {

    @Query("SELECT * FROM taxones_cache WHERE consulta = :consulta ORDER BY orden")
    suspend fun buscar(consulta: String): List<TaxonCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(lista: List<TaxonCacheEntity>)
}
