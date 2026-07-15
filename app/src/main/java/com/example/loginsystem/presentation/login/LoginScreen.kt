package com.example.loginsystem.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.loginsystem.BuildConfig
import com.example.loginsystem.R
import com.example.loginsystem.core.auth.GoogleCredentialAuthenticator
import com.example.loginsystem.core.auth.GoogleSignInResult
import com.example.loginsystem.core.ui.components.AppTextField
import com.example.loginsystem.core.ui.components.LoadingButton
import com.example.loginsystem.core.ui.components.LoadingOutlinedButton
import com.example.loginsystem.core.util.UiText
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onNavigateHome: () -> Unit,
    onNavigateRegister: () -> Unit,
    onNavigateForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val googleAuthenticator = remember { GoogleCredentialAuthenticator() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                LoginEvent.NavigateHome -> onNavigateHome()
            }
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it.asString(context)) }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(48.dp))
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(32.dp))

            AppTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.email),
                leadingIcon = Icons.Filled.Email,
                error = state.emailError?.asString(context),
                enabled = !state.isLoading,
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Email,
                imeAction = ImeAction.Next,
            )
            Spacer(Modifier.height(16.dp))

            com.example.loginsystem.core.ui.components.PasswordTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.password),
                error = state.passwordError?.asString(context),
                enabled = !state.isLoading,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { viewModel.onSubmit() }),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.rememberMe,
                        onCheckedChange = viewModel::onRememberMeChange,
                        enabled = !state.isLoading,
                    )
                    Text(stringResource(R.string.remember_me))
                }
                TextButton(onClick = onNavigateForgotPassword, enabled = !state.isLoading) {
                    Text(stringResource(R.string.forgot_password))
                }
            }

            Spacer(Modifier.height(16.dp))
            LoadingButton(
                text = stringResource(R.string.login_button),
                onClick = viewModel::onSubmit,
                loading = state.isLoading,
            )

            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = "  or  ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))

            LoadingOutlinedButton(
                text = stringResource(R.string.sign_in_with_google),
                loading = state.isLoading,
                onClick = {
                    scope.launch {
                        viewModel.onGoogleFlowStarted()
                        val result = googleAuthenticator.getIdToken(
                            context = context,
                            serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
                        )
                        when (result) {
                            is GoogleSignInResult.Success -> viewModel.onGoogleIdToken(result.idToken)
                            GoogleSignInResult.Cancelled -> viewModel.onGoogleCancelled()
                            GoogleSignInResult.NoCredentials ->
                                viewModel.onGoogleError(UiText.res(R.string.error_generic))
                            is GoogleSignInResult.Error ->
                                viewModel.onGoogleError(UiText.Dynamic(result.message))
                        }
                    }
                },
            )

            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.no_account_prompt))
                TextButton(onClick = onNavigateRegister, enabled = !state.isLoading) {
                    Text(stringResource(R.string.sign_up))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
