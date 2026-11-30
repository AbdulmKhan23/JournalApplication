package com.khan.journalapplication.presentation.OnBoardingScreen


import android.content.Context
import androidx.core.content.edit

object OnboardingPreferences {

    private const val PREFERENCES_NAME = "onboarding_preferences"
    private const val ONBOARDING_COMPLETED = "onboarding_completed"

    fun isCompleted(context: Context): Boolean {
        return context
            .getSharedPreferences(
                PREFERENCES_NAME,
                Context.MODE_PRIVATE
            )
            .getBoolean(ONBOARDING_COMPLETED, false)
    }

    fun markCompleted(context: Context) {
        context
            .getSharedPreferences(
                PREFERENCES_NAME,
                Context.MODE_PRIVATE
            )
            .edit {
                putBoolean(ONBOARDING_COMPLETED, true)
            }
    }
}