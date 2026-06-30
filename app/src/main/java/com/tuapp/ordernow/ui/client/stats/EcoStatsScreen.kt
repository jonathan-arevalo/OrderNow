package com.tuapp.ordernow.ui.client.stats

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.ui.ecoStatsViewModelFactory
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcoStatsScreen(container: AppContainer, onBack: () -> Unit) {
    val viewModel: EcoStatsViewModel = viewModel(factory = ecoStatsViewModelFactory(container))
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Mi huella ambiental") }, navigationIcon = {
                IconButton(onClick = onBack) { Text("←") }
            })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            StatRow("Pedidos realizados", "${state.totalOrders}")
            StatRow("Huella estimada total", "${"%.1f".format(state.totalCarbonKg)} kg CO₂")
            StatRow("Compras de rescate", "${state.rescuePurchases}")
            StatRow("Eco-puntos acumulados", "${state.ecoPoints}")

            Spacer(modifier = Modifier.height(24.dp))
            Divider()
            Spacer(modifier = Modifier.height(16.dp))

            Text("Comparador de huella de carbono", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ProductPicker(
                    label = "Producto A",
                    products = state.allProducts,
                    selected = state.compareLeft,
                    onSelected = { viewModel.setCompareLeft(it) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ProductPicker(
                    label = "Producto B",
                    products = state.allProducts,
                    selected = state.compareRight,
                    onSelected = { viewModel.setCompareRight(it) },
                    modifier = Modifier.weight(1f)
                )
            }

            val left = state.compareLeft
            val right = state.compareRight
            if (left != null && right != null) {
                Spacer(modifier = Modifier.height(16.dp))
                val better = if (left.carbonFootprint <= right.carbonFootprint) left else right
                Text("Menor impacto: ${better.name} (${better.carbonFootprint} kg CO₂)", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ProductPicker(
    label: String,
    products: List<ProductEntity>,
    selected: ProductEntity?,
    onSelected: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(selected?.name ?: label)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            products.forEach { product ->
                DropdownMenuItem(text = { Text(product.name) }, onClick = {
                    onSelected(product)
                    expanded = false
                })
            }
        }
    }
}