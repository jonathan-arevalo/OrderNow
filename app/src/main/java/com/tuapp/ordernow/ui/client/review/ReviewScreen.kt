package com.tuapp.ordernow.ui.client.review

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.reviewViewModelFactory

@Composable
fun ReviewScreen(
    container: AppContainer,
    orderId: Long,
    onFinished: () -> Unit
) {
    val viewModel: ReviewViewModel = viewModel(factory = reviewViewModelFactory(container))
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.submitted) { if (state.submitted) onFinished() }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("¿Cómo estuvo tu pedido?", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        Row {
            (1..5).forEach { star ->
                Text(
                    text = if (star <= state.rating) "★" else "☆",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(4.dp)
                )
            }
        }

        Slider(
            value = state.rating.toFloat(),
            onValueChange = { viewModel.setRating(it.toInt()) },
            valueRange = 1f..5f,
            steps = 3
        )

        OutlinedTextField(
            value = state.comment,
            onValueChange = { viewModel.setComment(it) },
            label = { Text("Comentario (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { viewModel.submitReview(orderId) }, modifier = Modifier.fillMaxWidth()) {
            Text("Enviar reseña")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        Text("¿Tu pedido llegó dañado o incorrecto?", style = MaterialTheme.typography.titleMedium)
        Text("Tienes 30 minutos desde la entrega para solicitar un reembolso con foto.", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = { viewModel.requestRefund(orderId) }, modifier = Modifier.fillMaxWidth()) {
            Text("Simular foto y solicitar reembolso")
        }

        state.refundMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it)
        }
    }
}