package com.example.api_practica.data.local

import androidx.room.Entity

@Entity(tableName = "articulos_cache", primaryKeys = ["consulta", "doi"])
data class ArticuloCacheEntity(
    val consulta: String,
    val doi: String,
    val orden: Int,
    val titulo: String?,
    val editorial: String?,
    val tipo: String?,
    val revista: String?,
    val autores: String?
)
