package com.tuapp.ordernow.ui.client.cart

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
import com.tuapp.ordernow.data.repository.CartLine
import com.tuapp.ordernow.ui.cartViewModelFactory
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onCheckout: () -> Unit
) {
    val viewModel: CartViewModel = viewModel(factory = cartViewModelFactory(container))
    val lines by viewModel.cartLines.collectAsState()
    val total = lines.sumOf { it.product.price * it.cartItem.quantity }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Mi carrito") }, navigationIcon = {
                IconButton(onClick = onBack) { Text("←") }
            })
        },
        bottomBar = {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total: S/ ${"%.2f".format(total)}", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onCheckout, enabled = lines.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                    Text("Continuar al pago")
                }
            }
        }
    ) { padding ->
        if (lines.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Tu carrito está vacío")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding), contentPadding = PaddingValues(16.dp)) {
                items(lines) { line ->
                    CartLineRow(
                        line = line,
                        onIncrease = { viewModel.increaseQuantity(line) },
                        onDecrease = { viewModel.decreaseQuantity(line) },
                        onRemove = { viewModel.removeLine(line) }
                    )
                    Divider()
                }
            }
        }
    }
}

@Composable
private fun CartLineRow(line: CartLine, onIncrease: () -> Unit, onDecrease: () -> Unit, onRemove: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(line.product.name, style = MaterialTheme.typography.titleMedium)
            Text("S/ ${line.product.price} c/u", style = MaterialTheme.typography.bodyMedium)
            if (line.cartItem.biodegradablePackaging) {
                Text("Empaque biodegradable", style = MaterialTheme.typography.labelSmall)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrease) { Text("-") }
            Text("${line.cartItem.quantity}")
            IconButton(onClick = onIncrease) { Text("+") }
            TextButton(onClick = onRemove) { Text("Quitar") }
        }
    }
}