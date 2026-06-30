package com.tuapp.ordernow.data

import com.tuapp.ordernow.data.local.AppDatabase
import com.tuapp.ordernow.data.repository.CartRepository
import com.tuapp.ordernow.data.repository.CatalogRepository
import com.tuapp.ordernow.data.repository.OrderRepository
import com.tuapp.ordernow.data.repository.UserRepository
import com.tuapp.ordernow.data.session.SessionManager

class AppContainer(database: AppDatabase) {
    val sessionManager = SessionManager()
    val userRepository = UserRepository(database.userDao())
    val catalogRepository = CatalogRepository(database.restaurantDao(), database.productDao())
    val cartRepository = CartRepository(database.cartDao(), database.productDao())
    val orderRepository = OrderRepository(database.orderDao(), database.userDao(), database.reviewDao())
}