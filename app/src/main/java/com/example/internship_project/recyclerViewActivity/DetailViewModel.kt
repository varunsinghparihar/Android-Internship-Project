package com.example.internship_project.recyclerViewActivity

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.internship_project.recyclerViewActivity.API.Post
import com.example.internship_project.recyclerViewActivity.API.PostRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface DetailUiState {
    object Loading : DetailUiState
    data class Success(val post: Post) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    repository: PostRepository
) : ViewModel() {
    private val postId: Int? = savedStateHandle["postId"]

    val uiState: StateFlow<DetailUiState> = repository.posts
        .map { list ->
            list.find { it.id == postId }?.let { DetailUiState.Success(it) }
                ?: DetailUiState.Error("Post not found.")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)
}
