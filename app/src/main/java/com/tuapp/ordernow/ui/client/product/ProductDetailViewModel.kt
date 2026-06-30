package com.tuapp.ordernow.ui.client.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.data.repository.CartRepository
import com.tuapp.ordernow.data.repository.CatalogRepository
import com.tuapp.ordernow.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val product: ProductEntity? = null,
    val biodegradablePackaging: Boolean = false,
    val addedToCart: Boolean = false
)

class ProductDetailViewModel(
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    fun loadProduct(productId: Long) {
        viewModelScope.launch {
            val product = catalogRepository.getProduct(productId)
            _uiState.value = ProductDetailUiState(product = product)
        }
    }

    fun setBiodegradable(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(biodegradablePackaging = enabled)
    }

    fun addToCart() {
        val product = _uiState.value.product ?: return
        viewModelScope.launch {
            cartRepository.addToCart(
                userId = sessionManager.requireUserId(),
                productId = product.id,
                biodegradable = _uiState.value.biodegradablePackaging
            )
            _uiState.value = _uiState.value.copy(addedToCart = true)
        }
    }
}