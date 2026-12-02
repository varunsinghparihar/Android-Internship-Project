package com.example.internship_project.recyclerViewActivity

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.internship_project.InternshipApp
import com.example.internship_project.authentication.AuthRepository
import com.example.internship_project.authentication.AuthViewModel
import com.example.internship_project.recyclerViewActivity.API.PostViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { PostViewModel(app().repository) }
        initializer { DetailViewModel(createSavedStateHandle(), app().repository) }
        initializer { AuthViewModel(AuthRepository()) }
    }
}
private fun CreationExtras.app() = this[APPLICATION_KEY] as InternshipApp

