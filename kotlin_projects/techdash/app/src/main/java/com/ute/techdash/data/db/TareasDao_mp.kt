package com.ute.techdash.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones reactivas (Flow) y puntuales (suspend) sobre sesiones,
 * salas, acreditaciones de asistentes y control de acceso en eventos (versión _mp).
 */
@Dao
interface TareasDao_mp {

    @Query("SELECT * FROM sesiones_evento_mp ORDER BY nivelSesion DESC, creadaEn DESC")
    fun obtenerTodas(): Flow<List<TareaEntity_mp>>

    @Query("SELECT * FROM sesiones_evento_mp WHERE controlAccesoCerrado = :cerrado ORDER BY nivelSesion DESC, horario ASC")
    fun obtenerPorEstadoAcceso(cerrado: Boolean): Flow<List<TareaEntity_mp>>

    @Query(
        """
        SELECT * FROM sesiones_evento_mp
        WHERE tituloSesion LIKE '%' || :busqueda || '%'
           OR ponente LIKE '%' || :busqueda || '%'
           OR sala LIKE '%' || :busqueda || '%'
        ORDER BY nivelSesion DESC, creadaEn DESC
        """
    )
    fun buscar(busqueda: String): Flow<List<TareaEntity_mp>>

    @Query("SELECT COUNT(*) FROM sesiones_evento_mp WHERE controlAccesoCerrado = 0")
    fun contarSesionesConAccesoAbierto(): Flow<Int>

    @Query("SELECT COALESCE(SUM(asistentesAcreditados), 0) FROM sesiones_evento_mp")
    fun contarTotalAcreditados(): Flow<Int>

    @Query("SELECT COALESCE(SUM(aforoMaximo), 0) FROM sesiones_evento_mp")
    fun contarAforoGlobal(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM sesiones_evento_mp ORDER BY horario ASC")
    fun obtenerSesionesConSala(): Flow<List<TareaConEtiqueta_mp>>

    @Query("SELECT * FROM sesiones_evento_mp WHERE id = :id")
    suspend fun obtenerPorId(id: Int): TareaEntity_mp?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(sesion: TareaEntity_mp): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(sesiones: List<TareaEntity_mp>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarSala(sala: EtiquetaEntity_mp): Long

    @Update
    suspend fun actualizar(sesion: TareaEntity_mp)

    @Query("UPDATE sesiones_evento_mp SET controlAccesoCerrado = :cerrado WHERE id = :id")
    suspend fun toggleControlAcceso(id: Int, cerrado: Boolean)

    @Query("UPDATE sesiones_evento_mp SET asistentesAcreditados = :nuevoConteo WHERE id = :id")
    suspend fun actualizarAcreditados(id: Int, nuevoConteo: Int)

    @Delete
    suspend fun eliminar(sesion: TareaEntity_mp)

    @Query("DELETE FROM sesiones_evento_mp WHERE controlAccesoCerrado = 1")
    suspend fun eliminarSesionesCerradas()

    @Query("DELETE FROM sesiones_evento_mp")
    suspend fun eliminarTodas()
}
