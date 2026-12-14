package com.ute.techdash.data.db

import kotlinx.coroutines.flow.Flow

/**
 * Repositorio para gestión de sesiones de conferencias, control de aforos
 * y registro de acreditaciones en puerta (versión _mp).
 */
class TareasRepository_mp(private val dao: TareasDao_mp) {

    val todasLasSesiones: Flow<List<TareaEntity_mp>>      = dao.obtenerTodas()
    val sesionesAccesoAbierto: Flow<List<TareaEntity_mp>> = dao.obtenerPorEstadoAcceso(false)
    val contadorAccesoAbierto: Flow<Int>                  = dao.contarSesionesConAccesoAbierto()
    val totalAsistentesAcreditados: Flow<Int>             = dao.contarTotalAcreditados()
    val aforoGlobalEvento: Flow<Int>                      = dao.contarAforoGlobal()

    fun buscar(query: String): Flow<List<TareaEntity_mp>> = dao.buscar(query)

    suspend fun agregarSesion(
        tituloSesion: String,
        ponente: String,
        sala: String,
        horario: String,
        aforoMaximo: Int,
        nivelSesion: Int = 1
    ): Long {
        val aforoValidado = aforoMaximo.coerceIn(5, 5_000)
        return dao.insertar(
            TareaEntity_mp(
                tituloSesion          = tituloSesion.trim(),
                ponente               = ponente.trim().ifBlank { "Ponente por confirmar" },
                sala                  = sala.trim().ifBlank { "Auditorio Principal" },
                horario               = horario.trim().ifBlank { "Por asignar" },
                aforoMaximo           = aforoValidado,
                asistentesAcreditados = 0,
                controlAccesoCerrado  = false,
                nivelSesion           = nivelSesion.coerceIn(1, 3)
            )
        )
    }

    suspend fun toggleControlAcceso(sesion: TareaEntity_mp) {
        dao.toggleControlAcceso(sesion.id, !sesion.controlAccesoCerrado)
    }

    /**
     * Registra el ingreso (check-in) de asistentes acreditados respetando el aforo máximo
     * y verificando que el control de acceso de la sala esté abierto.
     */
    suspend fun acreditarIngreso(sesion: TareaEntity_mp, cantidad: Int = 1) {
        if (sesion.controlAccesoCerrado) return
        val nuevoConteo = (sesion.asistentesAcreditados + cantidad)
            .coerceIn(0, sesion.aforoMaximo)
        dao.actualizarAcreditados(sesion.id, nuevoConteo)
    }

    /**
     * Registra la salida de un asistente de la sala para liberar cupo de aforo en vivo.
     */
    suspend fun registrarSalida(sesion: TareaEntity_mp, cantidad: Int = 1) {
        val nuevoConteo = (sesion.asistentesAcreditados - cantidad).coerceAtLeast(0)
        dao.actualizarAcreditados(sesion.id, nuevoConteo)
    }

    suspend fun actualizar(sesion: TareaEntity_mp) = dao.actualizar(sesion)

    suspend fun eliminar(sesion: TareaEntity_mp) = dao.eliminar(sesion)

    suspend fun eliminarSesionesCerradas() = dao.eliminarSesionesCerradas()
}
