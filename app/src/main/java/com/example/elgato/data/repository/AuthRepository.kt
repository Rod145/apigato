package com.example.elgato.data.repository

import com.example.elgato.data.ApiResult
import com.example.elgato.data.local.TokenManager
import com.example.elgato.data.remote.GatoApiService
import com.example.elgato.data.remote.dto.AuthResponse
import com.example.elgato.data.remote.dto.LoginRequest
import com.example.elgato.data.remote.dto.RegisterRequest
import com.example.elgato.data.remote.dto.UserDto
import com.example.elgato.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: GatoApiService, private val tokenManager: TokenManager) {

    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { it != null }

    suspend fun login(email: String, password: String): ApiResult<UserDto> =
        guardarSesion(safeApiCall { api.login(LoginRequest(email, password)) })

    suspend fun register(request: RegisterRequest): ApiResult<UserDto> =
        guardarSesion(safeApiCall { api.register(request) })

    private suspend fun guardarSesion(result: ApiResult<AuthResponse>): ApiResult<UserDto> =
        when (result) {
            is ApiResult.Success -> {
                tokenManager.save(result.data.token, result.data.user.name)
                ApiResult.Success(result.data.user)
            }
            is ApiResult.Error -> result
        }

    suspend fun logout() {
        safeApiCall { api.logout() }
        tokenManager.clear()
    }
}
