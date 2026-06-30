package com.tuapp.ordernow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tuapp.ordernow.util.OrderStatus
import com.tuapp.ordernow.util.PaymentType

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val restaurantId: Long,
    var courierId: Long? = null,
    var status: OrderStatus = OrderStatus.PENDIENTE,
    val totalAmount: Double,
    val paymentType: PaymentType,
    val deliveryAddress: String,
    val createdAt: Long = System.currentTimeMillis(),
    var courierDistanceMeters: Double = 9999.0,
    var deliveredAt: Long? = null,
    var refundPhotoPath: String? = null,
    var refundRequestedAt: Long? = null,
    val biodegradablePackaging: Boolean = false
)