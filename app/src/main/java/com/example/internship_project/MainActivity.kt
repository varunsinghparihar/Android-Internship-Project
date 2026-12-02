package com.example.internship_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.internship_project.authentication.AuthViewModel
import com.example.internship_project.authentication.LoginScreen
import com.example.internship_project.browserActivity.BrowserScreen
import com.example.internship_project.recyclerViewActivity.DetailScreen
import com.example.internship_project.recyclerViewActivity.ListScreen
import com.example.internship_project.recyclerViewActivity.API.PostViewModel
import com.example.internship_project.recyclerViewActivity.AppViewModelProvider
import com.example.internship_project.recyclerViewActivity.DetailUiState
import com.example.internship_project.recyclerViewActivity.DetailViewModel
import com.example.internship_project.ui.theme.Internship_ProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        setContent {
            Internship_ProjectTheme {
                val navController = rememberNavController()
                val authVm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val user by authVm.user.collectAsStateWithLifecycle()
                if (user == null) LoginScreen(authVm)

                else {
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                           MainScreen(
                                onListClick = { navController.navigate("list") },
                                onBrowserClick = { navController.navigate("browser") },
                                onLogoutClick = { authVm.signOut() }
                           )
                        }
                        composable("list") {
                            val vm: PostViewModel = viewModel(factory = AppViewModelProvider.Factory)
                            val state by vm.uiState.collectAsStateWithLifecycle()
                            val refreshing by vm.isRefreshing.collectAsStateWithLifecycle()
                            ListScreen(
                                onBack = { navController.popBackStack() },
                                uiState = state,
                                onRetry = vm::onRefresh,
                                onItemClick = { id -> navController.navigate("detail/$id") },
                                isRefreshing = refreshing,
                                onRefresh = vm::onRefresh
                            )
                        }
                        composable(
                            route = "detail/{postId}",
                            arguments = listOf(navArgument("postId") { type = NavType.IntType })
                        ) {
                            val vm: DetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
                            val state by vm.uiState.collectAsStateWithLifecycle()
                            DetailScreen(
                                post = (state as? DetailUiState.Success)?.post,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("browser"){
                            BrowserScreen { navController.popBackStack() }
                        }
                    }
                }
            }
        }
    }
}