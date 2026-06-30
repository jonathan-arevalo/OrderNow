package com.tuapp.ordernow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val distanceKm: Double,
    val rating: Float,
    val sustainableSeal: Boolean = false
)