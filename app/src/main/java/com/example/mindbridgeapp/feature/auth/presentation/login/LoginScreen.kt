package com.example.mindbridgeapp.feature.auth.presentation.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.mindbridgeapp.core.designsystem.theme.spacing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekErrorState
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekPasswordField
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekTextField
import com.example.mindbridgeapp.feature.auth.presentation.AuthViewModel

@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LoginScreen(
        uiState = uiState,
        onLoginClick = { email, password ->
            viewModel.login(email, password, promptToSaveCredentials = true, onSuccess = onLoginSuccess)
        },
        onConfirmSaveCredentials = { viewModel.confirmSaveCredentials() },
        onDismissSaveCredentials = { viewModel.dismissSaveCredentialsPrompt() },
        onNavigateToRegister = onNavigateToRegister,
        onNavigateToForgotPassword = onNavigateToForgotPassword,
        modifier = modifier
    )
}

@Composable
fun LoginScreen(
    uiState: com.example.mindbridgeapp.feature.auth.presentation.AuthUiState,
    onLoginClick: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    onConfirmSaveCredentials: () -> Unit = {},
    onDismissSaveCredentials: () -> Unit = {}
) {
    var email by remember { mutableStateOf(uiState.savedEmail.orEmpty()) }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(uiState.savedEmail) {
        if (email.isBlank() && !uiState.savedEmail.isNullOrBlank()) {
            email = uiState.savedEmail
        }
    }

    if (uiState.showSaveCredentialsPrompt) {
        AlertDialog(
            onDismissRequest = onDismissSaveCredentials,
            title = { Text("Save Login Credentials?") },
            text = {
                Text(
                    "Would you like to save your login credentials on this device? This will make signing in easier next time, including when you're offline."
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmSaveCredentials) {
                    Text("Save credentials")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissSaveCredentials) {
                    Text("Not now")
                }
            }
        )
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(MaterialTheme.spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraLarge))

                Text(
                    text = "Welcome Back",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

                Text(
                    text = "Sign in to continue planning a calmer week.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                CalmWeekTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Address",
                    placeholder = "student@example.com",
                    leadingIcon = Icons.Default.Email
                )

                Spacer(modifier = Modifier.height(16.dp))

                CalmWeekPasswordField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    placeholder = "Enter your password"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Forgot Password?",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onNavigateToForgotPassword)
                    )
                }

                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CalmWeekErrorState(
                        title = "Sign In Failed",
                        message = uiState.errorMessage,
                        retryLabel = null
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                CalmWeekPrimaryButton(
                    text = "Sign In",
                    onClick = { onLoginClick(email, password) },
                    isLoading = uiState.isLoading
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Don't have an account? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Register",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onNavigateToRegister)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
