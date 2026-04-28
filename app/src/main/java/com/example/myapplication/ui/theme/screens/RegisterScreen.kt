package com.example.myapplication.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.AuthViewModel
import com.example.myapplication.ui.theme.*

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(32.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        Text(
            text = "NEW PLAYER",
            color = SystemPurple,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp
        )
        Text(
            text = "Join the system protocol.",
            color = ColdGray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(50.dp))

        RegisterInputField(value = username, onValueChange = { username = it }, label = "Username", icon = Icons.Default.Person)
        Spacer(modifier = Modifier.height(16.dp))

        RegisterInputField(value = email, onValueChange = { email = it }, label = "Email Address", icon = Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))

        RegisterInputField(value = password, onValueChange = { password = it }, label = "Create Password", icon = Icons.Default.Lock, isPassword = true)
        Spacer(modifier = Modifier.height(16.dp))

        RegisterInputField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = "Confirm Password", icon = Icons.Default.Lock, isPassword = true)

        // Сообщение об ошибке
        viewModel.errorMessage?.let { error ->
            Text(
                text = error,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Кнопка регистрации
        Button(
            onClick = { viewModel.signUp(email, password, confirmPassword, onRegisterSuccess) },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            enabled = !viewModel.isLoading
        ) {
            // Исправление ошибки типов (Color vs Brush)
            val backgroundModifier = if (viewModel.isLoading) {
                Modifier.background(ColdGray, RoundedCornerShape(12.dp))
            } else {
                Modifier.background(MainGradient, RoundedCornerShape(12.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(backgroundModifier),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "CREATE ACCOUNT",
                        color = WhiteText,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp)
        ) {
            Text(text = "Already registered? Login", color = SystemPurple, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(label, color = ColdGray) },
        leadingIcon = { Icon(icon, null, tint = SystemPurple) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = SystemPurple,
            unfocusedBorderColor = SystemPurple.copy(alpha = 0.3f),
            cursorColor = SystemPurple
        ),
        singleLine = true
    )
}