package com.khan.journalapplication.offline


import android.content.Context
import androidx.core.content.edit

object OfflineModePreferences {

    private const val PREFERENCES = "offline_mode_preferences"
    private const val OFFLINE_MODE_ENABLED = "offline_mode_enabled"

    fun isEnabled(context: Context): Boolean {
        return context
            .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getBoolean(OFFLINE_MODE_ENABLED, false)
    }

    fun setEnabled(
        context: Context,
        enabled: Boolean
    ) {
        context
            .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit {
                putBoolean(OFFLINE_MODE_ENABLED, enabled)
            }
    }
}