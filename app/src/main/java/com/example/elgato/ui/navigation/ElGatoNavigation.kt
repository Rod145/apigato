package com.example.elgato.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.elgato.di.AppContainer
import com.example.elgato.ui.screens.auth.LoginScreen
import com.example.elgato.ui.screens.auth.RegisterScreen
import com.example.elgato.ui.screens.gato.GatoScreen
import com.example.elgato.ui.screens.historial.HistorialScreen
import com.example.elgato.ui.screens.historial.PartidaDetailScreen
import com.example.elgato.ui.screens.splash.SplashScreen

@Composable
fun ElGatoNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }
    val activity = LocalActivity.current

    // si el token se borra (expiro o cerro sesion) se regresa al login
    val isLoggedIn by container.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = true)
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn && navigator.current !in listOf(Splash, Login, Register)) {
            navigator.replaceAll(Login)
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { if (!navigator.goBack()) activity?.finish() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Splash> {
                SplashScreen(onResult = { logged ->
                    if (logged) navigator.replaceAll(Gato) else navigator.replaceAll(Login)
                })
            }
            entry<Login> {
                LoginScreen(
                    onLoggedIn = { navigator.replaceAll(Gato) },
                    onRegisterClick = { navigator.navigate(Register) },
                )
            }
            entry<Register> {
                RegisterScreen(
                    onBack = { navigator.goBack() },
                    onRegistered = { navigator.replaceAll(Gato) },
                )
            }
            entry<Gato> {
                GatoScreen(
                    onHistorialClick = { navigator.navigate(Historial) },
                    onSessionClosed = { navigator.replaceAll(Login) },
                )
            }
            entry<Historial> {
                HistorialScreen(
                    onBack = { navigator.goBack() },
                    onPartidaClick = { id -> navigator.navigate(PartidaDetail(id)) },
                )
            }
            entry<PartidaDetail> { key ->
                PartidaDetailScreen(
                    id = key.id,
                    onBack = { navigator.goBack() },
                )
            }
        },
    )
}
