package com.tuapp.ordernow.ui

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.auth.AuthViewModel
import com.tuapp.ordernow.ui.client.cart.CartViewModel //pendientes de solucion
import com.tuapp.ordernow.ui.client.checkout.CheckoutViewModel
import com.tuapp.ordernow.ui.client.home.HomeClienteViewModel
import com.tuapp.ordernow.ui.client.product.ProductDetailViewModel
import com.tuapp.ordernow.ui.client.profile.ProfileViewModel
import com.tuapp.ordernow.ui.client.review.ReviewViewModel
import com.tuapp.ordernow.ui.client.stats.EcoStatsViewModel
import com.tuapp.ordernow.ui.client.tracking.OrderTrackingViewModel
import com.tuapp.ordernow.ui.courier.HomeRepartidorViewModel
import com.tuapp.ordernow.ui.merchant.HomeComercioViewModel

fun authViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { AuthViewModel(container.userRepository, container.sessionManager) }
}

fun homeClienteViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { HomeClienteViewModel(container.catalogRepository, container.sessionManager) }
}

fun productDetailViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { ProductDetailViewModel(container.catalogRepository, container.cartRepository, container.sessionManager) }
}

fun cartViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { CartViewModel(container.cartRepository, container.sessionManager) }
}

fun checkoutViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer {
        CheckoutViewModel(
            container.cartRepository,
            container.catalogRepository,
            container.orderRepository,
            container.sessionManager
        )
    }
}

fun orderTrackingViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { OrderTrackingViewModel(container.orderRepository) }
}

fun reviewViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { ReviewViewModel(container.orderRepository, container.sessionManager) }
}

fun ecoStatsViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { EcoStatsViewModel(container.orderRepository, container.catalogRepository, container.sessionManager) }
}

fun profileViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { ProfileViewModel(container.userRepository, container.sessionManager) }
}

fun homeComercioViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { HomeComercioViewModel(container.orderRepository, container.catalogRepository) }
}

fun homeRepartidorViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer { HomeRepartidorViewModel(container.orderRepository, container.catalogRepository, container.sessionManager) }
}