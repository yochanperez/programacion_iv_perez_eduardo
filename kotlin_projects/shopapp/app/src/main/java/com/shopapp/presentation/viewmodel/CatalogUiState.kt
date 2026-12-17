package com.shopapp.presentation.viewmodel

import com.shopapp.domain.model.Category
import com.shopapp.domain.model.Product

data class CatalogUiState(
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList(),
    val search: String = "",
    val selectedCategory: Int? = null,
    val ordering: String? = "-created_at",
    val currentPage: Int = 1,
    val hasMore: Boolean = false,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
)
