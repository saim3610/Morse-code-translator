package com.example

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.AnticipateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MorseStudioTheme
import com.example.ui.viewmodels.MorseMainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Setup logo scaling & fade-out animation when splash screen exits
        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            val iconView = splashScreenViewProvider.iconView

            val scaleX = ObjectAnimator.ofFloat(iconView, View.SCALE_X, 1f, 1.2f, 0.8f)
            val scaleY = ObjectAnimator.ofFloat(iconView, View.SCALE_Y, 1f, 1.2f, 0.8f)
            val alpha = ObjectAnimator.ofFloat(splashScreenViewProvider.view, View.ALPHA, 1f, 0f)

            scaleX.duration = 400L
            scaleY.duration = 400L
            alpha.duration = 400L

            scaleX.interpolator = AnticipateInterpolator()
            scaleY.interpolator = AnticipateInterpolator()

            alpha.doOnEnd {
                splashScreenViewProvider.remove()
            }

            scaleX.start()
            scaleY.start()
            alpha.start()
        }

        enableEdgeToEdge()
        setContent {
            val mainViewModel: MorseMainViewModel = viewModel()
            val userPrefs by mainViewModel.userPreferences.collectAsState()

            MorseStudioTheme(themeMode = userPrefs.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(mainViewModel = mainViewModel)
                }
            }
        }
    }
}
