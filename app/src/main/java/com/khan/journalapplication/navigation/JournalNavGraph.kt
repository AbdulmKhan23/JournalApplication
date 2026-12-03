package com.khan.journalapplication.navigation

import androidx.compose.ui.res.colorResource
import com.khan.journalapplication.R
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.khan.journalapplication.offline.OfflineModePreferences
import com.khan.journalapplication.presentation.BreatheScreen.BreatheScreen
import com.khan.journalapplication.presentation.DetailScreen.DetailScreen
import com.khan.journalapplication.presentation.HomeScreen.HomeScreen
import com.khan.journalapplication.presentation.HomeScreen.HomeViewModel
import com.khan.journalapplication.presentation.JournalScreen.JournalScreen
import com.khan.journalapplication.presentation.ProfileScreen.ProfileScreen
import com.khan.journalapplication.presentation.ProfileScreen.ProfileViewModel
import com.khan.journalapplication.presentation.ReflectScreen.ReflectScreen
import com.khan.journalapplication.presentation.SearchScreen.SearchScreen

private enum class MainTab(val route: String, val label: String) {
    Home("home", "Home"),
    Search("search", "Search"),
    Add("journal", "Add"),
    Profile("profile", "Profile")
}

@Composable
fun JournalNavGraph() {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    val homeViewModel: HomeViewModel = hiltViewModel()
    val profileViewModel: ProfileViewModel = hiltViewModel()
    val journals by homeViewModel.journalList.collectAsState()
    val profileState by profileViewModel.uiState.collectAsState()
    val isOnline by homeViewModel.isOnline.collectAsState()
    val isRefreshing by homeViewModel.isRefreshing.collectAsState()
    val syncMessage by homeViewModel.syncMessage.collectAsState()
    val lastSyncTime by homeViewModel.lastSyncTime.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Home) }
    val appBackground = colorResource(id = R.color.app_background)
    val iconColor= colorResource(id = R.color.app_accent)
    val context = LocalContext.current

    var offlineModeEnabled by rememberSaveable {
        mutableStateOf(
            OfflineModePreferences.isEnabled(context)
        )
    }

    LaunchedEffect(profileViewModel) {
        profileViewModel.restoreSession()
    }

    Scaffold(
        containerColor = appBackground,
        bottomBar = {
            if (currentRoute != MainTab.Add.route) {
                NavigationBar(containerColor = appBackground){
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab != MainTab.Add && selectedTab == tab,
                            onClick = {
                                if (tab == MainTab.Add) {
                                    navController.navigate(tab.route)
                                } else {
                                    selectedTab = tab
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = when (tab) {
                                        MainTab.Home -> Icons.Default.Home
                                        MainTab.Search -> Icons.Default.Search
                                        MainTab.Add -> Icons.Default.Add
                                        MainTab.Profile -> Icons.Default.Person
                                    },
                                    tint = iconColor,
                                    contentDescription = tab.label
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = appBackground
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainTab.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MainTab.Home.route) {
                HomeScreen(
                    journal = journals,
                    userName = profileState.user?.name,
                    offlineModeEnabled = offlineModeEnabled,
                    onBreatheClick = {
                        navController.navigate("breathe")
                    },
                    onReflectClick = {
                        navController.navigate("reflect")
                    }
                )
            }

            composable(MainTab.Search.route) {
                SearchScreen(
                    journal = journals,
                    isOnline = isOnline,
                    isRefreshing = isRefreshing,
                    syncMessage = syncMessage,
                    onRefresh = homeViewModel::refreshDraftJournals,
                    onRemoveJournal = { journal ->
                        homeViewModel.removeJournal(journal)
                    },
                    onJournalClick = { journal ->
                        navController.navigate("details/${journal.id}")
                    }
                )
            }

            composable(MainTab.Profile.route) {
                ProfileScreen(
                    isOnline = isOnline,
                    isSyncing = isRefreshing,
                    lastSyncTime = lastSyncTime,
                    onSync = homeViewModel::syncDraftJournals,
                    offlineModeEnabled = offlineModeEnabled,
                    onOfflineModeChange = { enabled ->
                        OfflineModePreferences.setEnabled(context, enabled)
                        offlineModeEnabled = enabled
                    },
                    viewModel = profileViewModel
                )
            }

            composable("journal") {
                JournalScreen(
                    isOnline = isOnline,
                    offlineModeEnabled = offlineModeEnabled,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onSaved = { journalId ->
                        navController.navigate("details/$journalId") {
                            popUpTo(MainTab.Add.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }



            composable(
                route = "details/{journalId}",
                arguments = listOf(
                    navArgument("journalId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                DetailScreen(
                    journalId = backStackEntry.arguments?.getString("journalId")
                )
            }

            composable("breathe") {
                BreatheScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable("reflect") {
                ReflectScreen(
                    onAddJournal = homeViewModel::addJournal,
                    onSaved = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

