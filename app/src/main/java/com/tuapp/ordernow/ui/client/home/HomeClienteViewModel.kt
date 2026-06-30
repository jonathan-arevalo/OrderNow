package com.tuapp.ordernow.ui.client.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.data.local.entity.RestaurantEntity
import com.tuapp.ordernow.data.local.entity.UserEntity
import com.tuapp.ordernow.data.repository.CatalogRepository
import com.tuapp.ordernow.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeClienteUiState(
    val restaurants: List<RestaurantEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val categoryFilter: String? = null,
    val showRescueOnly: Boolean = false,
    val currentUser: UserEntity? = null
)

class HomeClienteViewModel(
    private val catalogRepository: CatalogRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _categoryFilter = MutableStateFlow<String?>(null)
    private val _showRescueOnly = MutableStateFlow(false)

    val uiState: StateFlow<HomeClienteUiState> = combine(
        catalogRepository.observeRestaurants(),
        catalogRepository.observeProducts(),
        _categoryFilter,
        _showRescueOnly,
        sessionManager.currentUser
    ) { restaurants, products, category, rescueOnly, user ->
        val filtered = products.filter { product ->
            (category == null || product.category == category) &&
                    (!rescueOnly || product.isRescue) &&
                    product.inStock
        }
        val sorted = if (user?.responsibleModeEnabled == true) {
            filtered.sortedByDescending { it.isRescue }
        } else {
            filtered
        }
        HomeClienteUiState(restaurants, sorted, category, rescueOnly, user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeClienteUiState())

    fun setCategoryFilter(category: String?) {
        _categoryFilter.value = category
    }

    fun toggleRescueOnly() {
        _showRescueOnly.value = !_showRescueOnly.value
    }
}