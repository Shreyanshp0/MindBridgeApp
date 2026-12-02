package com.example.mindbridgeapp.feature.auth.presentation.forgotpassword

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.mindbridgeapp.core.designsystem.theme.spacing
import androidx.compose.runtime.Composable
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
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekSuccessMessage
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekTextField
import com.example.mindbridgeapp.feature.auth.presentation.AuthViewModel

@Composable
fun ForgotPasswordRoute(
    onNavigateBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ForgotPasswordScreen(
        uiState = uiState,
        onRequestResetClick = { email ->
            viewModel.requestPasswordReset(email)
        },
        onNavigateBackToLogin = onNavigateBackToLogin,
        modifier = modifier
    )
}

@Composable
fun ForgotPasswordScreen(
    uiState: com.example.mindbridgeapp.feature.auth.presentation.AuthUiState,
    onRequestResetClick: (String) -> Unit,
    onNavigateBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }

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
                    text = "Reset Password",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

                Text(
                    text = "Enter your registered email address to receive password reset instructions.",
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

                if (uiState.errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CalmWeekErrorState(
                        title = "Request Failed",
                        message = uiState.errorMessage,
                        retryLabel = null
                    )
                }

                if (uiState.successMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CalmWeekSuccessMessage(message = uiState.successMessage)
                }

                Spacer(modifier = Modifier.height(28.dp))

                CalmWeekPrimaryButton(
                    text = "Send Reset Instructions",
                    onClick = { onRequestResetClick(email) },
                    isLoading = uiState.isLoading
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Back to Sign In",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onNavigateBackToLogin)
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
