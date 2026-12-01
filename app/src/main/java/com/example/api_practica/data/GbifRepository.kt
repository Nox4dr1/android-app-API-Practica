package com.example.api_practica.data

import com.example.api_practica.data.remote.GbifApiService
import com.example.api_practica.model.Especie
import com.example.api_practica.util.Resultado
import com.example.api_practica.util.llamarApi
import com.example.api_practica.data.local.EspecieCacheDao
import com.example.api_practica.data.local.aEntidadCache
import com.example.api_practica.data.local.aEspecie
import com.example.api_practica.data.remote.RetrofitClient

// 1. La interfaz (El contrato)
interface GbifRepository {
    suspend fun buscarEspecies(consulta: String): Resultado<List<Especie>>
}

// 2. La implementación remota (La que realmente va a internet)
class GbifRepositoryRemoto(
    private val api: GbifApiService
) : GbifRepository {
    override suspend fun buscarEspecies(consulta: String): Resultado<List<Especie>> {
        // Reemplazamos el try/catch por llamarApi
        return llamarApi {
            val respuesta = api.buscarEspecies(consulta)
            respuesta.especies ?: emptyList()
        }
    }
}

class GbifRepositoryConCache(
    private val dao: EspecieCacheDao,
    private val remoto: GbifRepository = GbifRepositoryRemoto(RetrofitClient.gbifApi)
) : GbifRepository {

    override suspend fun buscarEspecies(consulta: String): Resultado<List<Especie>> {
        val clave = consulta.trim().lowercase() // Normalizamos la búsqueda

        // 1. Buscar en caché
        val guardados = dao.buscar(clave)
        if (guardados.isNotEmpty()) {
            return Resultado.Exito(guardados.map { it.aEspecie() })
        }

        // 2. Si no está, buscar en internet
        val resultado = remoto.buscarEspecies(consulta)

        // 3. Si se encontró, guardar en caché
        if (resultado is Resultado.Exito) {
            dao.insertarTodos(
                resultado.datos.mapIndexedNotNull { i, especie -> especie.aEntidadCache(clave, i) }
            )
        }
        return resultado
    }
}