package com.tuapp.ordernow.ui.client.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.data.local.entity.ProductEntity
import com.tuapp.ordernow.ui.homeClienteViewModelFactory
import com.tuapp.ordernow.ui.theme.EcoBackground
import com.tuapp.ordernow.ui.theme.EcoGreen
import com.tuapp.ordernow.ui.theme.RescueBackground
import com.tuapp.ordernow.ui.theme.RescueOrange
import com.tuapp.ordernow.ui.theme.TextSecondary

@Composable
fun HomeClienteScreen(
    container: AppContainer,
    onProductClick: (Long) -> Unit,
    onCartClick: () -> Unit,
    onStatsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit
) {
    val viewModel: HomeClienteViewModel = viewModel(factory = homeClienteViewModelFactory(container))
    val state by viewModel.uiState.collectAsState()
    val categories = remember(state.products) { state.products.map { it.category }.distinct() }

    Scaffold(
        bottomBar = { HomeBottomBar(onCartClick = onCartClick, onStatsClick = onStatsClick, onProfileClick = onProfileClick) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                HomeHeader(
                    userName = state.currentUser?.name?.split(" ")?.firstOrNull() ?: "",
                    ecoPoints = state.currentUser?.ecoPoints ?: 0
                )
            }

            item {
                RescueToggleBanner(active = state.showRescueOnly, onToggle = { viewModel.toggleRescueOnly() })
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = state.categoryFilter == null,
                            onClick = { viewModel.setCategoryFilter(null) },
                            label = { Text("Todas") }
                        )
                    }
                    items(categories) { category ->
                        FilterChip(
                            selected = state.categoryFilter == category,
                            onClick = { viewModel.setCategoryFilter(category) },
                            label = { Text("${categoryEmoji(category)} $category") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(state.products) { product ->
                val restaurant = state.restaurants.find { it.id == product.restaurantId }
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    ProductCard(
                        product = product,
                        restaurantName = restaurant?.name ?: "",
                        sustainable = restaurant?.sustainableSeal ?: false,
                        onClick = { onProductClick(product.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(userName: String, ecoPoints: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Hola, $userName 👋", style = MaterialTheme.typography.titleLarge)
            Text("¿Qué se te antoja hoy?", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Surface(shape = RoundedCornerShape(20.dp), color = EcoBackground) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🌱", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(4.dp))
                Text("$ecoPoints", style = MaterialTheme.typography.titleMedium, color = EcoGreen)
            }
        }
    }
}

@Composable
private fun RescueToggleBanner(active: Boolean, onToggle: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (active) RescueOrange else RescueBackground,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("🌍 Pedidos de Rescate", style = MaterialTheme.typography.titleMedium, color = if (active) Color.White else RescueOrange)
                Text("Excedentes del día con hasta 50% off", style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else TextSecondary)
            }
            Switch(checked = active, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun ProductCard(product: ProductEntity, restaurantName: String, sustainable: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (product.isRescue) RescueBackground else EcoBackground,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(categoryEmoji(product.category), style = MaterialTheme.typography.titleLarge)
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(restaurantName, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    if (sustainable) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("🌿")
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (product.isRescue) {
                        Text(
                            "S/ ${product.previousPrice}",
                            style = MaterialTheme.typography.labelSmall,
                            textDecoration = TextDecoration.LineThrough,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text("S/ ${product.price}", style = MaterialTheme.typography.titleMedium, color = EcoGreen)
                }
            }

            if (product.isRescue) {
                Surface(shape = RoundedCornerShape(10.dp), color = RescueOrange) {
                    Text(
                        "-${product.discountPercent}%",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeBottomBar(onCartClick: () -> Unit, onStatsClick: () -> Unit, onProfileClick: () -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = true,
            onClick = {},
            icon = { Icon(Icons.Filled.Home, contentDescription = "Inicio") },
            label = { Text("Inicio") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onCartClick,
            icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Carrito") },
            label = { Text("Carrito") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onStatsClick,
            icon = { Text("🌱") },
            label = { Text("Eco") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onProfileClick,
            icon = { Icon(Icons.Filled.Person, contentDescription = "Perfil") },
            label = { Text("Perfil") }
        )
    }
}

private fun categoryEmoji(category: String): String = when (category) {
    "Saludable" -> "🥗"
    "Italiana" -> "🍕"
    "Japonesa" -> "🍣"
    else -> "🍽️"
}