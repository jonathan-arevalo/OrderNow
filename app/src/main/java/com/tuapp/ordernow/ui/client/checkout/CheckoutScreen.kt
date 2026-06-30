package com.tuapp.ordernow.ui.client.checkout

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.checkoutViewModelFactory
import com.tuapp.ordernow.util.PaymentType
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOrderPlaced: (Long) -> Unit
) {
    val viewModel: CheckoutViewModel = viewModel(factory = checkoutViewModelFactory(container))
    val state by viewModel.uiState.collectAsState()

    var address by remember { mutableStateOf("") }
    var paymentType by remember { mutableStateOf(PaymentType.TARJETA) }

    LaunchedEffect(state.successOrderId) {
        state.successOrderId?.let { onOrderPlaced(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Pago") }, navigationIcon = {
                IconButton(onClick = onBack) { Text("←") }
            })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Dirección de entrega") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Método de pago", style = MaterialTheme.typography.titleMedium)

            PaymentType.values().forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = paymentType == option, onClick = { paymentType = option })
                    Text(option.name)
                }
            }

            state.errorMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.placeOrder(address, paymentType) },
                enabled = !state.isProcessing && address.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isProcessing) "Procesando pago..." else "Pagar")
            }
        }
    }
}