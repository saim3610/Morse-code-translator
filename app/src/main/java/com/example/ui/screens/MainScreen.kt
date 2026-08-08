package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.morse.MorseEngine
import com.example.ui.components.PillBottomNavigation
import com.example.ui.theme.appColors
import com.example.ui.viewmodels.AudioDecoderViewModel
import com.example.ui.viewmodels.LearnQuizViewModel
import com.example.ui.viewmodels.MorseMainViewModel
import com.example.ui.viewmodels.ScreenRoute
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    mainViewModel: MorseMainViewModel = viewModel(),
    audioDecoderViewModel: AudioDecoderViewModel = viewModel(),
    learnQuizViewModel: LearnQuizViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteString = navBackStackEntry?.destination?.route
    val currentRoute = ScreenRoute.fromRoute(currentRouteString)

    val scope = rememberCoroutineScope()
    var showOverflowMenu by remember { mutableStateOf(false) }

    fun navigateToRoute(route: ScreenRoute) {
        mainViewModel.navigateTo(route)
        navController.navigate(route.route) {
            launchSingleTop = true
        }
    }

    fun navigateBottomTab(route: ScreenRoute) {
        mainViewModel.navigateTo(route)
        navController.navigate(route.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val userPrefs by mainViewModel.userPreferences.collectAsState()
    val startDestination = ScreenRoute.Splash.route

    val screenTitle = when (currentRoute) {
        ScreenRoute.Splash -> ""
        ScreenRoute.Onboarding -> "Welcome to Morse Studio"
        ScreenRoute.Dashboard -> "Morse Studio"
        ScreenRoute.TextToMorse -> "Text → Morse"
        ScreenRoute.MorseToText -> "Morse → Text"
        ScreenRoute.AudioDecoder -> "Audio Decoder"
        ScreenRoute.Flashlight -> "Flashlight Translator"
        ScreenRoute.LearnMorse -> "Learn Morse"
        ScreenRoute.PracticeQuiz -> "Practice Quiz"
        ScreenRoute.History -> "Translation History"
        ScreenRoute.Favorites -> "Favorite Phrases"
        ScreenRoute.Settings -> "App Settings"
        ScreenRoute.About -> "About App"
        ScreenRoute.PrivacyPolicy -> "Privacy Policy"
    }

    Scaffold(
        topBar = {
            if (currentRoute != ScreenRoute.Splash) {
                TopAppBar(
                    title = {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    navigationIcon = {
                        if (currentRoute != ScreenRoute.Dashboard) {
                            IconButton(
                                onClick = {
                                    if (!navController.popBackStack()) {
                                        navigateToRoute(ScreenRoute.Dashboard)
                                    }
                                },
                                modifier = Modifier.testTag("top_bar_back")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.appColors.primaryAccent,
                                                MaterialTheme.appColors.secondaryAccent
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ElectricBolt,
                                    contentDescription = "Logo",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { navigateToRoute(ScreenRoute.History) },
                            modifier = Modifier.testTag("top_bar_search")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }

                        IconButton(
                            onClick = { showOverflowMenu = true },
                            modifier = Modifier.testTag("top_bar_overflow")
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }

                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("⚡ Emergency SOS Flash") },
                                onClick = {
                                    showOverflowMenu = false
                                    navigateToRoute(ScreenRoute.Flashlight)
                                    scope.launch {
                                        mainViewModel.player.playMorseSequence(
                                            morseCode = "... --- ...",
                                            enableAudio = false,
                                            enableFlash = true,
                                            enableVibration = true
                                        )
                                    }
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("📋 Copy Morse Dictionary") },
                                onClick = {
                                    showOverflowMenu = false
                                    val dictStr = MorseEngine.getAllDictionary().entries.joinToString("\n") { "${it.key} : ${it.value}" }
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Morse Dictionary", dictStr))
                                    Toast.makeText(context, "Morse Dictionary Copied!", Toast.LENGTH_SHORT).show()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("★ View Favorites") },
                                onClick = {
                                    showOverflowMenu = false
                                    navigateToRoute(ScreenRoute.Favorites)
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("⚙️ Settings") },
                                onClick = {
                                    showOverflowMenu = false
                                    navigateToRoute(ScreenRoute.Settings)
                                }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            if (currentRoute != ScreenRoute.Splash) {
                PillBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navigateBottomTab(route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(ScreenRoute.Splash.route) {
                SplashScreen(
                    onSplashFinished = {
                        val targetRoute = if (userPrefs.onboardingCompleted) ScreenRoute.Dashboard.route else ScreenRoute.Onboarding.route
                        navController.navigate(targetRoute) {
                            popUpTo(ScreenRoute.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(ScreenRoute.Onboarding.route) {
                OnboardingScreen(
                    onFinishOnboarding = {
                        mainViewModel.repository.preferencesManager.setOnboardingCompleted(true)
                        navController.navigate(ScreenRoute.Dashboard.route) {
                            popUpTo(ScreenRoute.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(ScreenRoute.Dashboard.route) {
                DashboardScreen(onNavigate = { route -> navigateToRoute(route) })
            }
            composable(ScreenRoute.TextToMorse.route) {
                TextToMorseScreen(viewModel = mainViewModel)
            }
            composable(ScreenRoute.MorseToText.route) {
                MorseToTextScreen(viewModel = mainViewModel)
            }
            composable(ScreenRoute.AudioDecoder.route) {
                AudioDecoderScreen(viewModel = audioDecoderViewModel)
            }
            composable(ScreenRoute.Flashlight.route) {
                FlashlightScreen(viewModel = mainViewModel)
            }
            composable(ScreenRoute.LearnMorse.route) {
                LearnMorseScreen(viewModel = learnQuizViewModel)
            }
            composable(ScreenRoute.PracticeQuiz.route) {
                PracticeQuizScreen(viewModel = learnQuizViewModel)
            }
            composable(ScreenRoute.History.route) {
                HistoryFavoritesScreen(viewModel = mainViewModel, isFavoritesOnly = false)
            }
            composable(ScreenRoute.Favorites.route) {
                HistoryFavoritesScreen(viewModel = mainViewModel, isFavoritesOnly = true)
            }
            composable(ScreenRoute.Settings.route) {
                SettingsScreen(viewModel = mainViewModel, onNavigate = { route -> navigateToRoute(route) })
            }
            composable(ScreenRoute.About.route) {
                AboutScreen(onNavigateToPrivacy = { navigateToRoute(ScreenRoute.PrivacyPolicy) })
            }
            composable(ScreenRoute.PrivacyPolicy.route) {
                PrivacyPolicyScreen()
            }
        }
    }
}
