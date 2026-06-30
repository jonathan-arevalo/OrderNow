package com.tuapp.ordernow.data.seed
//datos prototipo
import com.tuapp.ordernow.data.local.AppDatabase
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.data.local.entity.RestaurantEntity
import com.tuapp.ordernow.util.PackagingType

object SeedData {
    suspend fun populateIfEmpty(db: AppDatabase) {
        if (db.restaurantDao().count() > 0) return

        db.restaurantDao().insertAll(
            listOf(
                RestaurantEntity(id = 1L, name = "Verde Bowl", category = "Saludable", distanceKm = 1.2, rating = 4.6f, sustainableSeal = true),
                RestaurantEntity(id = 2L, name = "Pizza Don Mario", category = "Italiana", distanceKm = 3.4, rating = 4.3f, sustainableSeal = false),
                RestaurantEntity(id = 3L, name = "Sushi Sakura", category = "Japonesa", distanceKm = 5.1, rating = 4.8f, sustainableSeal = true)
            )
        )

        db.productDao().insertAll(
            listOf(
                ProductEntity(restaurantId = 1L, name = "Bowl de Quinua", category = "Saludable", price = 18.0, previousPrice = 18.0, carbonFootprint = 10.0, packagingType = PackagingType.BIODEGRADABLE, description = "Quinua, palta y vegetales de estación."),
                ProductEntity(restaurantId = 1L, name = "Ensalada del día (Rescate)", category = "Saludable", price = 9.0, previousPrice = 15.0, carbonFootprint = 3.0, packagingType = PackagingType.BIODEGRADABLE, isRescue = true, discountPercent = 40, description = "Excedente del día con descuento."),
                ProductEntity(restaurantId = 2L, name = "Pizza Margherita", category = "Italiana", price = 32.0, previousPrice = 32.0, carbonFootprint = 10.0, description = "Clásica con tomate y albahaca."),
                ProductEntity(restaurantId = 2L, name = "Pizza próxima a vencer (Rescate)", category = "Italiana", price = 14.0, previousPrice = 28.0, carbonFootprint = 3.0, isRescue = true, discountPercent = 50, description = "Lista del cierre, mismo sabor."),
                ProductEntity(restaurantId = 3L, name = "Combo Sushi Clásico", category = "Japonesa", price = 45.0, previousPrice = 45.0, carbonFootprint = 10.0, packagingType = PackagingType.BIODEGRADABLE, description = "24 piezas variadas.")
            )
        )
    }
}
