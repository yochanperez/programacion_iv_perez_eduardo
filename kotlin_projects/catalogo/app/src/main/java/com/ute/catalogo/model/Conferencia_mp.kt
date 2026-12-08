package com.ute.catalogo.model

data class Conferencia_mp(
    val id: Int,
    val tituloCharla: String,
    val ponente: String,
    val track: String,
    val salaAuditorio: String,
    val horario: String,
    val tipoPase: String,
    val precioTicket: Double,
    val cuposDisponibles: Int,
    val aforoMaximo: Int,
    val asistentesRegistrados: Int
)

val conferenciasDeMuestra_mp = listOf(
    Conferencia_mp(
        id = 1,
        tituloCharla = "Arquitectura de Eventos y Microservicios",
        ponente = "Dra. Valeria Sosa",
        track = "Arquitectura",
        salaAuditorio = "Auditorio Principal",
        horario = "09:00 - 10:30",
        tipoPase = "VIP",
        precioTicket = 45.0,
        cuposDisponibles = 28,
        aforoMaximo = 150,
        asistentesRegistrados = 122
    ),
    Conferencia_mp(
        id = 2,
        tituloCharla = "Seguridad en Congresos y Control de Acceso",
        ponente = "Ing. Andrés Paredes",
        track = "Ciberseguridad",
        salaAuditorio = "Sala B-201",
        horario = "10:45 - 12:15",
        tipoPase = "General",
        precioTicket = 30.0,
        cuposDisponibles = 14,
        aforoMaximo = 80,
        asistentesRegistrados = 66
    ),
    Conferencia_mp(
        id = 3,
        tituloCharla = "IA Aplicada a Operaciones de Eventos",
        ponente = "Mgtr. Camila Mendoza",
        track = "Inteligencia Artificial",
        salaAuditorio = "Auditorio Principal",
        horario = "14:00 - 15:30",
        tipoPase = "VIP",
        precioTicket = 55.0,
        cuposDisponibles = 0,
        aforoMaximo = 150,
        asistentesRegistrados = 150
    ),
    Conferencia_mp(
        id = 4,
        tituloCharla = "Gestión de Tickets, Aforos y Experiencia Asistente",
        ponente = "Ing. Diego Herrera",
        track = "Operaciones",
        salaAuditorio = "Sala A-104",
        horario = "15:45 - 17:00",
        tipoPase = "General",
        precioTicket = 25.0,
        cuposDisponibles = 35,
        aforoMaximo = 100,
        asistentesRegistrados = 65
    )
)