package com.ute.techdash.ui.hardware.gps

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UbicacionSedeStateMp(
    val ubicacion: UbicacionSedeDatoMp? = null,
    val rastreando: Boolean = false,
    val error: String? = null,
    val historial: List<UbicacionSedeDatoMp> = emptyList()
)

/**
 * ViewModel para el seguimiento GPS de puntos de acreditación y pabellones (versión _mp).
 */
class UbicacionViewModelMp(
    private val repositorio: LocationRepositoryMp
) : ViewModel() {

    private val _state = MutableStateFlow(UbicacionSedeStateMp())
    val state: StateFlow<UbicacionSedeStateMp> = _state.asStateFlow()

    private var jobRastreo: Job? = null

    fun iniciarRastreo() {
        if (_state.value.rastreando) return
        _state.update { it.copy(rastreando = true, error = null) }

        jobRastreo = viewModelScope.launch {
            try {
                repositorio.ubicacionFlow()
                    .catch { e ->
                        _state.update { it.copy(error = e.message, rastreando = false) }
                    }
                    .collect { ubicacion ->
                        _state.update { estado ->
                            estado.copy(
                                ubicacion = ubicacion,
                                historial = (estado.historial + ubicacion).takeLast(50)
                            )
                        }
                    }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message, rastreando = false) }
            }
        }
    }

    fun detenerRastreo() {
        jobRastreo?.cancel()
        jobRastreo = null
        _state.update { it.copy(rastreando = false) }
    }

    fun limpiarHistorial() {
        _state.update { it.copy(historial = emptyList()) }
    }

    override fun onCleared() {
        super.onCleared()
        detenerRastreo()
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    UbicacionViewModelMp(LocationRepositoryMp(context)) as T
            }
    }
}
