package com.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopapp.domain.model.ProductFilters
import com.shopapp.domain.repository.CategoryRepository
import com.shopapp.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private var fetchJob: Job? = null

    init {
        loadCategories()
        loadProducts(reset = true)
        observeSearch()
    }

    private fun observeSearch() {
        viewModelScope.launch {
            searchQueryFlow
                .drop(1)
                .debounce(400L)
                .distinctUntilChanged()
                .collect {
                    loadProducts(reset = true)
                }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories(isActive = true)
                .onSuccess { categories ->
                    _uiState.update { it.copy(categories = categories) }
                }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(search = query) }
        searchQueryFlow.value = query
    }

    fun onCategorySelected(categoryId: Int?) {
        if (_uiState.value.selectedCategory == categoryId) return
        _uiState.update { it.copy(selectedCategory = categoryId) }
        loadProducts(reset = true)
    }

    fun onOrderingSelected(ordering: String?) {
        if (_uiState.value.ordering == ordering) return
        _uiState.update { it.copy(ordering = ordering) }
        loadProducts(reset = true)
    }

    fun refresh() {
        loadCategories()
        loadProducts(reset = true)
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return
        loadProducts(reset = false)
    }

    private fun loadProducts(reset: Boolean) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            val state = _uiState.value
            val targetPage = if (reset) 1 else state.currentPage + 1

            _uiState.update {
                if (reset) {
                    it.copy(isLoading = true, error = null)
                } else {
                    it.copy(isLoadingMore = true, error = null)
                }
            }

            val filters = ProductFilters(
                search = state.search.takeIf { it.isNotBlank() },
                category = state.selectedCategory,
                isActive = true,
                ordering = state.ordering,
                page = targetPage,
                pageSize = 12,
            )

            productRepository.getProducts(filters)
                .onSuccess { result ->
                    _uiState.update { current ->
                        val updatedList = if (reset) {
                            result.items
                        } else {
                            (current.products + result.items).distinctBy { it.id }
                        }
                        current.copy(
                            products = updatedList,
                            currentPage = targetPage,
                            hasMore = result.hasNext,
                            isLoading = false,
                            isLoadingMore = false,
                            error = null,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = throwable.message ?: "No se pudieron cargar los productos",
                        )
                    }
                }
        }
    }
}
