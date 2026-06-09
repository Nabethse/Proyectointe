package com.nabethse.integrador.features.home.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nabethse.integrador.core.data.SecurityManager

@Composable
fun HomeScreen(
    username: String,
    securityManager: SecurityManager,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Estado para los datos sensibles
    var sensitiveData by remember { mutableStateOf(securityManager.getSensitiveData()) }

    // Listener para detectar cambios en SharedPreferences y actualizar la UI
    LaunchedEffect(Unit) {
        // En una app real usaríamos un Flow o LiveData, pero para este ejercicio
        // podemos refrescar periódicamente o usar un listener.
        // Simulamos el refresco para detectar el borrado remoto de FCM.
        while(true) {
            sensitiveData = securityManager.getSensitiveData()
            kotlinx.coroutines.delay(1000) 
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Panel de Control Seguro",
            style = MaterialTheme.typography.headlineLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Datos Sensibles (Almacenamiento Encriptado)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                
                sensitiveData.forEach { (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "$label:", fontWeight = FontWeight.Medium)
                        Text(
                            text = value ?: "ELIMINADO",
                            color = if (value == null) Color.Red else Color.Unspecified,
                            fontWeight = if (value == null) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Usuario conectado: $username",
            style = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar Sesión")
        }
    }
}
