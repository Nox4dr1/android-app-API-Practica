package com.example.api_practica.data.local

import androidx.room.Entity

@Entity(
    tableName = "taxones_cache",
    primaryKeys = ["consulta", "id"]
)
data class TaxonCacheEntity(
    val consulta: String,
    val id: Int,
    val orden: Int,
    val nombreCientifico: String?,
    val nombreComun: String?,
    val rango: String?,
    val observaciones: Int?,
    val urlWikipedia: String?,
    val fotoUrl: String?,
    val fotoAutoria: String?
)
