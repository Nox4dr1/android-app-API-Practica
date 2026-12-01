package com.example.api_practica.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoGenDao {

    @Query("SELECT * FROM genes_favoritos ORDER BY guardadoEn DESC")
    fun observarFavoritos(): Flow<List<FavoritoGenEntity>>

    @Query("SELECT id FROM genes_favoritos")
    fun observarIdsFavoritos(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoGenEntity)

    @Query("DELETE FROM genes_favoritos WHERE id = :id")
    suspend fun eliminar(id: String)
}