package com.tuapp.ordernow.ui.client.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.data.repository.CatalogRepository
import com.tuapp.ordernow.data.repository.OrderRepository
import com.tuapp.ordernow.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class EcoStatsUiState(
    val totalOrders: Int = 0,
    val totalCarbonKg: Double = 0.0,
    val rescuePurchases: Int = 0,
    val ecoPoints: Int = 0,
    val allProducts: List<ProductEntity> = emptyList(),
    val compareLeft: ProductEntity? = null,
    val compareRight: ProductEntity? = null
)

class EcoStatsViewModel(
    private val orderRepository: OrderRepository,
    private val catalogRepository: CatalogRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(EcoStatsUiState())
    val uiState: StateFlow<EcoStatsUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            val userId = sessionManager.requireUserId()
            val orders = orderRepository.observeOrdersByClient(userId).first()
            val allItems = orders.flatMap { orderRepository.getItems(it.id) }
            val products = catalogRepository.observeProducts().first()

            _uiState.value = _uiState.value.copy(
                totalOrders = orders.size,
                totalCarbonKg = allItems.sumOf { it.carbonFootprint * it.quantity },
                rescuePurchases = allItems.count { it.isRescue },
                ecoPoints = sessionManager.currentUser.value?.ecoPoints ?: 0,
                allProducts = products
            )
        }
    }

    fun setCompareLeft(product: ProductEntity) {
        _uiState.value = _uiState.value.copy(compareLeft = product)
    }

    fun setCompareRight(product: ProductEntity) {
        _uiState.value = _uiState.value.copy(compareRight = product)
    }
}