package com.ariftxn.wetime

import android.app.Application
import com.ariftxn.wetime.data.WetimeRepository

class WetimeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
        repository = WetimeRepository(this)
    }

    companion object {
        lateinit var instance: WetimeApp
            private set

        lateinit var repository: WetimeRepository
            private set
    }
}
