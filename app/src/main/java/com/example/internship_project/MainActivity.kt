package com.example.internship_project

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.internship_project.authentication.AuthViewModel
import com.example.internship_project.authentication.LoginEvent
import com.example.internship_project.authentication.LoginScreen
import com.example.internship_project.browserActivity.BrowserScreen
import com.example.internship_project.recyclerViewActivity.DetailScreen
import com.example.internship_project.recyclerViewActivity.ListScreen
import com.example.internship_project.recyclerViewActivity.API.PostViewModel
import com.example.internship_project.recyclerViewActivity.AppViewModelProvider
import com.example.internship_project.recyclerViewActivity.DetailUiState
import com.example.internship_project.recyclerViewActivity.DetailViewModel
import com.example.internship_project.ui.theme.Internship_ProjectTheme
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    private val notifPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            Log.d("FCM", "Notification permission granted: $granted")
        }
    private var pendingPostId by mutableStateOf<String?>(null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FCM", "Token: ${task.result}")
            } else {
                Log.w("FCM", "Fetching token failed", task.exception)
            }
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        pendingPostId = intent?.getStringExtra("postId")

        setContent {
            Internship_ProjectTheme {
                val navController = rememberNavController()
                val authVm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val user by authVm.user.collectAsStateWithLifecycle()
                val context = LocalContext.current
                LaunchedEffect(Unit) {
                    authVm.loginEvents.collect { event ->
                        when (event) {
                            is LoginEvent.Success -> NotiHelper.show(
                                context,
                                if (event.isNewUser) "Welcome" else "Login successful",
                                if (event.isNewUser) "Welcome, ${event.name ?: "there"}!"
                                else "Welcome back, ${event.name ?: "there"}!",
                                null
                            )
                            is LoginEvent.Failure -> NotiHelper.show(
                                context, "Login failed", event.message, null
                            )
                        }
                    }
                }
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

                    LaunchedEffect(pendingPostId) {
                        val id = pendingPostId?.toIntOrNull()
                        if (id != null) {
                            navController.navigate("detail/$id")
                            pendingPostId = null
                        }
                    }
                }
            }
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingPostId = intent.getStringExtra("postId")
    }
}