package com.tuapp.ordernow.data.repository

import com.tuapp.ordernow.data.local.dao.CartDao
import com.tuapp.ordernow.data.local.dao.ProductDao
import com.tuapp.ordernow.data.local.entity.CartItemEntity
import com.tuapp.ordernow.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class CartLine(
    val cartItem: CartItemEntity,
    val product: ProductEntity
)

class CartRepository(
    private val cartDao: CartDao,
    private val productDao: ProductDao
) {
    fun observeCartLines(userId: Long): Flow<List<CartLine>> =
        combine(cartDao.observeCart(userId), productDao.observeAll()) { items, products ->
            items.mapNotNull { item ->
                products.find { it.id == item.productId }?.let { product -> CartLine(item, product) }
            }
        }

    suspend fun addToCart(userId: Long, productId: Long, biodegradable: Boolean) {
        val existing = cartDao.findItem(userId, productId)
        if (existing != null) {
            cartDao.update(existing.copy(quantity = existing.quantity + 1, biodegradablePackaging = biodegradable))
        } else {
            cartDao.insert(CartItemEntity(userId = userId, productId = productId, quantity = 1, biodegradablePackaging = biodegradable))
        }
    }

    suspend fun updateQuantity(item: CartItemEntity, quantity: Int) {
        if (quantity <= 0) {
            cartDao.delete(item)
        } else {
            cartDao.update(item.copy(quantity = quantity))
        }
    }

    suspend fun removeItem(item: CartItemEntity) {
        cartDao.delete(item)
    }

    suspend fun clearCart(userId: Long) {
        cartDao.clearCart(userId)
    }
}