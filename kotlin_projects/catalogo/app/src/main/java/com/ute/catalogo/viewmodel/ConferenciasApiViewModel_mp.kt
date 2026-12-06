package com.ute.catalogo.viewmodel

// viewmodel/ConferenciasApiViewModel_mp.kt
package com.ute.catalogo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.ConferenciaApi_mp
import com.ute.catalogo.repository.ConferenciasRepository_mp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EstadoConferencias_mp(
    val conferencias: List<ConferenciaApi_mp> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val paginaActual: Int = 1,
    val totalItems: Int = 0,
    val busqueda: String = ""
) {
    val totalPaginas get() = if (totalItems == 0) 1 else (totalItems + 9) / 10
    val hayMasPaginas get() = paginaActual < totalPaginas
}

class ConferenciasApiViewModel_mp(
    private val repositorio: ConferenciasRepository_mp = ConferenciasRepository_mp()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoConferencias_mp())
    val estado: StateFlow<EstadoConferencias_mp> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar(
        pagina: Int = 1,
        busqueda: String = _estado.value.busqueda
    ) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }

            repositorio.obtenerConferencias(
                page = pagina,
                search = busqueda.ifBlank { null }
            ).fold(
                onSuccess = { respuesta ->
                    _estado.update { actual ->
                        actual.copy(
                            cargando = false,
                            conferencias = respuesta.results,
                            totalItems = respuesta.count,
                            paginaActual = pagina,
                            busqueda = busqueda
                        )
                    }
                },
                onFailure = { error ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            error = error.message ?: "Error al conectar con el servidor de conferencias"
                        )
                    }
                }
            )
        }
    }

    fun buscar(query: String) {
        cargar(pagina = 1, busqueda = query)
    }

    fun paginaSiguiente() {
        if (_estado.value.hayMasPaginas) {
            cargar(pagina = _estado.value.paginaActual + 1)
        }
    }

    fun paginaAnterior() {
        if (_estado.value.paginaActual > 1) {
            cargar(pagina = _estado.value.paginaActual - 1)
        }
    }

    fun recargar() {
        cargar(pagina = 1)
    }
}