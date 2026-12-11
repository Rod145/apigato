package com.example.elgato.ui.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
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
import com.example.elgato.ui.theme.ELGATOTheme

@Composable
fun SplashScreen(onResult: (Boolean) -> Unit, viewmodel: SplashViewModel = viewModel(factory = SplashViewModel.Factory)) {
    val state = viewmodel.uiState.collectAsState().value

    LaunchedEffect(state.revisado) {
        if (state.revisado) {
            onResult(state.hayToken)
        }
    }

    SplashContenido()
}

@Composable
fun SplashContenido() {
    Column(modifier = Modifier.fillMaxSize().background(azul), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("X O", color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Text("El Gato", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.padding(top = 24.dp))
        Text("Cargando...", color = Color.White)
    }
}

@Composable
@Preview(showBackground = true)
fun prSplash() {
    ELGATOTheme {
        SplashContenido()
    }
}
