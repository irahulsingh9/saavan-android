package com.saavan.music.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.saavan.music.data.SessionStore
import com.saavan.music.ui.screens.CategoriesScreen
import com.saavan.music.ui.screens.DeleteAccountScreen
import com.saavan.music.ui.screens.HelpScreen
import com.saavan.music.ui.screens.HomeScreen
import com.saavan.music.ui.screens.LibraryScreen
import com.saavan.music.ui.screens.LoginScreen
import com.saavan.music.ui.screens.LogoutScreen
import com.saavan.music.ui.screens.LyricsScreen
import com.saavan.music.ui.screens.NowPlayingScreen
import com.saavan.music.ui.screens.PersonalInfoScreen
import com.saavan.music.ui.screens.PodcastsScreen
import com.saavan.music.ui.screens.PreferencesScreen
import com.saavan.music.ui.screens.PrivacyScreen
import com.saavan.music.ui.screens.ProfileScreen
import com.saavan.music.ui.screens.SearchScreen
import com.saavan.music.ui.screens.SettingsScreen
import com.saavan.music.ui.screens.SignUpScreen
import com.saavan.music.ui.screens.SplashScreen

/** Routes for all 18 screens from the Figma design. */
@Composable
fun AppNav() {
    val nav = rememberNavController()

    fun go(route: String) {
        nav.navigate(route) { launchSingleTop = true }
    }

    fun tab(label: String) {
        when (label) {
            "Home" -> go("home")
            "Search" -> go("search")
            "Library", "Create" -> go("library")
            "Profile" -> go("profile")
            "podcasts", "Podcasts" -> go("podcasts")
        }
    }

    fun homeAfterLogin() {
        if (SessionStore.onboarded) go("home") else go("categories")
    }

    NavHost(navController = nav, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                onStart = { if (SessionStore.isLoggedIn()) homeAfterLogin() else go("login") },
                onSignIn = { go("login") }
            )
        }
        composable("login") {
            LoginScreen(
                onBack = { nav.popBackStack() },
                onSignUp = { go("signup") },
                onSuccess = { homeAfterLogin() },
                onOpenPrivacy = { go("privacy") }
            )
        }
        composable("signup") {
            SignUpScreen(
                onBack = { nav.popBackStack() },
                onSignIn = { go("login") },
                onCreated = { go("login") },
                onOpenPrivacy = { go("privacy") }
            )
        }
        composable("privacy") {
            PrivacyScreen(
                onBack = { nav.popBackStack() },
                onAccept = {
                    SessionStore.privacyAccepted = true
                    nav.popBackStack()
                },
                onSignUp = {
                    SessionStore.privacyAccepted = true
                    nav.popBackStack()
                    go("signup")
                }
            )
        }
        composable("categories") {
            CategoriesScreen(
                onBack = { nav.popBackStack() },
                onContinue = { go("home") }
            )
        }
        composable("home") {
            HomeScreen(
                onTab = { tab(it) },
                onOpenPlayer = { go("nowplaying") },
                onOpenLyrics = { go("lyrics") },
                onOpenCategories = { go("categories") }
            )
        }
        composable("search") {
            SearchScreen(onTab = { tab(it) }, onOpenPlayer = { go("nowplaying") })
        }
        composable("library") {
            LibraryScreen(onTab = { tab(it) }, onOpenPlayer = { go("nowplaying") })
        }
        composable("podcasts") {
            PodcastsScreen(onTab = { tab(it) }, onOpenPlayer = { go("nowplaying") })
        }
        composable("nowplaying") {
            NowPlayingScreen(onBack = { nav.popBackStack() }, onOpenLyrics = { go("lyrics") })
        }
        composable("lyrics") {
            LyricsScreen(onBack = { nav.popBackStack() })
        }
        composable("profile") {
            ProfileScreen(
                onTab = { tab(it) },
                onOpenPlayer = { go("nowplaying") },
                onOpen = { go(it) }
            )
        }
        composable("personalinfo") {
            PersonalInfoScreen(
                onBack = { nav.popBackStack() },
                onTab = { tab(it) },
                onOpenPlayer = { go("nowplaying") },
                onDelete = { go("delete") }
            )
        }
        composable("settings") {
            SettingsScreen(onBack = { nav.popBackStack() }, onTab = { tab(it) }, onOpenPlayer = { go("nowplaying") })
        }
        composable("preferences") {
            PreferencesScreen(
                onBack = { nav.popBackStack() },
                onTab = { tab(it) },
                onOpenPlayer = { go("nowplaying") },
                onEditGenres = { go("categories") }
            )
        }
        composable("help") {
            HelpScreen(onBack = { nav.popBackStack() }, onTab = { tab(it) }, onOpenPlayer = { go("nowplaying") })
        }
        composable("logout") {
            LogoutScreen(onBack = { nav.popBackStack() }, onLoggedOut = { go("login") })
        }
        composable("delete") {
            DeleteAccountScreen(onBack = { nav.popBackStack() }, onDeleted = { go("login") })
        }
    }
}
