package com.tuapp.ordernow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tuapp.ordernow.util.PackagingType

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val restaurantId: Long,
    val name: String,
    val category: String,
    val price: Double,
    val previousPrice: Double,
    val carbonFootprint: Double,
    val packagingType: PackagingType = PackagingType.NORMAL,
    val inStock: Boolean = true,
    val isRescue: Boolean = false,
    val discountPercent: Int = 0,
    val description: String = ""
)