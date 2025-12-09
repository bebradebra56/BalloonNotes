package com.baloosof.notesap.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.baloosof.notesap.data.model.Balloon
import com.baloosof.notesap.ui.theme.BalloonYellow
import com.baloosof.notesap.ui.theme.BalloonYellowDark
import com.baloosof.notesap.ui.theme.TextDark
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class BalloonFragment(
    val angle: Float,
    val speed: Float,
    val rotation: Float,
    val size: Float,
    val color: Color
)

@Composable
fun BalloonPopEffect(
    balloon: Balloon,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var animationPhase by remember { mutableStateOf(0) }
    var shakeToggle by remember { mutableStateOf(false) }
    
    // Shake effect - rapid toggling
    LaunchedEffect(animationPhase) {
        if (animationPhase == 0) {
            repeat(10) {
                shakeToggle = !shakeToggle
                delay(30)
            }
        }
    }
    
    val shakeOffsetX = if (animationPhase == 0) {
        if (shakeToggle) 8f else -8f
    } else 0f
    
    val inflateScale by animateFloatAsState(
        targetValue = when (animationPhase) {
            0 -> 1.25f
            1 -> 1.4f
            else -> 0f
        },
        animationSpec = tween(
            durationMillis = if (animationPhase == 0) 300 else 100,
            easing = if (animationPhase == 1) LinearEasing else LinearOutSlowInEasing
        ),
        label = "inflate"
    )
    
    val balloonAlpha by animateFloatAsState(
        targetValue = if (animationPhase >= 2) 0f else 1f,
        animationSpec = tween(50),
        label = "balloonAlpha"
    )
    
    LaunchedEffect(Unit) {
        delay(300) // Shake and inflate phase
        animationPhase = 1
        delay(100) // Quick final inflate before explosion
        animationPhase = 2 // Explosion
        delay(1700) // Show effects
        onComplete()
    }
    
    Box(
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth()
            .aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        // Original balloon with shake and inflate
        if (animationPhase < 2) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = shakeOffsetX
                        scaleX = inflateScale
                        scaleY = inflateScale
                        alpha = balloonAlpha
                    }
            ) {
                BalloonVisual(balloon)
            }
        }
        
        // Explosion effects - show from phase 2
        if (animationPhase >= 2) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = (-20).dp)
            ) {
                ExplosionFragments(
                    isActive = true,
                    baseSize = 200.dp
                )
                
                FlashEffect(isActive = true)
                
                StarBurst(isActive = true)
            }
        }
    }
}

@Composable
private fun BalloonVisual(balloon: Balloon) {
    val baseSize = 120.dp
    val inflationSize = baseSize + (40.dp * balloon.inflationLevel)
    
    Box(
        modifier = Modifier.size(inflationSize),
        contentAlignment = Alignment.Center
    ) {
        // Shadow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 4.dp)
                .alpha(0.3f)
                .background(Color.Black.copy(alpha = 0.2f), CircleShape)
        )
        
        // Main balloon
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(8.dp, CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BalloonYellow,
                            BalloonYellowDark
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Glossy highlight
            Box(
                modifier = Modifier
                    .size(inflationSize * 0.4f)
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = 10.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.6f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
            
            // Text (minimal or hidden during animation)
            androidx.compose.material3.Text(
                text = balloon.text,
                color = TextDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun ExplosionFragments(
    isActive: Boolean,
    baseSize: androidx.compose.ui.unit.Dp
) {
    val fragments = remember {
        List(16) { index ->
            BalloonFragment(
                angle = (index * 22.5f),
                speed = Random.nextFloat() * 100f + 80f,
                rotation = Random.nextFloat() * 720f,
                size = Random.nextFloat() * 25f + 15f,
                color = if (index % 3 == 0) BalloonYellow else BalloonYellowDark
            )
        }
    }
    
    val progress by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "fragmentProgress"
    )
    
    Canvas(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        
        fragments.forEach { fragment ->
            val distance = fragment.speed * progress
            val radians = Math.toRadians(fragment.angle.toDouble())
            val x = centerX + cos(radians).toFloat() * distance
            val y = centerY + sin(radians).toFloat() * distance
            val alpha = (1f - progress * 0.8f).coerceAtLeast(0f)
            val currentRotation = fragment.rotation * progress
            val scale = 1f - progress * 0.3f
            
            rotate(currentRotation, Offset(x, y)) {
                // Draw irregular fragment shape
                val fragmentSize = fragment.size * scale
                val path = Path().apply {
                    moveTo(x, y - fragmentSize / 2)
                    lineTo(x + fragmentSize / 2, y - fragmentSize / 4)
                    lineTo(x + fragmentSize / 3, y + fragmentSize / 2)
                    lineTo(x - fragmentSize / 3, y + fragmentSize / 3)
                    lineTo(x - fragmentSize / 2, y - fragmentSize / 4)
                    close()
                }
                drawPath(
                    path = path,
                    color = fragment.color.copy(alpha = alpha)
                )
            }
        }
    }
}

@Composable
private fun FlashEffect(isActive: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 4f else 0.5f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "flashScale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (isActive) 0f else 0.9f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "flashAlpha"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(scale)
                .alpha(alpha)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            Color.Yellow.copy(alpha = 0.7f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )
    }
}

@Composable
private fun StarBurst(isActive: Boolean) {
    val progress by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "starBurstProgress"
    )
    
    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        
        // Draw radiating lines
        for (angle in 0 until 360 step 15) {
            val radians = Math.toRadians(angle.toDouble())
            val startRadius = 20f
            val endRadius = 20f + progress * 120f
            val alpha = (1f - progress) * 0.8f
            val thickness = 3f + (1f - progress) * 2f
            
            drawLine(
                color = Color.White.copy(alpha = alpha),
                start = Offset(
                    centerX + cos(radians).toFloat() * startRadius,
                    centerY + sin(radians).toFloat() * startRadius
                ),
                end = Offset(
                    centerX + cos(radians).toFloat() * endRadius,
                    centerY + sin(radians).toFloat() * endRadius
                ),
                strokeWidth = thickness
            )
        }
        
        // Draw expanding circles
        for (i in 0..3) {
            val circleProgress = (progress - i * 0.1f).coerceIn(0f, 1f)
            val radius = 40f + circleProgress * 100f
            val alpha = (1f - circleProgress) * 0.6f
            
            drawCircle(
                color = BalloonYellow.copy(alpha = alpha),
                radius = radius,
                center = Offset(centerX, centerY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
            )
        }
    }
}
