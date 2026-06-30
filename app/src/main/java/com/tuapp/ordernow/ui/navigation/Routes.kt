package com.tuapp.ordernow.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val HOME_CLIENTE = "home_cliente"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDER_TRACKING = "order_tracking/{orderId}"
    const val REVIEW = "review/{orderId}"
    const val ECO_STATS = "eco_stats"
    const val PROFILE = "profile"

    const val HOME_COMERCIO = "home_comercio"
    const val HOME_REPARTIDOR = "home_repartidor"

    fun productDetail(productId: Long) = "product_detail/$productId"
    fun orderTracking(orderId: Long) = "order_tracking/$orderId"
    fun review(orderId: Long) = "review/$orderId"
}