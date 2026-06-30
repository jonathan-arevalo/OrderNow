package com.tuapp.ordernow.ui.merchant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.local.entity.OrderEntity
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.data.repository.CatalogRepository
import com.tuapp.ordernow.data.repository.OrderRepository
import com.tuapp.ordernow.util.OrderStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeComercioViewModel(
    private val orderRepository: OrderRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    val products: StateFlow<List<ProductEntity>> = catalogRepository
        .observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingOrders: StateFlow<List<OrderEntity>> = orderRepository
        .observeOrdersByStatus(OrderStatus.PENDIENTE)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val acceptedOrders: StateFlow<List<OrderEntity>> = orderRepository
        .observeOrdersByStatus(OrderStatus.ACEPTADO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleStock(product: ProductEntity) {
        viewModelScope.launch { catalogRepository.setStock(product, !product.inStock) }
    }

    fun acceptOrder(orderId: Long) {
        viewModelScope.launch { orderRepository.advanceStatus(orderId, OrderStatus.ACEPTADO) }
    }

    fun startPreparing(orderId: Long) {
        viewModelScope.launch { orderRepository.advanceStatus(orderId, OrderStatus.PREPARANDO) }
    }
}