package com.example.alarma2

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable
fun AlarmaScreen(repo: AlarmRepository, isMock: Boolean, onLogout: () -> Unit = {}) {
    var alarma by remember { mutableStateOf(false) }
    var mov by remember { mutableStateOf(false) }
    var connOk by remember { mutableStateOf(isMock) } // MOCK empieza OK
    val scope = rememberCoroutineScope()

    // Polling 1 s
    LaunchedEffect(repo, isMock) {
        while (isActive) {
            val st = withContext(Dispatchers.IO) { repo.status() }
            if (st != null) {
                alarma = st.alarma
                mov = st.mov
                connOk = true
            } else if (!isMock) {
                connOk = false
            }
            delay(1000)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Alarma IoT", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text("Alarma: " + if (alarma) "ACTIVA" else "DESACTIVADA", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("Movimiento: " + if (mov) "DETECTADO" else "SIN MOVIMIENTO", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = {
                val prev = alarma
                alarma = true
                scope.launch(Dispatchers.IO) {
                    val ok = try { repo.on() } catch (_: Exception) { false }
                    withContext(Dispatchers.Main) {
                        if (!ok) alarma = prev else connOk = true
                    }
                }
            }) { Text("Activar") }

            Button(onClick = {
                val prev = alarma
                alarma = false
                mov = false
                scope.launch(Dispatchers.IO) {
                    val ok = try { repo.off() } catch (_: Exception) { false }
                    withContext(Dispatchers.Main) {
                        if (!ok) alarma = prev else connOk = true
                    }
                }
            }) { Text("Desactivar") }
        }

        Spacer(Modifier.height(24.dp))
        Text("Conexión: " + if (connOk) "OK" else "ERROR")

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onLogout) { Text("Cerrar sesión") }
    }
}

