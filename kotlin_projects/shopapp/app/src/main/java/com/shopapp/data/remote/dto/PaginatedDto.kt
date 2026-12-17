package com.shopapp.data.remote.dto

data class PaginatedDto<T>(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<T> = emptyList(),
)
