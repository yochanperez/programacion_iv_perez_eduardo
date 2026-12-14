package com.ute.techdash.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Entidad Room para la gestión de sesiones, ponencias, aforos y control de acceso
 * en eventos y conferencias (versión _mp).
 *
 * nivelSesion: 1 = Charla Estándar, 2 = Taller Técnico (Workshop), 3 = Keynote / Sala VIP
 */
@Entity(tableName = "sesiones_evento_mp")
data class TareaEntity_mp(
    @PrimaryKey(autoGenerate = true)
    val id:                    Int     = 0,
    val tituloSesion:          String,
    val ponente:               String  = "",
    val sala:                  String  = "Auditorio Principal",
    val horario:               String  = "09:00 - 10:00",
    val aforoMaximo:           Int     = 100,
    val asistentesAcreditados: Int     = 0,
    val controlAccesoCerrado:  Boolean = false,
    val nivelSesion:           Int     = 1,
    val creadaEn:              Long    = System.currentTimeMillis()
) {
    val porcentajeOcupacion: Float
        get() = if (aforoMaximo > 0) {
            (asistentesAcreditados.toFloat() / aforoMaximo.toFloat()).coerceIn(0f, 1f)
        } else 0f

    val cuposDisponibles: Int
        get() = (aforoMaximo - asistentesAcreditados).coerceAtLeast(0)

    val aforoCritico: Boolean
        get() = porcentajeOcupacion >= 0.85f

    val salaCompleta: Boolean
        get() = asistentesAcreditados >= aforoMaximo

    val etiquetaNivel: String
        get() = when (nivelSesion) {
            3    -> "Keynote VIP"
            2    -> "Workshop"
            else -> "Ponencia"
        }
}

/**
 * Entidad Room que representa las salas físicas o pabellones del centro de convenciones.
 */
@Entity(tableName = "salas_evento_mp")
data class EtiquetaEntity_mp(
    @PrimaryKey(autoGenerate = true)
    val id:             Int    = 0,
    val nombreSala:     String,
    val capacidadTotal: Int    = 120,
    val ubicacionPiso:  String = "Planta Baja",
    val colorHex:       String = "#1565C0"
)

/**
 * Proyección relacional (JOIN): sesión de conferencia vinculada con los datos de su sala.
 */
data class TareaConEtiqueta_mp(
    @Embedded val sesion: TareaEntity_mp,
    @Relation(
        parentColumn = "sala",
        entityColumn = "nombreSala"
    )
    val salaDetalle: EtiquetaEntity_mp?
)
