package com.example.api_practica.data.local

import com.example.api_practica.model.Gen
import com.example.api_practica.model.Secuencia

fun Gen.aEntidadCache(especie: String, simbolo: String): GenCacheEntity = GenCacheEntity(
    consultaEspecie = especie,
    consultaSimbolo = simbolo,
    id = id,
    simbolo = this.simbolo,
    descripcion = descripcion,
    especie = this.especie,
    tipoBiologico = tipoBiologico,
    cromosoma = cromosoma,
    inicio = inicio,
    fin = fin,
    hebra = hebra,
    ensamblaje = ensamblaje,
)

fun GenCacheEntity.aGen(): Gen = Gen(
    id = id,
    simbolo = simbolo,
    descripcion = descripcion,
    especie = especie,
    tipoBiologico = tipoBiologico,
    cromosoma = cromosoma,
    inicio = inicio,
    fin = fin,
    hebra = hebra,
    ensamblaje = ensamblaje,
)

fun Secuencia.aEntidadCache(idGen: String): SecuenciaCacheEntity = SecuenciaCacheEntity(
    idGen = idGen,
    idTranscrito = idTranscrito,
    bases = bases,
    molecula = molecula
)

fun SecuenciaCacheEntity.aSecuencia(): Secuencia = Secuencia(
    idTranscrito = idTranscrito,
    bases = bases,
    molecula = molecula
)