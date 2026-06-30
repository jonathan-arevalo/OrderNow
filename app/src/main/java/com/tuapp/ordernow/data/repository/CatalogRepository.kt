package com.tuapp.ordernow.data.repository

import com.tuapp.ordernow.data.local.dao.ProductDao
import com.tuapp.ordernow.data.local.dao.RestaurantDao
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.data.local.entity.RestaurantEntity
import kotlinx.coroutines.flow.Flow

class CatalogRepository(
    private val restaurantDao: RestaurantDao,
    private val productDao: ProductDao
) {
    fun observeRestaurants(): Flow<List<RestaurantEntity>> = restaurantDao.observeAll()

    fun observeProducts(): Flow<List<ProductEntity>> = productDao.observeAll()

    fun observeRescueProducts(): Flow<List<ProductEntity>> = productDao.observeRescueProducts()

    fun observeProductsByRestaurant(restaurantId: Long): Flow<List<ProductEntity>> =
        productDao.observeByRestaurant(restaurantId)

    suspend fun getProduct(id: Long): ProductEntity? = productDao.findById(id)

    suspend fun getRestaurant(id: Long): RestaurantEntity? = restaurantDao.findById(id)

    suspend fun setStock(product: ProductEntity, inStock: Boolean) {
        productDao.update(product.copy(inStock = inStock))
    }
}