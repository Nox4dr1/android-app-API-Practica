package com.example.api_practica.data.local

import com.example.api_practica.model.Especie

fun Especie.aEntidadCache(consulta: String, orden: Int): EspecieCacheEntity? {
    val idSeguro = id ?: return null // Si no hay id, no se puede guardar
    return EspecieCacheEntity(
        consulta = consulta,
        id = idSeguro,
        orden = orden,
        nombreCientifico = nombreCientifico,
        rango = rango,
        reino = reino,
        clase = clase,
        familia = familia
    )
}

fun EspecieCacheEntity.aEspecie(): Especie = Especie(
    id = id,
    nombreCientifico = nombreCientifico,
    rango = rango,
    reino = reino,
    clase = clase,
    familia = familia
)