package com.example.alarma2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RootApp { msg -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show() }
            }
        }
    }
}

@Composable
fun RootApp(onToast: (String) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current

    // Estado de ajustes
    var ip by remember { mutableStateOf("http://192.168.1.50") }
    var useReal by remember { mutableStateOf(false) } // arrancamos en MOCK
    var showSettings by remember { mutableStateOf(false) }

    // Auth & Repo
    val auth = remember(ctx) { AuthRepository(ctx) }
    val repo by remember(ip, useReal) {
        mutableStateOf(
            AlarmRepository(if (useReal) AlarmApiReal(ip) else AlarmApiMock())
        )
    }

    var loggedIn by remember { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize()) {
        if (!loggedIn) {
            val scope = rememberCoroutineScope()
            LoginScreen(
                onLogin = { email, pass ->
                    scope.launch(Dispatchers.IO) {
                        val ok = auth.login(email, pass)
                        withContext(Dispatchers.Main) {
                            if (ok) { loggedIn = true; onToast("Inicio correcto") }
                            else onToast("Usuario/contraseña incorrectos")
                        }
                    }
                },
                onRegister = { email, pass ->
                    scope.launch(Dispatchers.IO) {
                        val ok = auth.register(email, pass)
                        withContext(Dispatchers.Main) {
                            if (ok) onToast("Usuario registrado")
                            else onToast("No se pudo registrar (¿ya existe?)")
                        }
                    }
                }
            )
        } else {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Alarma IoT",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold)
                        val modo = if (useReal) "REAL ($ip)" else "MOCK (simulado)"
                        Text("Modo: $modo", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { showSettings = true }) { Text("Ajustes") }
                }

                AlarmaScreen(
                    repo = repo,
                    isMock = !useReal,
                    onLogout = { loggedIn = false }
                )
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            ipInicial = ip,
            useRealInicial = useReal,
            onClose = { showSettings = false },
            onSave = { newIp, real ->
                ip = newIp
                useReal = real
                showSettings = false
            }
        )
    }
}
