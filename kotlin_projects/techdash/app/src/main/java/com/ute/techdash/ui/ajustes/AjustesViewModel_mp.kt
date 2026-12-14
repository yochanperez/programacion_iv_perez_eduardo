package com.ute.techdash.ui.ajustes

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ute.techdash.utils.PreferenciasRepository_mp
import kotlinx.coroutines.launch

/**
 * ViewModel de configuración operativa para coordinadores de sala,
 * puerta asignada, modo oscuro de auditorio y umbral de alerta de aforo (versión _mp).
 */
class AjustesViewModel_mp(
    private val repositorio: PreferenciasRepository_mp
) : ViewModel() {

    val modoAuditorioOscuro by lazy { repositorio.modoAuditorioOscuro }
    val nombreCoordinador by lazy { repositorio.nombreCoordinador }
    val puertaSalaAsignada by lazy { repositorio.puertaSalaAsignada }
    val tamanioFuenteGafete by lazy { repositorio.tamanioFuenteGafete }
    val umbralAlertaAforo by lazy { repositorio.umbralAlertaAforo }
    val credencialStaff by lazy { repositorio.credencialStaff }

    fun toggleModoAuditorioOscuro(activo: Boolean) {
        viewModelScope.launch { repositorio.setModoAuditorioOscuro(activo) }
    }

    fun guardarPerfilCoordinador(nombre: String, puerta: String, codigoStaff: String) {
        viewModelScope.launch {
            repositorio.guardarPerfilCoordinador(nombre, puerta, codigoStaff)
        }
    }

    fun actualizarFuenteGafete(tamano: Int) {
        viewModelScope.launch { repositorio.setTamanioFuenteGafete(tamano) }
    }

    fun actualizarUmbralAforo(porcentaje: Int) {
        viewModelScope.launch { repositorio.setUmbralAlertaAforo(porcentaje) }
    }

    fun finalizarTurno() {
        viewModelScope.launch { repositorio.finalizarTurnoStaff() }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AjustesViewModel_mp(PreferenciasRepository_mp(context)) as T
            }
    }
}
