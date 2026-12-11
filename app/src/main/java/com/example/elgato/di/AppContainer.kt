package com.example.elgato.di

import android.content.Context
import com.example.elgato.data.local.TokenManager
import com.example.elgato.data.remote.NetworkModule
import com.example.elgato.data.repository.AuthRepository
import com.example.elgato.data.repository.PartidaRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val api = NetworkModule.createApi(tokenManager)
    val authRepository = AuthRepository(api, tokenManager)
    val partidaRepository = PartidaRepository(api)
}
