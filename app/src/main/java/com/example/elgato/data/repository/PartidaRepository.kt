package com.example.elgato.data.repository

import com.example.elgato.data.remote.GatoApiService
import com.example.elgato.data.remote.dto.GuardarPartidaRequest
import com.example.elgato.data.safeApiCall

class PartidaRepository(private val api: GatoApiService) {

    suspend fun guardar(empieza: String, movimientos: List<Int>) =
        safeApiCall { api.guardarPartida(GuardarPartidaRequest(empieza, movimientos)).partida }

    suspend fun historial(page: Int = 1) = safeApiCall { api.historial(page) }

    suspend fun verPartida(id: Int) = safeApiCall { api.verPartida(id).partida }
}
