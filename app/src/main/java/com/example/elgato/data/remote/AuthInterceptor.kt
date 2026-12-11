package com.example.elgato.data.remote

import com.example.elgato.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.token.first() }
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .header("ngrok-skip-browser-warning", "true") // para que ngrok no mande su pagina de aviso
            .apply { if (token != null) header("Authorization", "Bearer " + token) }
            .build()

        val response = chain.proceed(request)

        // si el token ya expiro se borra para regresar al login
        val path = request.url.encodedPath
        val esLoginORegistro = path.endsWith("/login") || path.endsWith("/register")
        if (response.code == 401 && token != null && !esLoginORegistro) {
            runBlocking { tokenManager.clear() }
        }
        return response
    }
}
