package com.ute.techdash.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Instancia DataStore independiente para la configuración del staff de eventos (_mp)
val Context.dataStoreMp: DataStore<Preferences> by preferencesDataStore(
    name = "preferencias_eventos_conferencias_mp"
)

object PreferenciasKeys_mp {
    val MODO_AUDITORIO_OSCURO = booleanPreferencesKey("modo_auditorio_oscuro")
    val NOMBRE_COORDINADOR    = stringPreferencesKey("nombre_coordinador_acceso")
    val PUERTA_SALA_ASIGNADA  = stringPreferencesKey("puerta_sala_asignada")
    val TAMANO_FUENTE_GAFETE  = intPreferencesKey("tamano_fuente_gafete")
    val UMBRAL_ALERTA_AFORO   = intPreferencesKey("umbral_alerta_aforo")
    val PRIMERA_GUARDIA       = booleanPreferencesKey("primera_guardia_evento")
    val CREDENCIAL_STAFF      = stringPreferencesKey("credencial_turno_staff")
}

/**
 * Repositorio DataStore para persistir la configuración operativa del coordinador
 * de acreditación, puerta asignada, modo oscuro de auditorio y alertas de aforo (versión _mp).
 */
class PreferenciasRepository_mp(private val context: Context) {

    // ── Flujos reactivos de lectura ──────────────────────────────────────

    val modoAuditorioOscuro: Flow<Boolean> = context.dataStoreMp.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys_mp.MODO_AUDITORIO_OSCURO] ?: false }

    val nombreCoordinador: Flow<String> = context.dataStoreMp.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys_mp.NOMBRE_COORDINADOR] ?: "" }

    val puertaSalaAsignada: Flow<String> = context.dataStoreMp.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            prefs[PreferenciasKeys_mp.PUERTA_SALA_ASIGNADA] ?: "Puerta Norte - Auditorio Magna A"
        }

    val tamanioFuenteGafete: Flow<Int> = context.dataStoreMp.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys_mp.TAMANO_FUENTE_GAFETE] ?: 16 }

    val umbralAlertaAforo: Flow<Int> = context.dataStoreMp.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys_mp.UMBRAL_ALERTA_AFORO] ?: 85 }

    val esPrimeraGuardia: Flow<Boolean> = context.dataStoreMp.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys_mp.PRIMERA_GUARDIA] ?: true }

    val credencialStaff: Flow<String?> = context.dataStoreMp.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[PreferenciasKeys_mp.CREDENCIAL_STAFF] }

    // ── Operaciones transaccionales de escritura ─────────────────────────

    suspend fun setModoAuditorioOscuro(activo: Boolean) {
        context.dataStoreMp.edit { prefs ->
            prefs[PreferenciasKeys_mp.MODO_AUDITORIO_OSCURO] = activo
        }
    }

    suspend fun guardarPerfilCoordinador(nombre: String, puertaAsignada: String, codigoStaff: String) {
        context.dataStoreMp.edit { prefs ->
            prefs[PreferenciasKeys_mp.NOMBRE_COORDINADOR]   = nombre.trim()
            prefs[PreferenciasKeys_mp.PUERTA_SALA_ASIGNADA] = puertaAsignada.trim()
            if (codigoStaff.isNotBlank()) {
                prefs[PreferenciasKeys_mp.CREDENCIAL_STAFF] = codigoStaff.trim()
            }
        }
    }

    suspend fun setTamanioFuenteGafete(tamano: Int) {
        context.dataStoreMp.edit { prefs ->
            prefs[PreferenciasKeys_mp.TAMANO_FUENTE_GAFETE] = tamano.coerceIn(12, 24)
        }
    }

    suspend fun setUmbralAlertaAforo(porcentaje: Int) {
        context.dataStoreMp.edit { prefs ->
            prefs[PreferenciasKeys_mp.UMBRAL_ALERTA_AFORO] = porcentaje.coerceIn(50, 100)
        }
    }

    suspend fun marcarPrimeraGuardiaCompletada() {
        context.dataStoreMp.edit { prefs ->
            prefs[PreferenciasKeys_mp.PRIMERA_GUARDIA] = false
        }
    }

    suspend fun finalizarTurnoStaff() {
        context.dataStoreMp.edit { prefs ->
            prefs.remove(PreferenciasKeys_mp.CREDENCIAL_STAFF)
            prefs.remove(PreferenciasKeys_mp.NOMBRE_COORDINADOR)
        }
    }

    suspend fun limpiarTodo() {
        context.dataStoreMp.edit { it.clear() }
    }
}
