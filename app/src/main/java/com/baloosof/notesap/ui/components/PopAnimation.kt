package com.baloosof.notesap.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.baloosof.notesap.ui.theme.BalloonYellow

@Composable
fun PopAnimation(
    isActive: Boolean,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        finishedListener = {
            if (it == 1f) {
                onFinish()
            }
        },
        label = "pop"
    )
    
    if (isActive) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            
            // Expanding circles
            for (i in 0..3) {
                val progress = (animatedProgress - i * 0.1f).coerceIn(0f, 1f)
                val radius = 100f + progress * 200f
                val alpha = (1f - progress) * 0.8f
                
                drawCircle(
                    color = BalloonYellow.copy(alpha = alpha),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 4f)
                )
            }
            
            // Star burst lines
            for (angle in 0 until 360 step 30) {
                val radians = Math.toRadians(angle.toDouble()).toFloat()
                val startRadius = 50f
                val endRadius = 50f + animatedProgress * 150f
                val alpha = 1f - animatedProgress
                
                drawLine(
                    color = BalloonYellow.copy(alpha = alpha),
                    start = Offset(
                        center.x + kotlin.math.cos(radians) * startRadius,
                        center.y + kotlin.math.sin(radians) * startRadius
                    ),
                    end = Offset(
                        center.x + kotlin.math.cos(radians) * endRadius,
                        center.y + kotlin.math.sin(radians) * endRadius
                    ),
                    strokeWidth = 3f
                )
            }
        }
    }
}

