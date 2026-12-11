package com.example.elgato

import android.app.Application
import com.example.elgato.di.AppContainer

class ElGatoApp : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
