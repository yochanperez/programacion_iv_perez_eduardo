package com.shopapp.domain.model

data class PaginatedResult<T>(
    val items: List<T>,
    val count: Int,
    val hasNext: Boolean,
)
