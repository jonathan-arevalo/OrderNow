package com.tuapp.ordernow.data.repository

import com.tuapp.ordernow.data.local.dao.OrderDao
import com.tuapp.ordernow.data.local.dao.ReviewDao
import com.tuapp.ordernow.data.local.dao.UserDao
import com.tuapp.ordernow.data.local.entity.OrderEntity
import com.tuapp.ordernow.data.local.entity.OrderItemEntity
import com.tuapp.ordernow.data.local.entity.ReviewEntity
import com.tuapp.ordernow.util.Constants
import com.tuapp.ordernow.util.OrderStatus
import com.tuapp.ordernow.util.PaymentType
import kotlinx.coroutines.flow.Flow

sealed class CheckoutResult {
    data class Success(val orderId: Long) : CheckoutResult()
    data class Error(val message: String) : CheckoutResult()
}

sealed class DeliveryResult {
    object Success : DeliveryResult()
    data class Error(val message: String) : DeliveryResult()
}

sealed class RefundResult {
    object Success : RefundResult()
    data class Error(val message: String) : RefundResult()
}

class OrderRepository(
    private val orderDao: OrderDao,
    private val userDao: UserDao,
    private val reviewDao: ReviewDao
) {
    fun observeOrdersByClient(clientId: Long): Flow<List<OrderEntity>> = orderDao.observeOrdersByClient(clientId)

    fun observeOrdersByStatus(status: OrderStatus): Flow<List<OrderEntity>> = orderDao.observeOrdersByStatus(status)

    fun observeActiveOrdersByCourier(courierId: Long): Flow<List<OrderEntity>> =
        orderDao.observeActiveOrdersByCourier(courierId)

    suspend fun getOrder(orderId: Long): OrderEntity? = orderDao.findById(orderId)

    suspend fun getItems(orderId: Long): List<OrderItemEntity> = orderDao.getItemsForOrder(orderId)

    suspend fun checkout(
        clientId: Long,
        restaurantId: Long,
        cartLines: List<CartLine>,
        deliveryAddress: String,
        paymentType: PaymentType,
        distanceKm: Double
    ): CheckoutResult {
        if (cartLines.isEmpty()) return CheckoutResult.Error("El carrito está vacío")
        if (distanceKm > Constants.MAX_DELIVERY_DISTANCE_KM) {
            return CheckoutResult.Error("El comercio está a más de ${Constants.MAX_DELIVERY_DISTANCE_KM.toInt()} km")
        }

        val total = cartLines.sumOf { it.product.price * it.cartItem.quantity }
        if (paymentType == PaymentType.EFECTIVO && total > Constants.CASH_PAYMENT_LIMIT) {
            return CheckoutResult.Error("No se permite pago en efectivo para montos mayores a S/ ${Constants.CASH_PAYMENT_LIMIT.toInt()}")
        }

        val usesBiodegradable = cartLines.any { it.cartItem.biodegradablePackaging }
        val order = OrderEntity(
            clientId = clientId,
            restaurantId = restaurantId,
            totalAmount = total,
            paymentType = paymentType,
            deliveryAddress = deliveryAddress,
            biodegradablePackaging = usesBiodegradable
        )
        val orderId = orderDao.insertOrder(order)

        val items = cartLines.map {
            OrderItemEntity(
                orderId = orderId,
                productId = it.product.id,
                productName = it.product.name,
                quantity = it.cartItem.quantity,
                priceAtPurchase = it.product.price,
                carbonFootprint = it.product.carbonFootprint,
                isRescue = it.product.isRescue
            )
        }
        orderDao.insertOrderItems(items)

        var ecoPoints = 0
        if (usesBiodegradable) ecoPoints += Constants.ECO_POINTS_PER_BIODEGRADABLE
        if (cartLines.any { it.product.isRescue }) ecoPoints += Constants.ECO_POINTS_PER_RESCUE
        if (ecoPoints > 0) {
            userDao.findById(clientId)?.let { user ->
                userDao.update(user.copy(ecoPoints = user.ecoPoints + ecoPoints))
            }
        }

        return CheckoutResult.Success(orderId)
    }

    suspend fun acceptOrder(orderId: Long, courierId: Long) {
        orderDao.findById(orderId)?.let {
            orderDao.updateOrder(it.copy(courierId = courierId, status = OrderStatus.EN_CAMINO))
        }
    }

    suspend fun advanceStatus(orderId: Long, newStatus: OrderStatus) {
        orderDao.findById(orderId)?.let {
            orderDao.updateOrder(it.copy(status = newStatus))
        }
    }

    suspend fun simulateCourierApproach(orderId: Long, distanceMeters: Double) {
        orderDao.findById(orderId)?.let {
            orderDao.updateOrder(it.copy(courierDistanceMeters = distanceMeters))
        }
    }

    suspend fun confirmDelivery(orderId: Long): DeliveryResult {
        val order = orderDao.findById(orderId) ?: return DeliveryResult.Error("Pedido no encontrado")
        if (order.courierDistanceMeters > Constants.DELIVERY_CONFIRMATION_RADIUS_M) {
            return DeliveryResult.Error("Debes estar a menos de ${Constants.DELIVERY_CONFIRMATION_RADIUS_M.toInt()} m del destino para confirmar la entrega")
        }
        orderDao.updateOrder(order.copy(status = OrderStatus.ENTREGADO, deliveredAt = System.currentTimeMillis()))
        return DeliveryResult.Success
    }

    suspend fun requestRefund(orderId: Long, photoPath: String): RefundResult {
        val order = orderDao.findById(orderId) ?: return RefundResult.Error("Pedido no encontrado")
        val deliveredAt = order.deliveredAt ?: return RefundResult.Error("El pedido aún no fue entregado")
        val minutesPassed = (System.currentTimeMillis() - deliveredAt) / 60000.0
        if (minutesPassed > Constants.REFUND_WINDOW_MINUTES) {
            return RefundResult.Error("La ventana de ${Constants.REFUND_WINDOW_MINUTES} minutos para reembolsos expiró")
        }
        orderDao.updateOrder(order.copy(refundPhotoPath = photoPath, refundRequestedAt = System.currentTimeMillis()))
        return RefundResult.Success
    }

    suspend fun submitReview(orderId: Long, userId: Long, rating: Int, comment: String): Boolean {
        val order = orderDao.findById(orderId) ?: return false
        if (order.status != OrderStatus.ENTREGADO) return false
        if (reviewDao.countForOrder(orderId) > 0) return false
        reviewDao.insert(ReviewEntity(orderId = orderId, userId = userId, rating = rating, comment = comment))
        return true
    }
}