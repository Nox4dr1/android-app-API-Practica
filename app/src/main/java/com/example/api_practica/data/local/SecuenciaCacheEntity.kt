package com.example.api_practica.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "secuencias_cache")
data class SecuenciaCacheEntity(
    @PrimaryKey val idGen: String,
    val idTranscrito: String?,
    val bases: String?,
    val molecula: String?
)
