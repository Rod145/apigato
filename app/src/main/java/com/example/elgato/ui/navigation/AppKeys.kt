package com.example.elgato.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Splash : NavKey
@Serializable data object Login : NavKey
@Serializable data object Register : NavKey
@Serializable data object Gato : NavKey
@Serializable data object Historial : NavKey
@Serializable data class PartidaDetail(val id: Int) : NavKey
