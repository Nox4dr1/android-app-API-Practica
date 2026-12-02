package com.example.api_practica.data.local

import com.example.api_practica.model.Taxon
import com.example.api_practica.model.Foto

fun Taxon.aEntidadCache(
    consulta: String,
    orden: Int
): TaxonCacheEntity? {

    val idSeguro = id ?: return null

    return TaxonCacheEntity(
        consulta = consulta,
        id = idSeguro,
        orden = orden,
        nombreCientifico = nombreCientifico,
        nombreComun = nombreComun,
        rango = rango,
        observaciones = observaciones,
        urlWikipedia = urlWikipedia,
        fotoUrl = foto?.urlMediana,
        fotoAutoria = foto?.autoria
    )
}

fun TaxonCacheEntity.aTaxon(): Taxon = Taxon(
    id = id,
    nombreCientifico = nombreCientifico,
    nombreComun = nombreComun,
    rango = rango,
    observaciones = observaciones,
    urlWikipedia = urlWikipedia,
    foto = if (fotoUrl != null || fotoAutoria != null) {
        Foto(
            urlMediana = fotoUrl,
            autoria = fotoAutoria
        )
    } else {
        null
    }
)
