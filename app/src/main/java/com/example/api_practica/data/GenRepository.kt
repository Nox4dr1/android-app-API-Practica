package com.example.api_practica.data

import com.example.api_practica.data.local.EnsemblCacheDao
import com.example.api_practica.data.local.aEntidadCache
import com.example.api_practica.data.local.aGen
import com.example.api_practica.data.local.aSecuencia
import com.example.api_practica.data.remote.EnsemblApiService
import com.example.api_practica.data.remote.RetrofitClient
import com.example.api_practica.model.Gen
import com.example.api_practica.util.Resultado
import com.example.api_practica.util.llamarApi
import com.example.api_practica.model.Secuencia


interface GenRepository {
    suspend fun obtenerGen(especie: String, simbolo: String): Resultado<Gen>
    suspend fun obtenerSecuenciaCds(idGen: String): Resultado<Secuencia>
}

// Implementación que obtiene el gen desde la API Ensembl.
class GenRepositoryRemoto(
    private val api: EnsemblApiService = RetrofitClient.ensemblApi
) : GenRepository {

    override suspend fun obtenerGen(especie: String, simbolo: String): Resultado<Gen> = llamarApi {
        api.obtenerGen(normalizarEspecie(especie), simbolo.trim(), FORMATO_JSON)
    }


    /** Pide el CDS de todos los transcritos del gen y devuelve el más largo. */
    override suspend fun obtenerSecuenciaCds(idGen: String): Resultado<Secuencia> {
        val resultado = llamarApi {
            api.obtenerSecuencias(idGen, TIPO_CDS, MULTIPLES_SECUENCIAS, FORMATO_JSON)
        }
        return when (resultado) {
            is Resultado.Exito -> resultado.datos.maxByOrNull { it.longitud() }
                ?.let { Resultado.Exito(it) }
                ?: Resultado.Error("Este gen no tiene secuencia codificante (CDS).")
            is Resultado.Error -> resultado
        }
    }

    /** Ensembl espera la especie en minúsculas y con guion bajo: "Homo sapiens" pasa a "homo_sapiens". */
    private fun normalizarEspecie(texto: String): String =
        texto.trim().lowercase().replace(" ", "_")

    private companion object {
        const val FORMATO_JSON = "application/json"
        const val TIPO_CDS = "cds"
        const val MULTIPLES_SECUENCIAS = 1
    }
}
// Repositorio con caché (cache-first): primero busca en Room y, si no está, va a Ensembl y lo guarda.

class GenRepositoryConCache(
    private val dao: EnsemblCacheDao,
    private val remoto: GenRepository = GenRepositoryRemoto()
) : GenRepository {

    override suspend fun obtenerGen(especie: String, simbolo: String): Resultado<Gen> {
        // La clave normalizada "Homo sapiens / brca2" a"homo_sapiens / BRCA2".
        val claveEspecie = especie.trim().lowercase().replace(" ", "_")
        val claveSimbolo = simbolo.trim().uppercase()

        dao.buscarGen(claveEspecie, claveSimbolo)?.let { return Resultado.Exito(it.aGen()) }
        val resultado = remoto.obtenerGen(especie, simbolo)

        if (resultado is Resultado.Exito) {
            dao.insertarGen(resultado.datos.aEntidadCache(claveEspecie, claveSimbolo))
        }
        return resultado
    }
    override suspend fun obtenerSecuenciaCds(idGen: String): Resultado<Secuencia> {

        // 1) ¿Ya está en caché?
        dao.buscarSecuencia(idGen)?.let { return Resultado.Exito(it.aSecuencia()) }

        // 2) No estaba: a la API
        val resultado = remoto.obtenerSecuenciaCds(idGen)


        // 3) Si salió bien, guardar
        if (resultado is Resultado.Exito) {
            dao.insertarSecuencia(resultado.datos.aEntidadCache(idGen))

        }
        return resultado
    }
}
