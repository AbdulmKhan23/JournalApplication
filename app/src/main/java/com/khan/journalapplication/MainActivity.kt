package com.khan.journalapplication

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import com.khan.journalapplication.navigation.JournalNavGraph
import com.khan.journalapplication.presentation.OnBoardingScreen.OnboardingPreferences
import com.khan.journalapplication.presentation.OnBoardingScreen.OnboardingScreen
import com.khan.journalapplication.presentation.SplashScreen.AnimatedSplashScreen
import com.khan.journalapplication.ui.theme.JournalApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge()

        setContent {
            JournalApplicationTheme {

                var onboardingCompleted by rememberSaveable {
                    mutableStateOf(
                        OnboardingPreferences.isCompleted(this@MainActivity)
                    )
                }
                var splashFinished by rememberSaveable {
                    mutableStateOf(false)
                }

                if (!splashFinished) {
                    AnimatedSplashScreen(
                        onAnimationFinished = {
                            splashFinished = true
                        }
                    )
                } else if (!onboardingCompleted) {
                    OnboardingScreen(
                        onFinished = {
                            OnboardingPreferences.markCompleted(this@MainActivity)
                            onboardingCompleted = true
                        }
                    )
                } else {
                    PinGate {
                        JournalNavGraph()
                    }
                }
            }
        }
    }
}
