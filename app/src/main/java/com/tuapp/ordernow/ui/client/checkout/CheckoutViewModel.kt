package com.tuapp.ordernow.ui.client.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.repository.CartRepository
import com.tuapp.ordernow.data.repository.CatalogRepository
import com.tuapp.ordernow.data.repository.CheckoutResult
import com.tuapp.ordernow.data.repository.OrderRepository
import com.tuapp.ordernow.data.session.SessionManager
import com.tuapp.ordernow.util.PaymentType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val successOrderId: Long? = null
)

class CheckoutViewModel(
    private val cartRepository: CartRepository,
    private val catalogRepository: CatalogRepository,
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun placeOrder(deliveryAddress: String, paymentType: PaymentType) {
        viewModelScope.launch {
            _uiState.value = CheckoutUiState(isProcessing = true)

            val userId = sessionManager.requireUserId()
            val lines = cartRepository.observeCartLines(userId).first()
            if (lines.isEmpty()) {
                _uiState.value = CheckoutUiState(errorMessage = "El carrito está vacío")
                return@launch
            }
            val restaurant = catalogRepository.getRestaurant(lines.first().product.restaurantId)
            val distanceKm = restaurant?.distanceKm ?: 0.0

            when (val result = orderRepository.checkout(
                clientId = userId,
                restaurantId = lines.first().product.restaurantId,
                cartLines = lines,
                deliveryAddress = deliveryAddress,
                paymentType = paymentType,
                distanceKm = distanceKm
            )) {
                is CheckoutResult.Success -> {
                    cartRepository.clearCart(userId)
                    _uiState.value = CheckoutUiState(successOrderId = result.orderId)
                }
                is CheckoutResult.Error -> _uiState.value = CheckoutUiState(errorMessage = result.message)
            }
        }
    }
}