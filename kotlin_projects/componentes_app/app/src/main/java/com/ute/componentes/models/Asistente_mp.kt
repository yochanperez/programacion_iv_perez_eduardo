package com.ute.componentes.models

data class Asistente_mp(
    val id: Int,
    val nombre: String,
    val email: String,
    val codigoTicket: String,
    val confirmado: Boolean = false
)

// Lista de muestra para Gestión de Eventos y Conferencias (_mp)
val asistentesDeMuestra_mp = listOf(
    Asistente_mp(1, "Dra. Ana García (Keynote IA)", "ana.garcia@confute.ec", "CONF-2026-001", confirmado = true),
    Asistente_mp(2, "Ing. Luis Martínez (Cloud)", "luis.martinez@confute.ec", "CONF-2026-002", confirmado = false),
    Asistente_mp(3, "MSc. María López (Seguridad)", "maria.lopez@confute.ec", "CONF-2026-003", confirmado = true),
    Asistente_mp(4, "Carlos Ruiz (Asistente VIP)", "carlos.ruiz@confute.ec", "CONF-2026-004", confirmado = false),
    Asistente_mp(5, "Sofía Torres (Ponente Mobile)", "sofia.torres@confute.ec", "CONF-2026-005", confirmado = true),
    Asistente_mp(6, "Pedro Mora (Track DevOps)", "pedro.mora@confute.ec", "CONF-2026-006", confirmado = false),
    Asistente_mp(7, "Elena Vega (Moderadora Sala A)", "elena.vega@confute.ec", "CONF-2026-007", confirmado = true),
    Asistente_mp(8, "Diego Paz (Taller Kotlin)", "diego.paz@confute.ec", "CONF-2026-008", confirmado = false)
)