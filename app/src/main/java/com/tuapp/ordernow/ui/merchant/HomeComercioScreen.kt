package com.tuapp.ordernow.ui.merchant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.homeComercioViewModelFactory
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeComercioScreen(container: AppContainer, onLogout: () -> Unit) {
    val viewModel: HomeComercioViewModel = viewModel(factory = homeComercioViewModelFactory(container))
    val products by viewModel.products.collectAsState()
    val pendingOrders by viewModel.pendingOrders.collectAsState()
    val acceptedOrders by viewModel.acceptedOrders.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Panel de comercio") }, actions = {
                TextButton(onClick = onLogout) { Text("Salir") }
            })
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp)) {

            item { Text("Pedidos nuevos", style = MaterialTheme.typography.titleMedium) }
            items(pendingOrders) { order ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pedido #${order.id} · S/ ${order.totalAmount}")
                        Button(onClick = { viewModel.acceptOrder(order.id) }) { Text("Aceptar") }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)); Text("En preparación", style = MaterialTheme.typography.titleMedium) }
            items(acceptedOrders) { order ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pedido #${order.id}")
                        Button(onClick = { viewModel.startPreparing(order.id) }) { Text("Listo para recojo") }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)); Text("Mis productos", style = MaterialTheme.typography.titleMedium) }
            items(products) { product ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(product.name)
                    Switch(checked = product.inStock, onCheckedChange = { viewModel.toggleStock(product) })
                }
            }
        }
    }
}