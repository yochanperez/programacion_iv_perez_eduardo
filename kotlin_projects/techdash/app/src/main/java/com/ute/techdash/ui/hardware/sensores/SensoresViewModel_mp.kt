package com.ute.techdash.ui.hardware.sensores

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

data class SensoresAuditorioStateMp(
    val acelerometro: DatoAcelerometroMp? = null,
    val giroscopio: DatoGiroscopioMp? = null,
    val luz: DatoLuzAuditorioMp? = null,
    val activo: Boolean = false
)

/**
 * ViewModel para lectura en tiempo real de sensores ambientales del auditorio
 * y estabilidad de equipo (versión _mp).
 */
class SensoresViewModelMp(
    private val repositorio: SensoresRepositoryMp
) : ViewModel() {

    private val _state = MutableStateFlow(SensoresAuditorioStateMp())
    val state: StateFlow<SensoresAuditorioStateMp> = _state.asStateFlow()

    private var jobs = listOf<Job>()

    fun iniciar() {
        if (_state.value.activo) return
        _state.update { it.copy(activo = true) }

        jobs = listOf(
            viewModelScope.launch {
                repositorio.acelerometroFlow()
                    .catch { }
                    .collect { dato -> _state.update { s -> s.copy(acelerometro = dato) } }
            },
            viewModelScope.launch {
                repositorio.giroscopioFlow()
                    .catch { }
                    .collect { dato -> _state.update { s -> s.copy(giroscopio = dato) } }
            },
            viewModelScope.launch {
                repositorio.luzAmbienteFlow()
                    .catch { }
                    .collect { dato -> _state.update { s -> s.copy(luz = dato) } }
            }
        )
    }

    fun detener() {
        jobs.forEach { it.cancel() }
        jobs = emptyList()
        _state.update { it.copy(activo = false) }
    }

    override fun onCleared() {
        super.onCleared()
        detener()
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SensoresViewModelMp(SensoresRepositoryMp(context)) as T
            }
    }
}
