package com.example.elgato.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
)

data class AuthResponse(
    val message: String,
    val user: UserDto,
    val token: String,
    @SerializedName("token_type") val tokenType: String,
)

data class MovimientoDto(
    val numero: Int,
    val jugador: String,
    val posicion: Int,
)

data class PartidaDto(
    val id: Int,
    val empieza: String,
    val tablero: String,
    val ganador: String?,
    val fecha: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    val movimientos: List<MovimientoDto>? = null,
)

data class PartidaResponse(val partida: PartidaDto)

data class HistorialResponse(
    val data: List<PartidaDto>,
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("last_page") val lastPage: Int,
    val total: Int,
)

data class MessageResponse(val message: String)

data class ApiErrorResponse(val message: String, val errors: Map<String, List<String>>? = null)
