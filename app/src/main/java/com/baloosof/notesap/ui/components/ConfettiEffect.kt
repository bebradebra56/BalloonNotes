package com.baloosof.notesap.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

data class Confetti(
    val x: Float,
    val y: Float,
    val color: Color,
    val rotation: Float,
    val size: Float
)

@Composable
fun ConfettiEffect(
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    onFinish: () -> Unit = {}
) {
    var confettiList by remember { mutableStateOf(emptyList<Confetti>()) }
    
    LaunchedEffect(isActive) {
        if (isActive) {
            confettiList = List(50) {
                Confetti(
                    x = Random.nextFloat(),
                    y = -0.1f,
                    color = listOf(
                        Color(0xFFFF6B6B),
                        Color(0xFF4ECDC4),
                        Color(0xFFFFE66D),
                        Color(0xFF95E1D3),
                        Color(0xFFF38181)
                    ).random(),
                    rotation = Random.nextFloat() * 360f,
                    size = Random.nextFloat() * 10f + 5f
                )
            }
        }
    }
    
    val animatedProgress by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(2000, easing = LinearEasing),
        finishedListener = {
            if (it == 1f) {
                onFinish()
            }
        },
        label = "confetti"
    )
    
    if (isActive && confettiList.isNotEmpty()) {
        Canvas(modifier = modifier.fillMaxSize()) {
            confettiList.forEach { confetti ->
                val currentY = size.height * (confetti.y + animatedProgress * 1.2f)
                val currentX = size.width * confetti.x + 
                    kotlin.math.sin(animatedProgress * 6.28f * 2) * 50f
                val currentRotation = confetti.rotation + animatedProgress * 720f
                
                rotate(currentRotation, Offset(currentX, currentY)) {
                    drawRect(
                        color = confetti.color,
                        topLeft = Offset(currentX - confetti.size / 2, currentY - confetti.size / 2),
                        size = androidx.compose.ui.geometry.Size(confetti.size, confetti.size)
                    )
                }
            }
        }
    }
}

