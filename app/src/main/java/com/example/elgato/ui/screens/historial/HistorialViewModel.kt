package com.example.elgato.ui.screens.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.elgato.ElGatoApp
import com.example.elgato.data.ApiResult
import com.example.elgato.data.remote.dto.PartidaDto
import com.example.elgato.data.repository.PartidaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistorialState(
    val cargando: Boolean = true,
    val mensaje: String = "",
    val partidas: List<PartidaDto> = emptyList(),
    val pagina: Int = 1,
    val ultimaPagina: Int = 1,
    val total: Int = 0
)

class HistorialViewModel(private val repository: PartidaRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HistorialState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        _uiState.update { it.copy(cargando = true, mensaje = "") }
        viewModelScope.launch {
            when (val result = repository.historial(1)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(cargando = false, partidas = result.data.data, pagina = 1, ultimaPagina = result.data.lastPage, total = result.data.total)
                }
                is ApiResult.Error -> _uiState.update { it.copy(cargando = false, mensaje = result.message) }
            }
        }
    }

    fun verMas() {
        val siguiente = _uiState.value.pagina + 1
        viewModelScope.launch {
            when (val result = repository.historial(siguiente)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(partidas = it.partidas + result.data.data, pagina = siguiente, ultimaPagina = result.data.lastPage)
                }
                is ApiResult.Error -> _uiState.update { it.copy(mensaje = result.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ElGatoApp
                HistorialViewModel(app.container.partidaRepository)
            }
        }
    }
}
