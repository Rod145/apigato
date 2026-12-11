package com.example.elgato

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.elgato.ui.navigation.ElGatoNavigation
import com.example.elgato.ui.theme.ELGATOTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ElGatoApp).container
        setContent {
            ELGATOTheme { ElGatoNavigation(container) }
        }
    }
}
