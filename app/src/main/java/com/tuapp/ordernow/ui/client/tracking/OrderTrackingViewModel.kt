package com.tuapp.ordernow.ui.client.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.local.entity.OrderEntity
import com.tuapp.ordernow.data.repository.OrderRepository
import com.tuapp.ordernow.util.OrderStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OrderTrackingViewModel(private val orderRepository: OrderRepository) : ViewModel() {

    private val _order = MutableStateFlow<OrderEntity?>(null)
    val order: StateFlow<OrderEntity?> = _order.asStateFlow()

    fun startWatching(orderId: Long) {
        viewModelScope.launch {
            while (true) {
                _order.value = orderRepository.getOrder(orderId)
                if (_order.value?.status == OrderStatus.ENTREGADO) break
                delay(2000)
            }
        }
    }
}