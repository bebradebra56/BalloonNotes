package com.baloosof.notesap.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baloosof.notesap.data.model.AppTheme
import com.baloosof.notesap.data.model.Balloon
import com.baloosof.notesap.ui.components.*
import com.baloosof.notesap.ui.navigation.Screen
import com.baloosof.notesap.ui.viewmodel.BalloonViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: BalloonViewModel = koinViewModel()
) {
    val balloons by viewModel.balloons.collectAsState()
    val theme by viewModel.theme.collectAsState()
    val showCompletionDialog by viewModel.showCompletionDialog.collectAsState()
    
    var showThemeDialog by remember { mutableStateOf(false) }
    var animatingBalloonId by remember { mutableStateOf<String?>(null) }
    var animationType by remember { mutableStateOf<AnimationType?>(null) }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        viewModel.inflateAllBalloons()
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Background gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.primary
                        )
                    )
                )
        )
        
        // Animated clouds
        CloudBackground()
        
        // Main content
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Balloon Notes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = Color.Black.copy(alpha = 0.2f),
                                    offset = androidx.compose.ui.geometry.Offset(1f, 1f),
                                    blurRadius = 3f
                                )
                            )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    actions = {
                        IconButton(
                            onClick = { 
                                if (animatingBalloonId == null) {
                                    showThemeDialog = true
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Palette,
                                contentDescription = "Change Theme",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = { 
                                if (animatingBalloonId == null) {
                                    navController.navigate(Screen.Achievements.route)
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = "Achievements",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = {
                                if (animatingBalloonId == null) {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://balloonnottes.com/privacy-policy.html"))
                                    context.startActivity(intent)
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Policy,
                                contentDescription = "Privacy Policy",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { 
                        if (animatingBalloonId == null) {
                            navController.navigate(Screen.CreateBalloon.createRoute())
                        }
                    },
                    modifier = Modifier
                        .size(70.dp)
                        .shadow(8.dp, CircleShape),
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Balloon",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        ) { padding ->
            if (balloons.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Tap + to create your first balloon!",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.3f),
                                offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                                blurRadius = 4f
                            )
                        )
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        items(balloons, key = { it.id }) { balloon ->
                            AnimatedBalloonCard(
                                balloon = balloon,
                                isAnimating = animatingBalloonId == balloon.id,
                                animationType = if (animatingBalloonId == balloon.id) animationType else null,
                                isBlocked = animatingBalloonId != null && animatingBalloonId != balloon.id,
                                onClick = {
                                    if (animatingBalloonId == null) {
                                        viewModel.showCompletionDialog(balloon)
                                    }
                                },
                                onLongClick = {
                                    if (animatingBalloonId == null) {
                                        navController.navigate(Screen.CreateBalloon.createRoute(balloon.id))
                                    }
                                },
                                onAnimationComplete = {
                                    scope.launch {
                                        val sentToSky = animationType == AnimationType.FLY_AWAY
                                        viewModel.completeBalloon(balloon.id, sentToSky)
                                        animatingBalloonId = null
                                        animationType = null
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
        
        // Completion dialog
        showCompletionDialog?.let { balloon ->
            CompletionDialog(
                balloon = balloon,
                onDismiss = { viewModel.hideCompletionDialog() },
                onSendToSky = {
                    triggerVibration(context)
                    animatingBalloonId = balloon.id
                    animationType = AnimationType.FLY_AWAY
                    viewModel.hideCompletionDialog()
                },
                onPop = {
                    triggerVibration(context)
                    animatingBalloonId = balloon.id
                    animationType = AnimationType.POP
                    viewModel.hideCompletionDialog()
                }
            )
        }
        
        // Theme selection dialog
        if (showThemeDialog) {
            ThemeSelectionDialog(
                currentTheme = theme,
                onThemeSelected = { newTheme ->
                    viewModel.setTheme(newTheme)
                    showThemeDialog = false
                },
                onDismiss = { showThemeDialog = false }
            )
        }
        
        // Blocking overlay during animation
        if (animatingBalloonId != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
                    .pointerInput(Unit) {
                        detectTapGestures {
                            // Block all touches during animation
                        }
                    }
            )
        }
    }
}

enum class AnimationType {
    FLY_AWAY,
    POP
}

@Composable
fun AnimatedBalloonCard(
    balloon: Balloon,
    isAnimating: Boolean,
    animationType: AnimationType?,
    isBlocked: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAnimationComplete: () -> Unit
) {
    var showConfetti by remember { mutableStateOf(false) }
    
    LaunchedEffect(isAnimating, animationType) {
        if (isAnimating && animationType == AnimationType.POP) {
            showConfetti = true
        }
    }
    
    Box(modifier = Modifier.fillMaxWidth()) {
        when {
            isAnimating && animationType == AnimationType.FLY_AWAY -> {
                AnimatedFlyAwayBalloon(
                    balloon = balloon,
                    onComplete = {
                        onAnimationComplete()
                    }
                )
            }
            isAnimating && animationType == AnimationType.POP -> {
                Box {
                    BalloonPopEffect(
                        balloon = balloon,
                        onComplete = {
                            onAnimationComplete()
                        }
                    )
                    if (showConfetti) {
                        ConfettiEffect(
                            isActive = true,
                            onFinish = {
                                showConfetti = false
                            }
                        )
                    }
                }
            }
            else -> {
                Box(
                    modifier = if (isBlocked) {
                        Modifier.alpha(0.5f)
                    } else {
                        Modifier
                    }
                ) {
                    BalloonCard(
                        balloon = balloon,
                        onClick = if (!isBlocked) onClick else { {} },
                        onLongClick = if (!isBlocked) onLongClick else { {} }
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedFlyAwayBalloon(
    balloon: Balloon,
    onComplete: () -> Unit
) {
    var startAnimation by remember { mutableStateOf(false) }
    
    val offsetY by animateFloatAsState(
        targetValue = if (startAnimation) -2000f else 0f,
        animationSpec = tween(2000, easing = FastOutSlowInEasing),
        finishedListener = {
            onComplete()
        },
        label = "flyAway"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 0.3f else 1f,
        animationSpec = tween(2000, easing = FastOutSlowInEasing),
        label = "scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 0f else 1f,
        animationSpec = tween(2000, easing = FastOutSlowInEasing),
        label = "alpha"
    )
    
    LaunchedEffect(Unit) {
        startAnimation = true
    }
    
    Box(
        modifier = Modifier
            .offset(y = offsetY.dp)
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                alpha = alpha
            )
    ) {
        BalloonCard(
            balloon = balloon,
            onClick = {},
            onLongClick = {}
        )
    }
}


@Composable
fun CompletionDialog(
    balloon: Balloon,
    onDismiss: () -> Unit,
    onSendToSky: () -> Unit,
    onPop: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                "Complete Task",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column {
                Text(
                    balloon.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    "How do you want to complete this balloon?",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onSendToSky()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        "✈️ Send to Sky",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = {
                        onPop()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Text(
                        "💥 Pop Balloon",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },

    )
}

@Composable
fun ThemeSelectionDialog(
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                "Select Theme",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ThemeOption(
                    name = "☀️ Day",
                    isSelected = currentTheme == AppTheme.DAY,
                    onClick = { onThemeSelected(AppTheme.DAY) }
                )
                ThemeOption(
                    name = "🌅 Sunset",
                    isSelected = currentTheme == AppTheme.SUNSET,
                    onClick = { onThemeSelected(AppTheme.SUNSET) }
                )
                ThemeOption(
                    name = "🌙 Night",
                    isSelected = currentTheme == AppTheme.NIGHT,
                    onClick = { onThemeSelected(AppTheme.NIGHT) }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    "Close",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    )
}

@Composable
fun ThemeOption(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.secondary 
            else 
                MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isSelected)
                MaterialTheme.colorScheme.onSecondary
            else
                MaterialTheme.colorScheme.onSurface
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        )
    ) {
        Text(
            text = name,
            fontSize = 18.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(8.dp),
            style = androidx.compose.ui.text.TextStyle(
                shadow = if (isSelected) {
                    Shadow(
                        color = Color.Black.copy(alpha = 0.3f),
                        offset = androidx.compose.ui.geometry.Offset(1f, 1f),
                        blurRadius = 2f
                    )
                } else null
            )
        )
    }
}

private fun triggerVibration(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(100)
        }
    } catch (e: Exception) {
        // Vibration not available
    }
}
