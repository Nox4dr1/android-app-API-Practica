package com.example.api_practica.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "especies_cache", primaryKeys = ["consulta", "id"])
data class EspecieCacheEntity(
    val consulta: String,
    val id: Long,
    val orden: Int,
    val nombreCientifico: String?,
    val rango: String?,
    val reino: String?,
    val clase: String?,
    val familia: String?
)