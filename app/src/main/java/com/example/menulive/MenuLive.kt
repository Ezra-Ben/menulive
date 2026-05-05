package com.example.menulive

import android.app.Application
import com.example.menulive.data.AppContainer

class MenuLiveApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer
    }
}