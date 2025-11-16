package com.example.utafoodmarket

import android.app.Application
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

/**
 * Application class to initialize app-wide settings like theme
 */
class UTAFoodMarketApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Apply saved theme preference on app startup
        val sharedPreferences = getSharedPreferences("UTAFoodMarketPrefs", MODE_PRIVATE)
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}


