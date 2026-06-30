package com.tuapp.ordernow.ui.client.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.repository.CartLine
import com.tuapp.ordernow.data.repository.CartRepository
import com.tuapp.ordernow.data.session.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(
    private val cartRepository: CartRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val cartLines: StateFlow<List<CartLine>> = cartRepository
        .observeCartLines(sessionManager.requireUserId())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun increaseQuantity(line: CartLine) {
        viewModelScope.launch { cartRepository.updateQuantity(line.cartItem, line.cartItem.quantity + 1) }
    }

    fun decreaseQuantity(line: CartLine) {
        viewModelScope.launch { cartRepository.updateQuantity(line.cartItem, line.cartItem.quantity - 1) }
    }

    fun removeLine(line: CartLine) {
        viewModelScope.launch { cartRepository.removeItem(line.cartItem) }
    }
}