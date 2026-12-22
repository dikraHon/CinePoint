package com.app.cinepoint

import android.app.Application
import com.app.cinepoint.di.AppComponent
import com.app.cinepoint.di.DaggerAppComponent

class CinePointApp : Application() {
    val appComponent: AppComponent by lazy {
        DaggerAppComponent.factory().create(applicationContext)
    }
}
