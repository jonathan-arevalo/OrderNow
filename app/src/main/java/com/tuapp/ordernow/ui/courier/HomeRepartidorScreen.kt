package com.tuapp.ordernow.ui.courier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.homeRepartidorViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRepartidorScreen(container: AppContainer, onLogout: () -> Unit) {
    val viewModel: HomeRepartidorViewModel = viewModel(factory = homeRepartidorViewModelFactory(container))
    val available by viewModel.availableOrders.collectAsState()
    val active by viewModel.activeOrders.collectAsState()
    val message by viewModel.deliveryMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Panel de repartidor") }, actions = {
                TextButton(onClick = onLogout) { Text("Salir") }
            })
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {

            message?.let {
                item { Text(it, color = MaterialTheme.colorScheme.primary); Spacer(modifier = Modifier.height(8.dp)) }
            }

            item { Text("Pedidos disponibles", style = MaterialTheme.typography.titleMedium) }
            items(available) { item ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pedido #${item.order.id} · ${item.restaurant?.name ?: ""}")
                            if (item.ecoPriority) Text("🚲 Prioridad eco")
                        }
                        Text("Distancia comercio: ${item.restaurant?.distanceKm ?: 0.0} km")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.acceptOrder(item.order.id) }) { Text("Aceptar pedido") }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)); Text("Mis entregas activas", style = MaterialTheme.typography.titleMedium) }
            items(active) { order ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Pedido #${order.id} · ${order.status.name}")
                        Text("Distancia al destino: ${order.courierDistanceMeters.toInt()} m")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.advanceApproach(order.id, order.courierDistanceMeters) }) {
                                Text("Avanzar")
                            }
                            Button(
                                onClick = { viewModel.confirmDelivery(order.id) },
                                enabled = order.courierDistanceMeters <= 100.0
                            ) {
                                Text("Confirmar entrega")
                            }
                        }
                    }
                }
            }
        }
    }
}