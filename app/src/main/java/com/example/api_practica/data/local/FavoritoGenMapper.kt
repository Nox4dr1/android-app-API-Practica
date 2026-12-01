package com.example.api_practica.data.local

import com.example.api_practica.model.Gen

//Gen  se guarda en fila de favoritos. Devuelve null sino trae id, porque no puede ser clave.

fun Gen.aFavoritoEntity(): FavoritoGenEntity? {
    val idGen = id ?: return null
    return FavoritoGenEntity(
        id = idGen,
        simbolo = simbolo,
        descripcion = descripcion,
        especie = especie,
        tipoBiologico = tipoBiologico,
        cromosoma = cromosoma,
        inicio = inicio,
        fin = fin,
        hebra = hebra,
        ensamblaje = ensamblaje
    )
}

fun FavoritoGenEntity.aGen(): Gen = Gen(
    id,
    simbolo,
    descripcion,
    especie,
    tipoBiologico,
    cromosoma,
    inicio,
    fin,
    hebra,
    ensamblaje)