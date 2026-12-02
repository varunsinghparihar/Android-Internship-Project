package com.example.internship_project.recyclerViewActivity.API

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PostUiState {
    object Loading : PostUiState
    data class Success(val posts: List<Post>) : PostUiState
    data class Error(val message: String) : PostUiState
}

class PostViewModel(private val repository: PostRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<PostUiState>(PostUiState.Loading)
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        viewModelScope.launch {
            repository.posts.collect { posts ->
                if (posts.isNotEmpty()) _uiState.value = PostUiState.Success(posts)
            }
        }
        onRefresh()
    }

    fun onRefresh() {
        if (_uiState.value is PostUiState.Error) _uiState.value = PostUiState.Loading
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                repository.refresh()
            } catch (e: Exception) {
                if (_uiState.value !is PostUiState.Success) {
                    _uiState.value = PostUiState.Error(
                        "Couldn't load data. \nCheck your internet connection and try again."
                    )
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}

