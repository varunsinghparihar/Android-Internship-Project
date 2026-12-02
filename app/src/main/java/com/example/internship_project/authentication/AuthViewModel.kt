package com.example.internship_project.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState { object Idle : AuthUiState; object Loading : AuthUiState; data class Error(val msg: String) : AuthUiState }

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    val user = repo.user.stateIn(viewModelScope, SharingStarted.Eagerly, FirebaseAuth.getInstance().currentUser)
    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state = _state.asStateFlow()

    fun signUp(e: String, p: String) = run { repo.signUp(e, p) }
    fun signIn(e: String, p: String) = run { repo.signIn(e, p) }
    fun onGoogleToken(t: String) = run { repo.signInWithGoogle(t) }
    fun onError(m: String) { _state.value = AuthUiState.Error(m) }
    fun signOut() = repo.signOut()

    private fun run(block: suspend () -> Unit) = viewModelScope.launch {
        _state.value = AuthUiState.Loading
        _state.value = try { block(); AuthUiState.Idle }
        catch (e: Exception) { AuthUiState.Error(e.localizedMessage ?: "Something went wrong") }
    }
}