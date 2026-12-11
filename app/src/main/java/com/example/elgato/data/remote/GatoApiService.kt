package com.example.elgato.data.remote

import com.example.elgato.data.remote.dto.AuthResponse
import com.example.elgato.data.remote.dto.GuardarPartidaRequest
import com.example.elgato.data.remote.dto.HistorialResponse
import com.example.elgato.data.remote.dto.LoginRequest
import com.example.elgato.data.remote.dto.MessageResponse
import com.example.elgato.data.remote.dto.PartidaResponse
import com.example.elgato.data.remote.dto.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GatoApiService {
    @POST("register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("logout")
    suspend fun logout(): MessageResponse

    @POST("gato/guardar")
    suspend fun guardarPartida(@Body body: GuardarPartidaRequest): PartidaResponse

    @GET("gato/historial")
    suspend fun historial(@Query("page") page: Int = 1): HistorialResponse

    @GET("gato/partida/{id}")
    suspend fun verPartida(@Path("id") id: Int): PartidaResponse
}
