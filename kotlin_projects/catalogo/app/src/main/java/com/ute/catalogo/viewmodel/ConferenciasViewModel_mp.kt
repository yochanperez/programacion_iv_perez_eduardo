// viewmodel/ConferenciasViewModel_mp.kt
package com.ute.catalogo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.Conferencia_mp
import com.ute.catalogo.model.conferenciasDeMuestra_mp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConferenciasViewModel_mp : ViewModel() {

    private val _uiState = MutableStateFlow<UiState_mp<List<Conferencia_mp>>>(UiState_mp.Loading)
    val uiState: StateFlow<UiState_mp<List<Conferencia_mp>>> = _uiState.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private var todasLasConferencias: List<Conferencia_mp> = emptyList()

    init {
        cargarConferencias()
    }

    fun cargarConferencias(simularError: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = UiState_mp.Loading
            delay(800)

            if (simularError) {
                _uiState.value = UiState_mp.Error("Error de conexión al sincronizar conferencias (simulado)")
                return@launch
            }

            try {
                todasLasConferencias = conferenciasDeMuestra_mp
                _uiState.value = UiState_mp.Success(todasLasConferencias)
            } catch (e: Exception) {
                _uiState.value = UiState_mp.Error(e.message ?: "Error al cargar la agenda de conferencias")
            }
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query
        val actual = _uiState.value
        if (actual is UiState_mp.Success) {
            _uiState.value = UiState_mp.Success(
                if (query.isBlank()) {
                    todasLasConferencias
                } else {
                    todasLasConferencias.filter {
                        it.tituloCharla.contains(query, ignoreCase = true) ||
                                it.ponente.contains(query, ignoreCase = true) ||
                                it.track.contains(query, ignoreCase = true) ||
                                it.salaAuditorio.contains(query, ignoreCase = true) ||
                                it.tipoPase.contains(query, ignoreCase = true)
                    }
                }
            )
        }
    }

    fun recargar() {
        cargarConferencias()
    }
}