package com.example.elgato.ui.screens.gato

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.elgato.ui.components.azul
import com.example.elgato.ui.components.cajaError
import com.example.elgato.ui.components.fotoGato
import com.example.elgato.ui.components.rojo
import com.example.elgato.ui.components.tablero
import com.example.elgato.ui.components.textoGanador
import com.example.elgato.ui.theme.ELGATOTheme

@Composable
fun GatoScreen(onHistorialClick: () -> Unit, onSessionClosed: () -> Unit, viewmodel: GatoViewModel = viewModel(factory = GatoViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(state.sesionCerrada) {
        if (state.sesionCerrada) {
            onSessionClosed()
        }
    }

    GatoContenido(
        state = state,
        onEmpezar = { viewmodel.empezar(it) },
        onJugar = { viewmodel.jugar(it) },
        onReintentar = { viewmodel.guardar() },
        onNuevaPartida = { viewmodel.nuevaPartida() },
        onHistorialClick = onHistorialClick,
        onCerrarSesion = { viewmodel.cerrarSesion() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GatoContenido(
    state: GatoState,
    onEmpezar: (String) -> Unit,
    onJugar: (Int) -> Unit,
    onReintentar: () -> Unit,
    onNuevaPartida: () -> Unit,
    onHistorialClick: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("El Gato") },
                actions = {
                    IconButton(onClick = onHistorialClick) { Icon(Icons.Outlined.History, contentDescription = "Historial") }
                    IconButton(onClick = onCerrarSesion) { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Cerrar sesión") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            if (!state.jugando) {
                fotoGato(120.dp)
                Spacer(modifier = Modifier.padding(top = 16.dp))
                Text("¿Quién empieza?", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.padding(top = 24.dp))
                Row {
                    Button(onClick = { onEmpezar("X") }, colors = ButtonDefaults.buttonColors(rojo), modifier = Modifier.size(100.dp)) {
                        Text("X", fontSize = 40.sp)
                    }
                    Spacer(modifier = Modifier.padding(start = 24.dp))
                    Button(onClick = { onEmpezar("O") }, colors = ButtonDefaults.buttonColors(azul), modifier = Modifier.size(100.dp)) {
                        Text("O", fontSize = 40.sp)
                    }
                }
            } else {
                val terminado = state.ganador != "" || state.empate
                if (terminado) {
                    Text(textoGanador(state.ganador), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text("Turno de ${state.turno}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (state.turno == "X") rojo else azul)
                }
                Spacer(modifier = Modifier.padding(top = 24.dp))
                tablero(state.tablero, 96.dp, onClick = onJugar)
                Spacer(modifier = Modifier.padding(top = 24.dp))

                if (state.guardando) {
                    Text("Guardando...")
                }
                if (state.guardado) {
                    Text("Partida guardada en tu historial", color = Color.Gray)
                }
                if (state.mensaje != "") {
                    cajaError(state.mensaje)
                    Spacer(modifier = Modifier.padding(top = 8.dp))
                    Button(onClick = onReintentar) { Text("Reintentar") }
                }
                if (terminado && !state.guardando) {
                    Spacer(modifier = Modifier.padding(top = 16.dp))
                    Button(onClick = onNuevaPartida, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Nueva partida") }
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prGatoElegir() {
    ELGATOTheme {
        GatoContenido(GatoState(), {}, {}, {}, {}, {}, {})
    }
}

@Composable
@Preview(showBackground = true)
fun prGatoJugando() {
    ELGATOTheme {
        GatoContenido(GatoState(jugando = true, turno = "O", tablero = listOf("X", "", "", "", "O", "", "", "", "X")), {}, {}, {}, {}, {}, {})
    }
}
