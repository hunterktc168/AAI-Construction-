package com.blueprint.app

import android.app.Application
import com.blueprint.app.di.AppContainer

class BlueprintApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
