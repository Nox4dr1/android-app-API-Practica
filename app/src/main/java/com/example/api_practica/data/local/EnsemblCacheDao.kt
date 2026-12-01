package com.example.api_practica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface EnsemblCacheDao {

    @Query("SELECT * FROM genes_cache WHERE consultaEspecie = :especie AND consultaSimbolo = :simbolo")
    suspend fun buscarGen(especie: String, simbolo: String): GenCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarGen(gen: GenCacheEntity)

    @Query("SELECT * FROM secuencias_cache WHERE idGen = :idGen")
    suspend fun buscarSecuencia(idGen: String): SecuenciaCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarSecuencia(secuencia: SecuenciaCacheEntity)
}