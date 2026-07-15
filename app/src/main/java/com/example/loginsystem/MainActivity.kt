package com.example.loginsystem

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.loginsystem.core.auth.BiometricAuthenticator
import com.example.loginsystem.core.auth.BiometricResult
import com.example.loginsystem.core.ui.components.LoadingButton
import com.example.loginsystem.core.ui.theme.LoginSystemTheme
import com.example.loginsystem.presentation.navigation.AppNavHost
import com.example.loginsystem.presentation.navigation.Routes
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity host. Extends [FragmentActivity] so [BiometricAuthenticator]
 * can attach its prompt. Keeps the system splash on-screen until startup auth
 * state resolves.
 */
@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        splash.setKeepOnScreenCondition { viewModel.startState.value == StartupState.Loading }

        setContent {
            val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
            val startState by viewModel.startState.collectAsStateWithLifecycle()

            LoginSystemTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    when (val s = startState) {
                        StartupState.Loading -> Unit // splash still visible
                        else -> AppRoot(viewModel = viewModel, startState = s)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppRoot(viewModel: MainViewModel, startState: StartupState) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val biometricEnabled by viewModel.biometricEnabled.collectAsStateWithLifecycle()

    val startDestination = when (startState) {
        StartupState.Onboarding -> Routes.ONBOARDING
        StartupState.Authenticated -> Routes.APP_GRAPH
        else -> Routes.AUTH_GRAPH
    }

    // Biometric gate: when launching into an authenticated session with biometrics
    // enabled and available, require a successful prompt before revealing content.
    val requiresBiometric = startState == StartupState.Authenticated &&
        biometricEnabled &&
        BiometricAuthenticator.isAvailable(context)
    var unlocked by remember { mutableStateOf(!requiresBiometric) }

    // Route back to login if the session expires anywhere in the app.
    LaunchedEffect(Unit) {
        viewModel.sessionExpired.collect {
            navController.navigate(Routes.AUTH_GRAPH) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    if (!unlocked) {
        BiometricLockScreen(
            onAuthenticate = {
                val activity = context as? FragmentActivity ?: return@BiometricLockScreen
                BiometricAuthenticator.prompt(
                    activity = activity,
                    title = context.getString(R.string.biometric_title),
                    subtitle = context.getString(R.string.biometric_subtitle),
                    negativeButtonText = context.getString(R.string.biometric_negative),
                    onResult = { result ->
                        when (result) {
                            BiometricResult.Success -> unlocked = true
                            else -> {
                                // Fall back to password login.
                                unlocked = true
                                navController.navigate(Routes.AUTH_GRAPH) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                }
                            }
                        }
                    },
                )
            },
        )
    } else {
        AppNavHost(navController = navController, startDestination = startDestination)
    }
}

@Composable
private fun BiometricLockScreen(onAuthenticate: () -> Unit) {
    LaunchedEffect(Unit) { onAuthenticate() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.biometric_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Column(Modifier.padding(top = 24.dp)) {
            LoadingButton(
                text = stringResource(R.string.biometric_subtitle),
                onClick = onAuthenticate,
            )
        }
    }
}
