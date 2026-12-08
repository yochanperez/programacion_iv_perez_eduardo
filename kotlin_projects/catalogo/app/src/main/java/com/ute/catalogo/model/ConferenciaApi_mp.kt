package com.ute.catalogo.model

data class ConferenciaApi_mp(
    val id: Int,
    val name: String,
    val category_name: String,
    val price: String,
    val stock: Int,
    val url_image: String,
    val is_active: Boolean
)

data class RespuestaConferenciasApi_mp(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<ConferenciaApi_mp>
)