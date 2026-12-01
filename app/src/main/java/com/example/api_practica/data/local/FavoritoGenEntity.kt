package com.example.api_practica.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

//Un gen guardado como favorito (tabla "genes_favoritos")
@Entity(tableName = "genes_favoritos")
data class FavoritoGenEntity(
    @PrimaryKey val id: String,
    val simbolo: String?,
    val descripcion: String?,
    val especie: String?,
    val tipoBiologico: String?,
    val cromosoma: String?,
    val inicio: Long?,
    val fin: Long?,
    val hebra: Int?,
    val ensamblaje: String?,
    val guardadoEn: Long = System.currentTimeMillis()
)