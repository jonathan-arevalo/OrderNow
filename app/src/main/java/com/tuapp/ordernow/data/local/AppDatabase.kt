package com.tuapp.ordernow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tuapp.ordernow.data.local.dao.CartDao
import com.tuapp.ordernow.data.local.dao.OrderDao
import com.tuapp.ordernow.data.local.dao.ProductDao
import com.tuapp.ordernow.data.local.dao.RestaurantDao
import com.tuapp.ordernow.data.local.dao.ReviewDao
import com.tuapp.ordernow.data.local.dao.UserDao
import com.tuapp.ordernow.data.local.entity.CartItemEntity
import com.tuapp.ordernow.data.local.entity.OrderEntity
import com.tuapp.ordernow.data.local.entity.OrderItemEntity
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.data.local.entity.RestaurantEntity
import com.tuapp.ordernow.data.local.entity.ReviewEntity
import com.tuapp.ordernow.data.local.entity.UserEntity
import com.tuapp.ordernow.util.Constants

@Database(
    entities = [
        UserEntity::class,
        RestaurantEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        ReviewEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, Constants.DATABASE_NAME)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}