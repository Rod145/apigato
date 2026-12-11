package com.example.elgato.ui.screens.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.elgato.ui.components.cajaPartida
import com.example.elgato.ui.components.cargando
import com.example.elgato.ui.components.fotoGato
import com.example.elgato.ui.components.mensajeError
import com.example.elgato.ui.components.partidasEjemplo
import com.example.elgato.ui.theme.ELGATOTheme

@Composable
fun HistorialScreen(onBack: () -> Unit, onPartidaClick: (Int) -> Unit, viewmodel: HistorialViewModel = viewModel(factory = HistorialViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(Unit) {
        viewmodel.cargar()
    }

    HistorialContenido(state, onBack, onPartidaClick, onReintentar = { viewmodel.cargar() }, onVerMas = { viewmodel.verMas() })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialContenido(state: HistorialState, onBack: () -> Unit, onPartidaClick: (Int) -> Unit, onReintentar: () -> Unit, onVerMas: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial (${state.total})") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.cargando) {
                cargando()
            } else if (state.mensaje != "" && state.partidas.isEmpty()) {
                mensajeError(state.mensaje, reintentar = onReintentar)
            } else if (state.partidas.isEmpty()) {
                Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    fotoGato(120.dp)
                    Spacer(modifier = Modifier.padding(top = 16.dp))
                    Text("Aún no has jugado ninguna partida")
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.partidas) { partida ->
                        cajaPartida(partida, onClick = { onPartidaClick(partida.id) })
                    }
                    if (state.pagina < state.ultimaPagina) {
                        item {
                            OutlinedButton(onClick = onVerMas, modifier = Modifier.fillMaxWidth()) { Text("Ver más") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun prHistorial() {
    ELGATOTheme {
        HistorialContenido(HistorialState(cargando = false, partidas = partidasEjemplo, total = 2), {}, {}, {}, {})
    }
}
