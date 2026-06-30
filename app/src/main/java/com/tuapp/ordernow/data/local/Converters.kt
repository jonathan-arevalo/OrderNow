package com.tuapp.ordernow.data.local

import androidx.room.TypeConverter
import com.tuapp.ordernow.util.OrderStatus
import com.tuapp.ordernow.util.PackagingType
import com.tuapp.ordernow.util.PaymentType
import com.tuapp.ordernow.util.UserRole

class Converters {
    @TypeConverter
    fun fromUserRole(role: UserRole): String = role.name
    @TypeConverter
    fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name
    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = OrderStatus.valueOf(value)

    @TypeConverter
    fun fromPackagingType(type: PackagingType): String = type.name
    @TypeConverter
    fun toPackagingType(value: String): PackagingType = PackagingType.valueOf(value)

    @TypeConverter
    fun fromPaymentType(type: PaymentType): String = type.name
    @TypeConverter
    fun toPaymentType(value: String): PaymentType = PaymentType.valueOf(value)
}