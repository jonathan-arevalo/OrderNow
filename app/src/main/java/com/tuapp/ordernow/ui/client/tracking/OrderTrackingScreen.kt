package com.tuapp.ordernow.ui.client.tracking

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.orderTrackingViewModelFactory
import com.tuapp.ordernow.util.OrderStatus

@Composable
fun OrderTrackingScreen(
    container: AppContainer,
    orderId: Long,
    onDelivered: () -> Unit,
    onBackToHome: () -> Unit
) {
    val viewModel: OrderTrackingViewModel = viewModel(factory = orderTrackingViewModelFactory(container))
    val order by viewModel.order.collectAsState()

    LaunchedEffect(orderId) { viewModel.startWatching(orderId) }
    LaunchedEffect(order?.status) {
        if (order?.status == OrderStatus.ENTREGADO) onDelivered()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Seguimiento de pedido #$orderId", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(24.dp))

        val statuses = listOf(OrderStatus.PENDIENTE, OrderStatus.ACEPTADO, OrderStatus.PREPARANDO, OrderStatus.EN_CAMINO, OrderStatus.ENTREGADO)
        val currentIndex = statuses.indexOf(order?.status ?: OrderStatus.PENDIENTE)

        statuses.forEachIndexed { index, status ->
            val reached = index <= currentIndex
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                Text(if (reached) "✅" else "⬜")
                Spacer(modifier = Modifier.width(8.dp))
                Text(status.name, color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (order?.status == OrderStatus.EN_CAMINO) {
            Text("Repartidor a ${order?.courierDistanceMeters?.toInt()} m de tu ubicación")
        }

        Spacer(modifier = Modifier.height(32.dp))
        TextButton(onClick = onBackToHome) { Text("Volver al inicio") }
    }
}