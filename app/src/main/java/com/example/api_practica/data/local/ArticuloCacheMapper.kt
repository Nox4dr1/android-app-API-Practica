package com.example.api_practica.data.local

import com.example.api_practica.model.Articulo
import com.example.api_practica.model.Autor

fun Articulo.aEntidadCache(consulta: String, orden: Int): ArticuloCacheEntity? {
    val doiSeguro = doi?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val primerTitulo = titulos?.firstOrNull()?.takeIf { it.isNotBlank() }
    val primeraRevista = revistas?.firstOrNull()?.takeIf { it.isNotBlank() }
    val autoresTextoGuardado = autoresTexto().takeIf { it != "Sin dato" }
    return ArticuloCacheEntity(
        consulta = consulta,
        doi = doiSeguro,
        orden = orden,
        titulo = primerTitulo,
        editorial = editorial,
        tipo = tipo,
        revista = primeraRevista,
        autores = autoresTextoGuardado
    )
}

fun ArticuloCacheEntity.aArticulo(): Articulo = Articulo(
    doi = doi,
    titulos = listOfNotNull(titulo),
    editorial = editorial,
    tipo = tipo,
    revistas = listOfNotNull(revista),
    autores = autores?.let { listOf(Autor(nombre = it, apellido = null)) } ?: emptyList()
)
