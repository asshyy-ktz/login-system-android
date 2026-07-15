package com.example.loginsystem.presentation.navigation

/** Centralized route constants and graph roots for Navigation Compose. */
object Routes {
    // Graph roots
    const val AUTH_GRAPH = "auth_graph"
    const val APP_GRAPH = "app_graph"

    // Auth destinations
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"

    // reset?token={token}
    const val RESET_PASSWORD = "reset_password"
    const val ARG_RESET_TOKEN = "token"
    const val RESET_PASSWORD_ROUTE = "$RESET_PASSWORD?$ARG_RESET_TOKEN={$ARG_RESET_TOKEN}"

    // App destinations
    const val HOME = "home"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val CHANGE_PASSWORD = "change_password"

    fun resetPassword(token: String): String = "$RESET_PASSWORD?$ARG_RESET_TOKEN=$token"
}
