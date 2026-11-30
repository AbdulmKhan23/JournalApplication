package com.khan.journalapplication.notification


import android.content.Context
import androidx.core.content.edit

object ReminderPreferences {

    private const val PREFERENCES = "reminder_preferences"
    private const val ENABLED = "reminder_enabled"
    private const val HOUR = "reminder_hour"
    private const val MINUTE = "reminder_minute"

    fun isEnabled(context: Context): Boolean {
        return preferences(context).getBoolean(ENABLED, false)
    }

    fun getHour(context: Context): Int {
        return preferences(context).getInt(HOUR, 20)
    }

    fun getMinute(context: Context): Int {
        return preferences(context).getInt(MINUTE, 0)
    }

    fun save(
        context: Context,
        hour: Int,
        minute: Int
    ) {
        preferences(context)
            .edit {
                putBoolean(ENABLED, true)
                    .putInt(HOUR, hour)
                    .putInt(MINUTE, minute)
            }
    }

    fun disable(context: Context) {
        preferences(context)
            .edit {
                putBoolean(ENABLED, false)
            }
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREFERENCES,
            Context.MODE_PRIVATE
        )
}