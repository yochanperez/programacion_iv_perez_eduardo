package com.ute.techdash.ui.tareas

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.techdash.data.db.AppDatabase_mp
import com.ute.techdash.data.db.TareaEntity_mp
import com.ute.techdash.data.db.TareasRepository_mp
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SesionesUiState_mp(
    val sesiones: List<TareaEntity_mp> = emptyList(),
    val sesionesAbiertas: Int = 0,
    val totalAcreditados: Int = 0,
    val aforoGlobal: Int = 0,
    val busqueda: String = "",
    val filtro: FiltroSesiones_mp = FiltroSesiones_mp.TODAS
)

enum class FiltroSesiones_mp { TODAS, ACCESO_ABIERTO, AFORO_CERRADO }

/**
 * ViewModel para la gestión de sesiones, ponencias, aforos y control de acceso
 * en conferencias usando [TareasRepository_mp] (versión _mp).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TareasViewModel_mp(
    private val repositorio: TareasRepository_mp
) : ViewModel() {

    private val _filtro = MutableStateFlow(FiltroSesiones_mp.TODAS)
    private val _busqueda = MutableStateFlow("")

    val uiState: StateFlow<SesionesUiState_mp> = combine(
        _filtro,
        _busqueda,
        repositorio.contadorAccesoAbierto,
        repositorio.totalAsistentesAcreditados,
        repositorio.aforoGlobalEvento
    ) { filtro, busqueda, abiertas, acreditados, aforoGlobal ->
        EstadoCabeceraMp(filtro, busqueda, abiertas, acreditados, aforoGlobal)
    }.flatMapLatest { cabecera ->
        val flujoDatos = when {
            cabecera.busqueda.isNotBlank() -> repositorio.buscar(cabecera.busqueda)
            cabecera.filtro == FiltroSesiones_mp.ACCESO_ABIERTO ->
                repositorio.sesionesAccesoAbierto
            cabecera.filtro == FiltroSesiones_mp.AFORO_CERRADO ->
                repositorio.todasLasSesiones.map { lista ->
                    lista.filter { it.controlAccesoCerrado }
                }
            else -> repositorio.todasLasSesiones
        }
        flujoDatos.map { sesiones ->
            SesionesUiState_mp(
                sesiones = sesiones,
                sesionesAbiertas = cabecera.abiertas,
                totalAcreditados = cabecera.acreditados,
                aforoGlobal = cabecera.aforoGlobal,
                busqueda = cabecera.busqueda,
                filtro = cabecera.filtro
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SesionesUiState_mp()
    )

    fun setBusqueda(query: String) {
        _busqueda.value = query
    }

    fun setFiltro(filtro: FiltroSesiones_mp) {
        _filtro.value = filtro
    }

    fun agregarSesion(
        tituloSesion: String,
        ponente: String = "",
        sala: String = "Auditorio Principal",
        horario: String = "09:00 - 10:00",
        aforoMaximo: Int = 100,
        nivelSesion: Int = 1
    ) {
        if (tituloSesion.isBlank()) return
        viewModelScope.launch {
            repositorio.agregarSesion(
                tituloSesion = tituloSesion,
                ponente = ponente,
                sala = sala,
                horario = horario,
                aforoMaximo = aforoMaximo,
                nivelSesion = nivelSesion
            )
        }
    }

    fun toggleControlAcceso(sesion: TareaEntity_mp) {
        viewModelScope.launch { repositorio.toggleControlAcceso(sesion) }
    }

    fun acreditarIngreso(sesion: TareaEntity_mp, cantidad: Int = 1) {
        viewModelScope.launch { repositorio.acreditarIngreso(sesion, cantidad) }
    }

    fun registrarSalida(sesion: TareaEntity_mp, cantidad: Int = 1) {
        viewModelScope.launch { repositorio.registrarSalida(sesion, cantidad) }
    }

    fun eliminar(sesion: TareaEntity_mp) {
        viewModelScope.launch { repositorio.eliminar(sesion) }
    }

    fun eliminarSesionesCerradas() {
        viewModelScope.launch { repositorio.eliminarSesionesCerradas() }
    }

    private data class EstadoCabeceraMp(
        val filtro: FiltroSesiones_mp,
        val busqueda: String,
        val abiertas: Int,
        val acreditados: Int,
        val aforoGlobal: Int
    )

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = AppDatabase_mp.getInstance(context)
                    return TareasViewModel_mp(TareasRepository_mp(db.tareasDaoMp())) as T
                }
            }
    }
}
