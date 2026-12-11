package com.example.elgato.ui.screens.historial

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import com.example.elgato.ui.components.cargando
import com.example.elgato.ui.components.casillas
import com.example.elgato.ui.components.fecha
import com.example.elgato.ui.components.mensajeError
import com.example.elgato.ui.components.partidaEjemplo
import com.example.elgato.ui.components.tablero
import com.example.elgato.ui.components.textoGanador
import com.example.elgato.ui.theme.ELGATOTheme

@Composable
fun PartidaDetailScreen(id: Int, onBack: () -> Unit, viewmodel: PartidaDetailViewModel = viewModel(factory = PartidaDetailViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewmodel.cargar(id)
    }

    PartidaDetailContenido(state, onBack, onReintentar = { viewmodel.cargar(id) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartidaDetailContenido(state: PartidaDetailState, onBack: () -> Unit, onReintentar: () -> Unit) {
    val partida = state.partida

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Partida #${partida?.id ?: ""}") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.cargando) {
                cargando()
            } else if (partida == null) {
                mensajeError(state.mensaje, reintentar = onReintentar)
            } else {
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(textoGanador(partida.ganador), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Empezó: ${partida.empieza}")
                    Text(fecha(partida.createdAt), color = Color.Gray)
                    Spacer(modifier = Modifier.padding(top = 16.dp))
                    tablero(casillas(partida.tablero), 80.dp)
                    Spacer(modifier = Modifier.padding(top = 24.dp))
                    Text("Jugadas", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                    partida.movimientos.orEmpty().forEach { movimiento ->
                        Text("${movimiento.numero}. ${movimiento.jugador} → casilla ${movimiento.posicion}", modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prPartidaDetail() {
    ELGATOTheme {
        PartidaDetailContenido(PartidaDetailState(cargando = false, partida = partidaEjemplo), {}, {})
    }
}
