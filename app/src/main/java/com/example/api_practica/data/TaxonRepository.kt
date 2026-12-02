package com.example.api_practica.data

import com.example.api_practica.data.remote.INaturalistApiService
import com.example.api_practica.data.remote.RetrofitClient
import com.example.api_practica.model.Taxon
import com.example.api_practica.util.Resultado
import com.example.api_practica.util.llamarApi
import com.example.api_practica.data.local.TaxonCacheDao
import com.example.api_practica.data.local.aEntidadCache
import com.example.api_practica.data.local.aTaxon

interface TaxonRepository {

    suspend fun buscarTaxones(
        consulta: String
    ): Resultado<List<Taxon>>

}

class TaxonRepositoryRemoto(
    private val api: INaturalistApiService =
        RetrofitClient.iNaturalistApi
) : TaxonRepository {

    override suspend fun buscarTaxones(
        consulta: String
    ): Resultado<List<Taxon>> = llamarApi {

        api.buscarTaxones(
            consulta.trim(),
            "es"
        ).taxones ?: emptyList()

    }
}
class TaxonRepositoryConCache(
    private val dao: TaxonCacheDao,
    private val remoto: TaxonRepository = TaxonRepositoryRemoto()
) : TaxonRepository {

    override suspend fun buscarTaxones(
        consulta: String
    ): Resultado<List<Taxon>> {

        val clave = consulta.trim().lowercase()

        val guardados = dao.buscar(clave)

        if (guardados.isNotEmpty()) {
            return Resultado.Exito(
                guardados.map { it.aTaxon() }
            )
        }

        val resultado = remoto.buscarTaxones(consulta)

        if (resultado is Resultado.Exito) {
            dao.insertarTodos(
                resultado.datos.mapIndexedNotNull { i, t ->
                    t.aEntidadCache(clave, i)
                }
            )
        }

        return resultado
    }
}

