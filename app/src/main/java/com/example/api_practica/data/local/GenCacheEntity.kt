package com.example.api_practica.data.local

import androidx.room.Entity

@Entity(
    tableName = "genes_cache",
    primaryKeys = ["consultaEspecie", "consultaSimbolo"]
)
data class GenCacheEntity(
    val consultaEspecie: String,   // ej. "homo_sapiens" (lo que se buscó, normalizado)
    val consultaSimbolo: String,   // ej. "BRCA2"
    val id: String?,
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