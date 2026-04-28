package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.screens.*
import java.util.Locale
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        val authViewModel = AuthViewModel()

        setContent {
            MyApplicationTheme {
                // Проверяем: если пользователь уже авторизован, пропускаем логин
                val startDestination = if (auth.currentUser != null) "main" else "splash"

                var currentScreen by remember { mutableStateOf(startDestination) }

                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    when (currentScreen) {
                        "splash" -> SplashScreen(onAnimationFinished = {
                            currentScreen = "login"
                        })

                        "login" -> LoginScreen(
                            viewModel = authViewModel,
                            onLoginSuccess = { currentScreen = "main" },
                            onRegisterClick = { currentScreen = "register" },
                            onForgotPassClick = { currentScreen = "forgot_password" }
                        )

                            "register" -> RegisterScreen(
                                viewModel = authViewModel,
                                onRegisterSuccess = { currentScreen = "main" }, // Или "onboarding"
                                onBackToLogin = { currentScreen = "login" }
                            )

                            "forgot_password" -> ForgotPasswordScreen(
                                viewModel = authViewModel,
                                onBackToLogin = { currentScreen = "login" }
                            )

                            "main" -> MainScreen()
                        }
                    }
                }
            }
        }
    }