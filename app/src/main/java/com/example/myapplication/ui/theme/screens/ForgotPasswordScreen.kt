package com.example.myapplication.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.AuthViewModel
import com.example.myapplication.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onBackToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var isLinkSent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(BackgroundDark).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))
        Text("RECOVERY", color = WhiteText, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isLinkSent) "Check your email for the recovery link!" else "Enter your email to receive a recovery link.",
            color = if (isLinkSent) SystemPurple else ColdGray,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("Email", color = ColdGray) },
            leadingIcon = { Icon(Icons.Default.Email, null, tint = SystemPurple) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SystemPurple,
                unfocusedTextColor = WhiteText,
                focusedTextColor = WhiteText
            ),
            enabled = !isLinkSent
        )

        viewModel.errorMessage?.let { error ->
            Text(text = error, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 16.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                viewModel.resetPassword(email) {
                    isLinkSent = true
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            enabled = !viewModel.isLoading && !isLinkSent
        ) {
            // Исправленная логика фона: выбираем нужный модификатор в зависимости от состояния
            val backgroundModifier = if (isLinkSent) {
                Modifier.background(ColdGray, RoundedCornerShape(12.dp))
            } else {
                Modifier.background(MainGradient, RoundedCornerShape(12.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(backgroundModifier), // Применяем выбранный фон
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = if (isLinkSent) "SENT" else "SEND LINK",
                        color = WhiteText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        TextButton(onClick = onBackToLogin, modifier = Modifier.padding(top = 16.dp)) {
            Text("Back to Login", color = ColdGray)
        }
    }
}