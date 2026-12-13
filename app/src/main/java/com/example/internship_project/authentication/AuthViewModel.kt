package com.example.internship_project.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState { object Idle : AuthUiState; object Loading : AuthUiState; data class Error(val msg: String) : AuthUiState }

sealed interface LoginEvent {
    data class Success(val name: String?, val isNewUser: Boolean) : LoginEvent
    data class Failure(val message: String) : LoginEvent
}

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    val user = repo.user.stateIn(viewModelScope, SharingStarted.Eagerly, FirebaseAuth.getInstance().currentUser)
    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state = _state.asStateFlow()

    private val _loginEvents = Channel<LoginEvent>(Channel.BUFFERED)
    val loginEvents = _loginEvents.receiveAsFlow()

    fun signUp(e: String, p: String) = run(true) { repo.signUp(e, p) }
    fun signIn(e: String, p: String) = run(true) { repo.signIn(e, p) }
    fun onGoogleToken(t: String) = run(true) { repo.signInWithGoogle(t) }
    fun onError(m: String) {
        _state.value = AuthUiState.Error(m)
        _loginEvents.trySend(LoginEvent.Failure(m))
    }
    fun signOut() = repo.signOut()

    private fun run(announce: Boolean = false, block: suspend () -> Boolean) = viewModelScope.launch {
        _state.value = AuthUiState.Loading
        _state.value = try {
            val isNew = block()
            if (announce) _loginEvents.trySend(LoginEvent.Success(repo.currentName(), isNew))
            AuthUiState.Idle
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Something went wrong"
            if (announce) _loginEvents.trySend(LoginEvent.Failure(msg))
            AuthUiState.Error(msg)
        }
    }
}