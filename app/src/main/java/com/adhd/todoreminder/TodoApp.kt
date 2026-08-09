package com.adhd.todoreminder

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.adhd.todoreminder.data.Prefs

class TodoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        applyThemeMode(Prefs.getThemeMode(this))
    }

    companion object {
        fun applyThemeMode(mode: Int) {
            val nightMode = when (mode) {
                Prefs.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                Prefs.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }
}
