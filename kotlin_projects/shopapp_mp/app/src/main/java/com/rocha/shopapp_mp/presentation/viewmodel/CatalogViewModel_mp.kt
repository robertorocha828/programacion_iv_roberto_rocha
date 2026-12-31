package com.rocha.shopapp_mp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rocha.shopapp_mp.domain.model.Category
import com.rocha.shopapp_mp.domain.model.Product
import com.rocha.shopapp_mp.domain.model.ProductFilters
import com.rocha.shopapp_mp.domain.repository.CategoryRepository
import com.rocha.shopapp_mp.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val total: Int = 0,
    val search: String = "",
    val ordering: String = "",
    val selectedCategory: Int? = null,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    private var currentPage = 1
    private val pageSize = 12
    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadCategories()
        loadProducts(reset = true)
    }

    fun setSearch(query: String) {
        if (_state.value.search == query) return
        _state.update { it.copy(search = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300.milliseconds)
            loadProducts(reset = true)
        }
    }

    fun setOrdering(ordering: String) {
        if (_state.value.ordering == ordering) return
        searchJob?.cancel()
        _state.update { it.copy(ordering = ordering) }
        loadProducts(reset = true)
    }

    fun setCategory(categoryId: Int?) {
        if (_state.value.selectedCategory == categoryId) return
        searchJob?.cancel()
        _state.update { it.copy(selectedCategory = categoryId) }
        loadProducts(reset = true)
    }

    fun refresh() {
        searchJob?.cancel()
        if (_state.value.categories.isEmpty()) {
            loadCategories()
        }
        loadProducts(reset = true)
    }

    fun loadMore() {
        val current = _state.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore) return
        loadProducts(reset = false)
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories()
                .onSuccess { categories ->
                    _state.update { it.copy(categories = categories) }
                }
        }
    }

    private fun loadProducts(reset: Boolean) {
        if (reset) {
            loadJob?.cancel()
            currentPage = 1
            _state.update {
                it.copy(
                    isLoading = true,
                    isLoadingMore = false,
                    error = null,
                )
            }
        } else {
            _state.update { it.copy(isLoadingMore = true, error = null) }
        }

        val targetPage = if (reset) 1 else currentPage + 1
        val snapshot = _state.value
        val filters = ProductFilters(
            search = snapshot.search.trim().ifBlank { null },
            category = snapshot.selectedCategory,
            ordering = snapshot.ordering.ifBlank { null },
            page = targetPage,
            pageSize = pageSize,
        )

        loadJob = viewModelScope.launch {
            productRepository.getProducts(filters)
                .onSuccess { (items, total) ->
                    currentPage = targetPage
                    _state.update { current ->
                        val merged = if (reset) {
                            items.distinctBy { it.id }
                        } else {
                            (current.products + items).distinctBy { it.id }
                        }
                        current.copy(
                            products = merged,
                            total = total,
                            isLoading = false,
                            isLoadingMore = false,
                            hasMore = items.isNotEmpty() && merged.size < total,
                            error = null,
                        )
                    }
                }
                .onFailure { e ->
                    if (e is CancellationException) return@onFailure
                    _state.update { current ->
                        current.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = if (reset) {
                                e.message ?: "Error al cargar el catálogo"
                            } else {
                                current.error
                            },
                        )
                    }
                }
        }
    }
}
