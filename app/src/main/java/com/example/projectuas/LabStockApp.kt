package com.example.projectuas

import android.app.Application
import com.example.projectuas.util.ThemeManager

class LabStockApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemeManager.applySavedTheme(this)
    }
}
