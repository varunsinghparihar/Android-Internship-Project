package com.example.internship_project.authentication

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(vm: AuthViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (isSignUp) "Create account" else "Welcome back",
                    style = MaterialTheme.typography.headlineMedium
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pass, onValueChange = { pass = it },
                    label = { Text("Password") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { if (isSignUp) vm.signUp(email, pass) else vm.signIn(email, pass) },
                    enabled = state !is AuthUiState.Loading,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (isSignUp) "Sign up" else "Log in") }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            try {
                                val token = getGoogleIdToken(ctx)
                                vm.onGoogleToken(token)
                            } catch (e: Exception) {
                                Log.e(
                                    "GoogleSignIn",
                                    "type=${e::class.simpleName} msg=${e.message}",
                                    e
                                )
                                vm.onError(e.message ?: "Google sign-in failed")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Continue with Google") }
                TextButton(onClick = { isSignUp = !isSignUp }) {
                    Text(if (isSignUp) "Have an account? Log in" else "New here? Sign up")
                }
                if (state is AuthUiState.Loading) CircularProgressIndicator()
                (state as? AuthUiState.Error)?.let {
                    Text(it.msg, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
