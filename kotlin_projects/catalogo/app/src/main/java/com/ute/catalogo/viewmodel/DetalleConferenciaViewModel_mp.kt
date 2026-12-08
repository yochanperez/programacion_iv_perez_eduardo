// viewmodel/DetalleConferenciaViewModel_mp.kt
package com.ute.catalogo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.catalogo.model.Conferencia_mp
import com.ute.catalogo.model.conferenciasDeMuestra_mp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetalleConferenciaViewModel_mp(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val conferenciaId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow<UiState_mp<Conferencia_mp>>(UiState_mp.Loading)
    val uiState: StateFlow<UiState_mp<Conferencia_mp>> = _uiState.asStateFlow()

    init { cargarDetalle() }

    private fun cargarDetalle() {
        viewModelScope.launch {
            _uiState.value = UiState_mp.Loading
            delay(400)
            val conferencia = conferenciasDeMuestra_mp.find { it.id == conferenciaId }
            _uiState.value = if (conferencia != null) {
                UiState_mp.Success(conferencia)
            } else {
                UiState_mp.Error("Conferencia #$conferenciaId no encontrada en la agenda")
            }
        }
    }
}