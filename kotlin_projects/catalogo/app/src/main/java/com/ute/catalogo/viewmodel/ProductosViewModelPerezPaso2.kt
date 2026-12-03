// viewmodel/ProductosViewModelPerezPaso2.kt
package com.ute.catalogo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.ProductoApi
import com.ute.catalogo.repository.ProductosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Data class de estado — agrupa todos los campos en un solo objeto
// Facilita actualizaciones atómicas con .update { }
data class EstadoProductos(
    val productos: List<ProductoApi> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val paginaActual: Int = 1,
    val totalItems: Int = 0,
    val busqueda: String = ""
) {
    // Propiedades derivadas — calculadas a partir del estado
    val totalPaginas get() = if (totalItems == 0) 1 else (totalItems + 9) / 10
    val hayMasPaginas get() = paginaActual < totalPaginas
}

class ProductosViewModelPerezPaso2(
    private val repositorio: ProductosRepository = ProductosRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoProductos())
    val estado: StateFlow<EstadoProductos> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar(
        pagina: Int = 1,
        busqueda: String = _estado.value.busqueda
    ) {
        viewModelScope.launch {
            // .update { } modifica el StateFlow de forma atómica
            // Equivale a: _estado.value = _estado.value.copy(cargando = true, ...)
            _estado.update { it.copy(cargando = true, error = null) }

            repositorio.obtenerProductos(
                page = pagina,
                search = busqueda.ifBlank { null }
            ).fold(
                onSuccess = { respuesta ->
                    _estado.update { estado ->
                        estado.copy(
                            cargando = false,
                            productos = respuesta.results,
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
                            error = error.message ?: "Error al conectar con el servidor"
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