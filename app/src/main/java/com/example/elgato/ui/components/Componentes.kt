package com.example.elgato.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elgato.R
import com.example.elgato.data.remote.dto.MovimientoDto
import com.example.elgato.data.remote.dto.PartidaDto
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

val rojo = Color(0xFFC62828)
val azul = Color(0xFF1565C0)

val partidasEjemplo = listOf(
    PartidaDto(1, "X", "XXXOO----", "X", "2026-12-10T18:30:00.000000Z"),
    PartidaDto(2, "O", "XOXXOOOXX", null, "2026-12-10T18:45:00.000000Z")
)

val partidaEjemplo = PartidaDto(
    1, "X", "XXXOO----", "X", createdAt = "2026-12-10T18:30:00.000000Z",
    movimientos = listOf(MovimientoDto(1, "X", 0), MovimientoDto(2, "O", 3), MovimientoDto(3, "X", 1), MovimientoDto(4, "O", 4), MovimientoDto(5, "X", 2))
)

fun verificarVacio(texto: String): Boolean {
    if (texto.isBlank()) {
        return true
    }
    return false
}

fun verificarCorreo(texto: String): Boolean {
    if (texto.isBlank() || !texto.contains("@") || !texto.contains(".")) {
        return true
    }
    return false
}

fun verificarPassword(texto: String): Boolean {
    if (texto.length < 8) {
        return true
    }
    return false
}

fun casillas(tablero: String): List<String> {
    return tablero.map { if (it == '-') "" else it.toString() }
}

fun fecha(texto: String?): String {
    if (texto == null) {
        return ""
    }
    val hora = Instant.parse(texto).atZone(ZoneId.systemDefault())
    return hora.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
}

fun textoGanador(ganador: String?): String {
    if (ganador == null || ganador == "") {
        return "Empate"
    }
    return "Ganó $ganador"
}

@Composable
fun fotoGato(tamano: Dp) {
    Image(
        painter = painterResource(R.drawable.gato),
        contentDescription = "Gato",
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(tamano).clip(CircleShape)
    )
}

@Composable
fun cargando() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Cargando...", fontSize = 18.sp)
    }
}

@Composable
fun cajaError(texto: String) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.errorContainer)) {
        Text(texto, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun mensajeError(texto: String, reintentar: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        cajaError(texto)
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Button(onClick = reintentar) { Text("Reintentar") }
    }
}

@Composable
fun casilla(valor: String, tamano: Dp, onClick: () -> Unit) {
    val color = if (valor == "X") rojo else azul
    Box(modifier = Modifier.size(tamano).border(1.dp, Color.Gray).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Text(valor, color = color, fontSize = (tamano.value / 2).sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun tablero(casillas: List<String>, tamano: Dp, onClick: (Int) -> Unit = {}) {
    Column {
        for (fila in 0..2) {
            Row {
                for (columna in 0..2) {
                    val posicion = fila * 3 + columna
                    casilla(casillas[posicion], tamano, onClick = { onClick(posicion) })
                }
            }
        }
    }
}

@Composable
fun cajaPartida(partida: PartidaDto, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            tablero(casillas(partida.tablero), 22.dp)
            Spacer(modifier = Modifier.padding(start = 16.dp))
            Column {
                Text(textoGanador(partida.ganador), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Empezó: ${partida.empieza}")
                Text(fecha(partida.fecha), color = Color.Gray, fontSize = 13.sp)
            }
        }
    }
}
