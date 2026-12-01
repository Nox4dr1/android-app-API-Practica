package com.example.api_practica.data

import com.example.api_practica.data.local.FavoritoGenDao
import com.example.api_practica.data.local.aFavoritoEntity
import com.example.api_practica.data.local.aGen
import com.example.api_practica.model.Gen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosGenRepository(private val dao: FavoritoGenDao) {

    fun observarFavoritos(): Flow<List<Gen>> =
        dao.observarFavoritos().map { lista -> lista.map { it.aGen() } }

    fun observarIds(): Flow<Set<String>> =
        dao.observarIdsFavoritos().map { it.toSet() }

    suspend fun agregar(gen: Gen) {
        gen.aFavoritoEntity()?.let { dao.insertar(it)}
    }

    suspend fun quitar(id: String) = dao.eliminar(id)
}