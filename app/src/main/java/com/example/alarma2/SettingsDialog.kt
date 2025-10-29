package com.example.alarma2

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsDialog(
    ipInicial: String,
    useRealInicial: Boolean,
    onClose: () -> Unit,
    onSave: (String, Boolean) -> Unit
) {
    var ip by remember { mutableStateOf(ipInicial) }
    var real by remember { mutableStateOf(useRealInicial) }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Ajustes de conexión") },
        text = {
            Column {
                OutlinedTextField(
                    value = ip,
                    onValueChange = { ip = it },
                    label = { Text("IP/URL del Arduino (ej: http://192.168.1.50)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row {
                    Switch(checked = real, onCheckedChange = { real = it })
                    Spacer(Modifier.width(8.dp))
                    Text(if (real) "Modo REAL (Wi-Fi)" else "Modo MOCK (simulado)")
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(ip, real) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancelar") } }
    )
}
