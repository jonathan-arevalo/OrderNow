package com.tuapp.ordernow.ui.client.product

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.productDetailViewModelFactory
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    container: AppContainer,
    productId: Long,
    onBack: () -> Unit,
    onAddedToCart: () -> Unit
) {
    val viewModel: ProductDetailViewModel = viewModel(factory = productDetailViewModelFactory(container))
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(productId) { viewModel.loadProduct(productId) }
    LaunchedEffect(state.addedToCart) { if (state.addedToCart) onAddedToCart() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(state.product?.name ?: "") }, navigationIcon = {
                IconButton(onClick = onBack) { Text("←") }
            })
        }
    ) { padding ->
        val product = state.product
        if (product == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
                Text(product.description, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(16.dp))

                if (product.isRescue) {
                    Text("Producto de Rescate · -${product.discountPercent}%", color = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text("Precio: S/ ${product.price}", style = MaterialTheme.typography.titleMedium)
                Text("Huella estimada: ${product.carbonFootprint} kg CO₂", style = MaterialTheme.typography.bodyMedium)

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.biodegradablePackaging, onCheckedChange = { viewModel.setBiodegradable(it) })
                    Text("Usar empaque biodegradable (-5 kg CO₂, +10 eco-puntos)")
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(onClick = { viewModel.addToCart() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Agregar al carrito")
                }
            }
        }
    }
}