package uz.gita.a2048.app

import android.app.Application
import uz.gita.a2048.source.AppPreferences

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppPreferences.init(this)
    }
}