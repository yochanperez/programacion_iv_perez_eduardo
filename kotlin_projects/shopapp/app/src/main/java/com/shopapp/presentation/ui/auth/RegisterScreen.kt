package com.shopapp.presentation.ui.auth

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shopapp.presentation.components.ShopButton
import com.shopapp.presentation.components.ShopTextField
import com.shopapp.presentation.viewmodel.AuthViewModel
import com.shopapp.theme.Accent
import com.shopapp.theme.Background
import com.shopapp.theme.Border
import com.shopapp.theme.Error
import com.shopapp.theme.Surface
import com.shopapp.theme.TextSecondary

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: (isStaff: Boolean) -> Unit,
    onNavigateToLogin: () -> Unit,
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var password2 by rememberSaveable { mutableStateOf("") }

    var usernameError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var password2Error by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            val isStaff = (uiState as AuthUiState.Success).user.isStaff
            authViewModel.resetState()
            onRegisterSuccess(isStaff)
        }
    }

    val apiError = uiState as? AuthUiState.Error
    val isLoading = uiState is AuthUiState.Loading

    fun submit() {
        var valid = true
        if (username.trim().length < 3) {
            usernameError = "El usuario debe tener al menos 3 caracteres"
            valid = false
        }
        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            emailError = "Ingresa un correo electrónico válido"
            valid = false
        }
        if (password.length < 6) {
            passwordError = "La contraseña debe tener al menos 6 caracteres"
            valid = false
        }
        if (password2 != password) {
            password2Error = "Las contraseñas no coinciden"
            valid = false
        }
        if (valid) {
            focusManager.clearFocus()
            authViewModel.register(username, email, password, password2)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Crear cuenta",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Accent,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Regístrate en ShopApp para comprar más rápido",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface, RoundedCornerShape(18.dp))
                    .border(1.dp, Border, RoundedCornerShape(18.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (apiError != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Error.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                            .border(1.dp, Error.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = apiError.message,
                            color = Error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                ShopTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        usernameError = null
                        authViewModel.clearError()
                    },
                    label = "Usuario",
                    placeholder = "nuevo_usuario",
                    error = usernameError ?: apiError?.fieldErrors?.get("username")?.firstOrNull(),
                    enabled = !isLoading,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = TextSecondary,
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )

                ShopTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                        authViewModel.clearError()
                    },
                    label = "Correo electrónico",
                    placeholder = "correo@ejemplo.com",
                    error = emailError ?: apiError?.fieldErrors?.get("email")?.firstOrNull(),
                    enabled = !isLoading,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = TextSecondary,
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )

                ShopTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                        authViewModel.clearError()
                    },
                    label = "Contraseña",
                    isPassword = true,
                    error = passwordError ?: apiError?.fieldErrors?.get("password")?.firstOrNull(),
                    enabled = !isLoading,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = TextSecondary,
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    ),
                )

                ShopTextField(
                    value = password2,
                    onValueChange = {
                        password2 = it
                        password2Error = null
                        authViewModel.clearError()
                    },
                    label = "Confirmar contraseña",
                    isPassword = true,
                    error = password2Error ?: apiError?.fieldErrors?.get("password2")?.firstOrNull(),
                    enabled = !isLoading,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = TextSecondary,
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submit() },
                    ),
                )

                Spacer(modifier = Modifier.height(4.dp))

                ShopButton(
                    text = "Crear cuenta",
                    onClick = { submit() },
                    isLoading = isLoading,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "¿Ya tienes cuenta?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                TextButton(
                    onClick = {
                        authViewModel.clearError()
                        onNavigateToLogin()
                    },
                    enabled = !isLoading,
                ) {
                    Text(
                        text = "Inicia sesión",
                        color = Accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
