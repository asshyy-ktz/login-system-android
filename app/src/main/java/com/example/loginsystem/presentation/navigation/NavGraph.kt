package com.example.loginsystem.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIntoContainer
import androidx.compose.animation.slideOutOfContainer
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.loginsystem.presentation.changepassword.ChangePasswordScreen
import com.example.loginsystem.presentation.forgotpassword.ForgotPasswordScreen
import com.example.loginsystem.presentation.home.HomeScreen
import com.example.loginsystem.presentation.login.LoginScreen
import com.example.loginsystem.presentation.onboarding.OnboardingScreen
import com.example.loginsystem.presentation.profile.ProfileScreen
import com.example.loginsystem.presentation.register.RegisterScreen
import com.example.loginsystem.presentation.resetpassword.ResetPasswordScreen
import com.example.loginsystem.presentation.settings.SettingsScreen

private const val ANIM_MS = 300

/**
 * Root navigation graph. [startDestination] is chosen by the caller based on
 * startup auth state (onboarding / login / home).
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(ANIM_MS)) +
                fadeIn(tween(ANIM_MS))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(ANIM_MS)) +
                fadeOut(tween(ANIM_MS))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(ANIM_MS)) +
                fadeIn(tween(ANIM_MS))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(ANIM_MS)) +
                fadeOut(tween(ANIM_MS))
        },
    ) {
        // ---- Onboarding (standalone) ----
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Routes.AUTH_GRAPH) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }

        // ---- Auth graph ----
        navigation(startDestination = Routes.LOGIN, route = Routes.AUTH_GRAPH) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    onNavigateHome = { navController.toAppGraph() },
                    onNavigateRegister = { navController.navigate(Routes.REGISTER) },
                    onNavigateForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    onNavigateHome = { navController.toAppGraph() },
                    onNavigateBack = { navController.popBackStack() },
                )
            }
            composable(Routes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.RESET_PASSWORD_ROUTE,
                arguments = listOf(
                    navArgument(Routes.ARG_RESET_TOKEN) {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                ),
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "https://loginsystem.example.com/reset?token={${Routes.ARG_RESET_TOKEN}}"
                    },
                    navDeepLink {
                        uriPattern = "loginsystem://reset?token={${Routes.ARG_RESET_TOKEN}}"
                    },
                ),
            ) {
                ResetPasswordScreen(
                    onDone = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.AUTH_GRAPH) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }

        // ---- App graph (authenticated) ----
        navigation(startDestination = Routes.HOME, route = Routes.APP_GRAPH) {
            composable(Routes.HOME) {
                HomeScreen(
                    onNavigateProfile = { navController.navigate(Routes.PROFILE) },
                    onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                    onLoggedOut = { navController.toAuthGraph() },
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateChangePassword = { navController.navigate(Routes.CHANGE_PASSWORD) },
                    onAccountDeleted = { navController.toAuthGraph() },
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Routes.CHANGE_PASSWORD) {
                ChangePasswordScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}

private fun NavHostController.toAppGraph() {
    navigate(Routes.APP_GRAPH) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

private fun NavHostController.toAuthGraph() {
    navigate(Routes.AUTH_GRAPH) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
