package com.tuapp.ordernow.ui.client.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuapp.ordernow.data.AppContainer
import com.tuapp.ordernow.ui.profileViewModelFactory
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val viewModel: ProfileViewModel = viewModel(factory = profileViewModelFactory(container))
    val user by viewModel.currentUser.collectAsState()
    var address by remember(user) { mutableStateOf(user?.address ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Mi perfil") }, navigationIcon = {
                IconButton(onClick = onBack) { Text("←") }
            })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            Text(user?.name ?: "", style = MaterialTheme.typography.titleLarge)
            Text(user?.email ?: "", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Dirección de entrega") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { viewModel.updateAddress(address) }, modifier = Modifier.padding(top = 8.dp)) {
                Text("Guardar dirección")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Modo consumo responsable", style = MaterialTheme.typography.titleMedium)
                    Text("Reduce promociones y prioriza rescate", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = user?.responsibleModeEnabled ?: false, onCheckedChange = { viewModel.toggleResponsibleMode(it) })
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Notificaciones promocionales", style = MaterialTheme.typography.titleMedium)
                Switch(checked = user?.notificationsEnabled ?: true, onCheckedChange = { viewModel.toggleNotifications(it) })
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = { viewModel.logout(); onLogout() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}