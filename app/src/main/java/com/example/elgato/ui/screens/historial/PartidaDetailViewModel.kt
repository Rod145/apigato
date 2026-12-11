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

data class PartidaDetailState(
    val cargando: Boolean = true,
    val mensaje: String = "",
    val partida: PartidaDto? = null
)

class PartidaDetailViewModel(private val repository: PartidaRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PartidaDetailState())
    val uiState = _uiState.asStateFlow()

    fun cargar(id: Int) {
        _uiState.update { it.copy(cargando = true, mensaje = "") }
        viewModelScope.launch {
            when (val result = repository.verPartida(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(cargando = false, partida = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(cargando = false, mensaje = result.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ElGatoApp
                PartidaDetailViewModel(app.container.partidaRepository)
            }
        }
    }
}
