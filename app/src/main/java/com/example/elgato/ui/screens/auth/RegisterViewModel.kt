package com.example.elgato.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.elgato.ElGatoApp
import com.example.elgato.data.ApiResult
import com.example.elgato.data.remote.dto.RegisterRequest
import com.example.elgato.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmar: String = "",
    val errorNombre: Boolean = false,
    val errorEmail: Boolean = false,
    val errorPassword: Boolean = false,
    val errorConfirmar: Boolean = false,
    val cargando: Boolean = false,
    val mensaje: String = "",
    val registrado: Boolean = false
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterState())
    val uiState = _uiState.asStateFlow()

    fun nombre(texto: String) {
        _uiState.update { it.copy(nombre = texto) }
    }

    fun email(texto: String) {
        _uiState.update { it.copy(email = texto) }
    }

    fun password(texto: String) {
        _uiState.update { it.copy(password = texto) }
    }

    fun confirmar(texto: String) {
        _uiState.update { it.copy(confirmar = texto) }
    }

    fun errorNombre(bol: Boolean) {
        _uiState.update { it.copy(errorNombre = bol) }
    }

    fun errorEmail(bol: Boolean) {
        _uiState.update { it.copy(errorEmail = bol) }
    }

    fun errorPassword(bol: Boolean) {
        _uiState.update { it.copy(errorPassword = bol) }
    }

    fun errorConfirmar(bol: Boolean) {
        _uiState.update { it.copy(errorConfirmar = bol) }
    }

    fun registrar() {
        val state = _uiState.value
        _uiState.update { it.copy(cargando = true, mensaje = "") }
        viewModelScope.launch {
            val request = RegisterRequest(state.nombre.trim(), state.email.trim(), state.password, state.confirmar)
            when (val result = authRepository.register(request)) {
                is ApiResult.Success -> _uiState.update { it.copy(cargando = false, registrado = true) }
                is ApiResult.Error -> _uiState.update { it.copy(cargando = false, mensaje = result.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ElGatoApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }
}
