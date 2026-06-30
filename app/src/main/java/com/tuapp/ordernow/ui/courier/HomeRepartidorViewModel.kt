package com.tuapp.ordernow.ui.courier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.local.entity.OrderEntity
import com.tuapp.ordernow.data.local.entity.RestaurantEntity
import com.tuapp.ordernow.data.repository.CatalogRepository
import com.tuapp.ordernow.data.repository.DeliveryResult
import com.tuapp.ordernow.data.repository.OrderRepository
import com.tuapp.ordernow.data.session.SessionManager
import com.tuapp.ordernow.util.Constants
import com.tuapp.ordernow.util.OrderStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AvailableOrder(val order: OrderEntity, val restaurant: RestaurantEntity?, val ecoPriority: Boolean)

class HomeRepartidorViewModel(
    private val orderRepository: OrderRepository,
    private val catalogRepository: CatalogRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val availableOrders: StateFlow<List<AvailableOrder>> = combine(
        orderRepository.observeOrdersByStatus(OrderStatus.PREPARANDO),
        catalogRepository.observeRestaurants()
    ) { orders, restaurants ->
        orders.map { order ->
            val restaurant = restaurants.find { it.id == order.restaurantId }
            val ecoPriority = (restaurant?.distanceKm ?: Double.MAX_VALUE) < Constants.ECO_COURIER_RADIUS_KM
            AvailableOrder(order, restaurant, ecoPriority)
        }.sortedWith(compareByDescending<AvailableOrder> { it.ecoPriority }.thenBy { it.restaurant?.distanceKm ?: 0.0 })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeOrders: StateFlow<List<OrderEntity>> = orderRepository
        .observeActiveOrdersByCourier(sessionManager.requireUserId())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _deliveryMessage = MutableStateFlow<String?>(null)
    val deliveryMessage: StateFlow<String?> = _deliveryMessage.asStateFlow()

    fun acceptOrder(orderId: Long) {
        viewModelScope.launch {
            orderRepository.acceptOrder(orderId, sessionManager.requireUserId())
            orderRepository.simulateCourierApproach(orderId, 1500.0)
        }
    }

    fun advanceApproach(orderId: Long, currentDistance: Double) {
        viewModelScope.launch {
            val newDistance = (currentDistance - 400).coerceAtLeast(20.0)
            orderRepository.simulateCourierApproach(orderId, newDistance)
        }
    }

    fun confirmDelivery(orderId: Long) {
        viewModelScope.launch {
            when (val result = orderRepository.confirmDelivery(orderId)) {
                is DeliveryResult.Success -> _deliveryMessage.value = "Pedido entregado correctamente"
                is DeliveryResult.Error -> _deliveryMessage.value = result.message
            }
        }
    }
}