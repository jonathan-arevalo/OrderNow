package com.tuapp.ordernow.ui.client.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.ordernow.data.repository.OrderRepository
import com.tuapp.ordernow.data.repository.RefundResult
import com.tuapp.ordernow.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReviewUiState(
    val rating: Int = 5,
    val comment: String = "",
    val submitted: Boolean = false,
    val refundMessage: String? = null
)

class ReviewViewModel(
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    fun setRating(rating: Int) {
        _uiState.value = _uiState.value.copy(rating = rating)
    }

    fun setComment(comment: String) {
        _uiState.value = _uiState.value.copy(comment = comment)
    }

    fun submitReview(orderId: Long) {
        viewModelScope.launch {
            val ok = orderRepository.submitReview(
                orderId = orderId,
                userId = sessionManager.requireUserId(),
                rating = _uiState.value.rating,
                comment = _uiState.value.comment
            )
            if (ok) _uiState.value = _uiState.value.copy(submitted = true)
        }
    }

    fun requestRefund(orderId: Long) {
        viewModelScope.launch {
            val simulatedPhotoPath = "simulated_photo_${System.currentTimeMillis()}.jpg"
            when (val result = orderRepository.requestRefund(orderId, simulatedPhotoPath)) {
                is RefundResult.Success -> _uiState.value = _uiState.value.copy(refundMessage = "Reembolso solicitado con evidencia adjunta")
                is RefundResult.Error -> _uiState.value = _uiState.value.copy(refundMessage = result.message)
            }
        }
    }
}