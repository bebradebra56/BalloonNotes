package com.baloosof.notesap.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.baloosof.notesap.ui.theme.BalloonYellow
import com.baloosof.notesap.ui.theme.BalloonYellowDark

@Composable
fun FlyAwayAnimation(
    isActive: Boolean,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(2000, easing = FastOutSlowInEasing),
        finishedListener = {
            if (it == 1f) {
                onFinish()
            }
        },
        label = "flyAway"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isActive) 0.3f else 1f,
        animationSpec = tween(2000, easing = FastOutSlowInEasing),
        label = "scale"
    )
    
    if (isActive) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .offset(y = (-animatedProgress * 1000).dp)
                    .scale(scale)
                    .alpha(1f - animatedProgress * 0.5f)
                    .size(150.dp)
                    .shadow(8.dp, CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BalloonYellow,
                                BalloonYellowDark
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }
    }
}

