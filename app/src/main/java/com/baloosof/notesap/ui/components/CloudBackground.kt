package com.baloosof.notesap.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope

@Composable
fun CloudBackground(
    modifier: Modifier = Modifier,
    cloudColor: Color = Color.White.copy(alpha = 0.3f)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "clouds")
    
    val cloud1Offset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 1500f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud1"
    )
    
    val cloud2Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1800f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud2"
    )
    
    val cloud3Offset by infiniteTransition.animateFloat(
        initialValue = 500f,
        targetValue = 2300f,
        animationSpec = infiniteRepeatable(
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud3"
    )
    
    Canvas(modifier = modifier.fillMaxSize()) {
        drawCloud(
            center = Offset(cloud1Offset, size.height * 0.15f),
            size = 120f,
            color = cloudColor
        )
        drawCloud(
            center = Offset(cloud2Offset, size.height * 0.35f),
            size = 150f,
            color = cloudColor
        )
        drawCloud(
            center = Offset(cloud3Offset, size.height * 0.25f),
            size = 100f,
            color = cloudColor
        )
    }
}

private fun DrawScope.drawCloud(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        // Simple cloud shape using circles
        addOval(
            androidx.compose.ui.geometry.Rect(
                center.x - size * 0.6f,
                center.y - size * 0.3f,
                center.x + size * 0.6f,
                center.y + size * 0.5f
            )
        )
        addOval(
            androidx.compose.ui.geometry.Rect(
                center.x - size * 0.3f,
                center.y - size * 0.5f,
                center.x + size * 0.3f,
                center.y + size * 0.3f
            )
        )
        addOval(
            androidx.compose.ui.geometry.Rect(
                center.x,
                center.y - size * 0.4f,
                center.x + size * 0.5f,
                center.y + size * 0.4f
            )
        )
    }
    drawPath(path, color)
}

