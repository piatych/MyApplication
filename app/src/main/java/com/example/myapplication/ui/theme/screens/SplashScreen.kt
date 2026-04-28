package com.example.myapplication.ui.theme.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onAnimationFinished: () -> Unit) {
    val density = LocalDensity.current
    val alphaAnim = remember { Animatable(0f) }
    val xAnim = remember { Animatable(0f) }
    val yAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(1f) }

    var textSize by remember { mutableStateOf(IntSize.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var isReady by remember { mutableStateOf(false) }

    LaunchedEffect(isReady) {
        if (isReady) {
            val startX = (containerSize.width - textSize.width) / 2f
            val startY = (containerSize.height - textSize.height) / 2f

            val endX = with(density) { 24.dp.toPx() } // Запоминаем: 24dp
            val endY = with(density) { 74.dp.toPx() } // Запоминаем: 74dp

            xAnim.snapTo(startX)
            yAnim.snapTo(startY)

            // 1. Медленно проявляем SYSTEM по центру
            alphaAnim.animateTo(1f, tween(1200, easing = LinearOutSlowInEasing))
            delay(500)

            // 2. Летим в угол (очень плавно)
            val animSpec = tween<Float>(2000, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f))

            launch { xAnim.animateTo(endX, animSpec) }
            launch { yAnim.animateTo(endY, animSpec) }
            launch { scaleAnim.animateTo(0.461538f, animSpec) }

            delay(1800) // Почти долетели
            onAnimationFinished() // Переходим на LoginScreen
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundDark)
            .onGloballyPositioned { containerSize = it.size }
    ) {
        Text(
            text = "SYSTEM",
            style = TextStyle(
                brush = MainGradient,
                fontSize = 52.sp, // Начальный размер
                fontWeight = FontWeight.W900,
                letterSpacing = 8.sp // Сделаем чуть меньше для плавности
            ),
            modifier = Modifier
                .offset { IntOffset(xAnim.value.toInt(), yAnim.value.toInt()) }
                .onGloballyPositioned {
                    if (!isReady && it.size.width > 0) {
                        textSize = it.size
                        isReady = true
                    }
                }
                .graphicsLayer(
                    scaleX = scaleAnim.value,
                    scaleY = scaleAnim.value,
                    alpha = alphaAnim.value,
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                )
        )
    }
}