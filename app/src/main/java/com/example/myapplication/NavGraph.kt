package com.example.myapplication

import android.content.Context
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.theme.screens.*
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    // Используем SharedPreferences, чтобы знать, прошел ли пользователь Onboarding
    val sharedPrefs = remember { context.getSharedPreferences("user_data", Context.MODE_PRIVATE) }

    // ОПРЕДЕЛЯЕМ СТАРТОВЫЙ ЭКРАН
    // 1. Если не залогинен -> "login"
    // 2. Если залогинен, но не выбрал интересы -> "onboarding"
    // 3. Если залогинен и все прошел -> "main"
    val startRoute = remember {
        val currentUser = auth.currentUser
        val isRegistered = sharedPrefs.getBoolean("is_registered", false)

        if (currentUser == null) {
            "login"
        } else if (!isRegistered) {
            "onboarding"
        } else {
            "main"
        }
    }

    NavHost(
        navController = navController,
        startDestination = startRoute,
        enterTransition = { fadeIn(animationSpec = androidx.compose.animation.core.tween(400)) },
        exitTransition = { fadeOut(animationSpec = androidx.compose.animation.core.tween(400)) }
    ) {
        // --- ЭКРАН ЛОГИНА ---
        composable(route = "login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                    if (uid != null) {
                        // Проверяем облако, а не память телефона!
                        authViewModel.checkUserRegistration(uid) { isDone ->
                            if (isDone) {
                                navController.navigate("main") { popUpTo("login") { inclusive = true } }
                            } else {
                                navController.navigate("onboarding") { popUpTo("login") { inclusive = true } }
                            }
                        }
                    }
                },
                onRegisterClick = { navController.navigate("register") },
                onForgotPassClick = { navController.navigate("forgot_password") }
            )
        }

        // --- ЭКРАН РЕГИСТРАЦИИ ---
        composable(route = "register") {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    // После создания аккаунта всегда ведем на выбор интересов
                    navController.navigate("onboarding") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        // --- ВОССТАНОВЛЕНИЕ ПАРОЛЯ ---
        composable(route = "forgot_password") {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onBackToLogin = { navController.popBackStack() }
            )
        }

        // --- ВЫБОР ИНТЕРЕСОВ (ONBOARDING) ---
        composable(route = "onboarding") {
            OnboardingScreen(
                viewModel = authViewModel,
                onComplete = {
                    navController.navigate("main") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        // --- ГЛАВНЫЙ ЭКРАН ---
        composable(route = "main") {
            MainScreen()
        }
    }
}