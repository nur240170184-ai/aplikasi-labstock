package com.example.projectuas.util

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import com.example.projectuas.R

object ThemeManager {

    private const val PREFS_NAME = "labstock_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    const val MODE_SYSTEM = 0
    const val MODE_LIGHT = 1
    const val MODE_DARK = 2

    fun getThemeMode(context: Context): Int {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_THEME_MODE, MODE_SYSTEM)
    }

    fun setThemeMode(context: Context, mode: Int) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply()
        applyTheme(mode)
    }

    fun applySavedTheme(context: Context) {
        applyTheme(getThemeMode(context))
    }

    private fun applyTheme(mode: Int) {
        val nightMode = when (mode) {
            MODE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    fun isDarkModeActive(context: Context): Boolean {
        return when (getThemeMode(context)) {
            MODE_DARK -> true
            MODE_LIGHT -> false
            else -> {
                val nightFlags =
                    context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                nightFlags == Configuration.UI_MODE_NIGHT_YES
            }
        }
    }

    fun toggleLightDark(context: Context) {
        val nextMode = if (isDarkModeActive(context)) MODE_LIGHT else MODE_DARK
        setThemeMode(context, nextMode)
    }

    fun getThemeLabel(context: Context): String {
        return when (getThemeMode(context)) {
            MODE_LIGHT -> context.getString(R.string.theme_mode_light)
            MODE_DARK -> context.getString(R.string.theme_mode_dark)
            else -> context.getString(R.string.theme_mode_system)
        }
    }
}
