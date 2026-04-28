package com.example.myapplication.ui.theme.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.AuthViewModel
import com.example.myapplication.R
import com.example.myapplication.ui.theme.*
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onForgotPassClick: () -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // --- НАСТРОЙКА GOOGLE SIGN-IN ---
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account.idToken?.let { token ->
                viewModel.signInWithGoogle(token, onLoginSuccess)
            }
        } catch (e: Exception) {
            viewModel.errorMessage = "Google Login Failed: ${e.localizedMessage}"
        }
    }

    // --- АНИМАЦИЯ ПОЯВЛЕНИЯ ---
    val contentAlpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        contentAlpha.animateTo(1f, tween(800))
    }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundDark)) {

        // Логотип SYSTEM
        Column(modifier = Modifier.padding(start = 24.dp, top = 74.dp)) {
            Text(
                text = "SYSTEM",
                style = androidx.compose.ui.text.TextStyle(
                    brush = MainGradient,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.W900,
                    letterSpacing = 4.sp
                )
            )
            Text(
                text = "Improve yourself.",
                color = ColdGray,
                fontSize = 12.sp,
                modifier = Modifier.alpha(contentAlpha.value)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    alpha = contentAlpha.value
                    translationY = 40f * (1f - contentAlpha.value)
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(200.dp))

            Text(
                text = "WELCOME BACK",
                color = WhiteText,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Поля ввода
            LoginInputField(email, { email = it }, "Email", Icons.Default.Person)
            Spacer(modifier = Modifier.height(16.dp))
            LoginInputField(password, { password = it }, "Password", Icons.Default.Lock, true)

            // Сообщение об ошибке
            viewModel.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp).align(Alignment.Start)
                )
            }

            Text(
                text = "Forgot password?",
                color = SystemPurple,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 10.dp)
                    .clickable { onForgotPassClick() }
            )

            Spacer(modifier = Modifier.height(35.dp))

            // Кнопка входа
            Button(
                onClick = { viewModel.signIn(email, password, onLoginSuccess) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SystemPurple),
                shape = RoundedCornerShape(12.dp),
                enabled = !viewModel.isLoading
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                } else {
                    Text(text = "INITIALIZE", color = Color.Black, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "OR CONTINUE WITH", color = ColdGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(24.dp))

            // Кнопка Google
            OutlinedButton(
                onClick = { launcher.launch(googleSignInClient.signInIntent) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                border = BorderStroke(1.dp, SystemPurple.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                enabled = !viewModel.isLoading
            ) {
                Text(text = "GOOGLE ACCOUNT", color = WhiteText, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Кнопка Регистрации
            OutlinedButton(
                onClick = onRegisterClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                border = BorderStroke(1.dp, WhiteText.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "CREATE ACCOUNT", color = WhiteText)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginInputField(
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
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SystemPurple,
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
            cursorColor = SystemPurple,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
    )
}