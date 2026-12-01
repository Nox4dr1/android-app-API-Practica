package com.example.api_practica.ui.genes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api_practica.data.FavoritosGenRepository
import com.example.api_practica.data.GenRepository
import com.example.api_practica.data.GenRepositoryConCache
import com.example.api_practica.data.GenRepositoryRemoto
import com.example.api_practica.data.local.AppDatabase
import com.example.api_practica.model.Gen
import com.example.api_practica.model.Secuencia
import com.example.api_practica.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn


data class GenesUiState(
    val gen: Gen? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val secuencia: Secuencia? = null,
    val cargandoSecuencia: Boolean = false,
    val errorSecuencia: String? = null,
    val esFavorito: Boolean = false
)

// Guarda el estado de la pantalla de genes y sobrevive a la rotación.
// Recibe los eventos de la vista (buscar, ver secuencia) y decide qué hacer.

class GenesViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio: GenRepository = GenRepositoryConCache(
        AppDatabase.obtener(application).ensemblCacheDao()
    )
    private val favoritos = FavoritosGenRepository(
        AppDatabase.obtener(application).favoritoGen()
    )

    private val _uiState = MutableStateFlow(GenesUiState())

    /** Une el estado de la búsqueda con los ids favoritos de Room. */
    val uiState: StateFlow<GenesUiState> =
        combine(_uiState, favoritos.observarIds()) { estado, ids ->
            val id = estado.gen?.id
            estado.copy(esFavorito = id != null && id in ids)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GenesUiState())

    // Genes favoritos, del más reciente al más antiguo. */
    val favoritosLista: StateFlow<List<Gen>> =
        favoritos.observarFavoritos()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Evento de la vista: el usuario tocó un favorito. Se muestra desde Room, sin llamar a la API. */
    fun mostrarFavorito(gen: Gen) {
        _uiState.update { it.copy(gen = gen, error = null, secuencia = null, errorSecuencia = null) }
    }

    /** Evento de la vista: el usuario tocó "Buscar gen". Si no escribe especie, se busca en humano. */
    fun buscar(especie: String, simbolo: String) {
        if (simbolo.isBlank()) {
            _uiState.update { it.copy(error = "Escribe el símbolo del gen") }
            return
        }
        val especieBuscada = especie.ifBlank { ESPECIE_POR_DEFECTO }
        viewModelScope.launch {
            // Al buscar un gen nuevo se borra la secuencia del gen anterior.
            _uiState.update {
                it.copy(cargando = true, error = null, secuencia = null, errorSecuencia = null)
            }
            when (val resultado = repositorio.obtenerGen(especieBuscada, simbolo)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(gen = resultado.datos, cargando = false)
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(gen = null, error = resultado.mensaje, cargando = false)
                }
            }
        }
    }

    /** Evento de la vista: el usuario tocó "Ver secuencia (CDS)". */
    fun verSecuencia() {
        val idGen = _uiState.value.gen?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoSecuencia = true, errorSecuencia = null) }
            when (val resultado = repositorio.obtenerSecuenciaCds(idGen)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(secuencia = resultado.datos, cargandoSecuencia = false)
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(errorSecuencia = resultado.mensaje, cargandoSecuencia = false)
                }
            }
        }
    }

    /** Evento de la vista: el usuario tocó el corazón. */
    fun alternarFavorito() {
        val gen = _uiState.value.gen ?: return
        val id = gen.id ?: return
        viewModelScope.launch {
            if (uiState.value.esFavorito) favoritos.quitar(id) else favoritos.agregar(gen)
        }
    }

    private companion object {
        const val ESPECIE_POR_DEFECTO = "homo_sapiens"
    }
}
