package com.example.elgato.ui.screens.gato

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.elgato.ElGatoApp
import com.example.elgato.data.ApiResult
import com.example.elgato.data.repository.AuthRepository
import com.example.elgato.data.repository.PartidaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GatoState(
    val jugando: Boolean = false,
    val empieza: String = "X",
    val turno: String = "X",
    val tablero: List<String> = List(9) { "" },
    val movimientos: List<Int> = emptyList(),
    val ganador: String = "",
    val empate: Boolean = false,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val mensaje: String = "",
    val sesionCerrada: Boolean = false
)

// las 8 formas de ganar (3 filas, 3 columnas y 2 diagonales)
val lineas = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6)
)

// regresa "X" u "O" si alguien hizo 3 en linea, si no regresa ""
fun revisarGanador(tablero: List<String>): String {
    for (linea in lineas) {
        val a = tablero[linea[0]]
        if (a != "" && a == tablero[linea[1]] && a == tablero[linea[2]]) {
            return a
        }
    }
    return ""
}

class GatoViewModel(private val partidaRepository: PartidaRepository, private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(GatoState())
    val uiState = _uiState.asStateFlow()

    fun empezar(quien: String) {
        _uiState.update { GatoState(jugando = true, empieza = quien, turno = quien) }
    }

    fun jugar(posicion: Int) {
        val state = _uiState.value
        val terminado = state.ganador != "" || state.empate
        if (terminado || state.tablero[posicion] != "") {
            return
        }

        val tablero = state.tablero.toMutableList()
        tablero[posicion] = state.turno
        val movimientos = state.movimientos + posicion
        val ganador = revisarGanador(tablero)
        val empate = ganador == "" && movimientos.size == 9
        val siguiente = if (state.turno == "X") "O" else "X"

        _uiState.update { it.copy(tablero = tablero, movimientos = movimientos, turno = siguiente, ganador = ganador, empate = empate) }

        // cuando se acaba la partida se manda a la api
        if (ganador != "" || empate) {
            guardar()
        }
    }

    fun guardar() {
        val state = _uiState.value
        _uiState.update { it.copy(guardando = true, mensaje = "") }
        viewModelScope.launch {
            when (val result = partidaRepository.guardar(state.empieza, state.movimientos)) {
                is ApiResult.Success -> _uiState.update { it.copy(guardando = false, guardado = true) }
                is ApiResult.Error -> _uiState.update { it.copy(guardando = false, mensaje = result.message) }
            }
        }
    }

    fun nuevaPartida() {
        _uiState.update { GatoState() }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(sesionCerrada = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ElGatoApp
                GatoViewModel(app.container.partidaRepository, app.container.authRepository)
            }
        }
    }
}
