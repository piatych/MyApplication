package com.example.myapplication.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

// Модель данных для интереса
data class Interest(val name: String, var isSelected: Boolean = false)

@Composable
fun OnboardingScreen(
    viewModel: AuthViewModel,
    onComplete: () -> Unit
) {
    // Список твоих интересов (можешь добавить свои)
    val interests = remember {
        mutableStateListOf(
            Interest("Strength"), Interest("Agility"), Interest("Intelligence"),
            Interest("Vitality"), Interest("Sense"), Interest("Luck")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text("SELECT YOUR PATH", color = SystemPurple, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Choose categories to initialize your system stats.", color = ColdGray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(30.dp))

        // Сетка с выбором
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(interests) { interest ->
                val isSelected = interest.isSelected
                Card(
                    modifier = Modifier
                        .height(80.dp)
                        .clickable {
                            // Переключаем выбор
                            val index = interests.indexOf(interest)
                            interests[index] = interest.copy(isSelected = !isSelected)
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) SystemPurple else SurfaceDark
                    )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = interest.name,
                            color = if (isSelected) Color.Black else WhiteText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // КНОПКА ЗАВЕРШЕНИЯ С СОХРАНЕНИЕМ В ОБЛАКО
        Button(
            onClick = {
                val selectedNames = interests.filter { it.isSelected }.map { it.name }
                // Сохраняем в Firebase Firestore через ViewModel
                viewModel.saveUserProgress(selectedNames) {
                    onComplete() // Переходим в MainScreen только после успеха
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SystemPurple),
            shape = RoundedCornerShape(12.dp),
            enabled = !viewModel.isLoading // Блокируем при загрузке
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
            } else {
                Text("INITIALIZE SYSTEM", color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}