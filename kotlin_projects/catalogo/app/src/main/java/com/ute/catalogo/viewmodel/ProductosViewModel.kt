package com.ute.catalogo.viewmodel

// viewmodel/ProductosViewModel.kt
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.Producto
import com.ute.catalogo.model.productosDeMuestra
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductosViewModel : ViewModel() {

    // Estado unificado con UiState (Loading / Success / Error)
    private val _uiState = MutableStateFlow<UiState<List<Producto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Producto>>> = _uiState.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    // Lista completa en memoria — la fuente de verdad local
    private var todosLosProductos: List<Producto> = emptyList()

    init {
        cargarProductos()
    }

    fun cargarProductos(simularError: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            delay(800) // simula latencia de red — en Paso 5 será una llamada real

            if (simularError) {
                _uiState.value = UiState.Error("Error de conexión (simulado)")
                return@launch
            }

            try {
                todosLosProductos = productosDeMuestra
                _uiState.value = UiState.Success(todosLosProductos)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
        val actual = _uiState.value
        if (actual is UiState.Success) {
            _uiState.value = UiState.Success(
                if (query.isBlank()) {
                    todosLosProductos
                } else {
                    todosLosProductos.filter {
                        it.nombre.contains(query, ignoreCase = true) ||
                                it.categoria.contains(query, ignoreCase = true)
                    }
                }
            )
        }
    }

    fun recargar() {
        cargarProductos()
    }
}