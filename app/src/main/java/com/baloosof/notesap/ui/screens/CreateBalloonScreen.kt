package com.baloosof.notesap.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.baloosof.notesap.data.model.Balloon
import com.baloosof.notesap.ui.components.CloudBackground
import com.baloosof.notesap.ui.theme.BalloonYellow
import com.baloosof.notesap.ui.theme.BalloonYellowDark
import com.baloosof.notesap.ui.theme.TextDark
import com.baloosof.notesap.ui.viewmodel.BalloonViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBalloonScreen(
    navController: NavController,
    balloonId: String,
    viewModel: BalloonViewModel = koinViewModel()
) {
    val balloons by viewModel.balloons.collectAsState()
    val existingBalloon = balloons.find { it.id == balloonId }
    
    var text by remember { mutableStateOf(existingBalloon?.text ?: "") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "balloon")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Background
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
        
        CloudBackground()
        
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            if (existingBalloon != null) "Edit Balloon" else "Create Balloon",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.2f),
                                    offset = androidx.compose.ui.geometry.Offset(1f, 1f),
                                    blurRadius = 3f
                                )
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    actions = {
                        if (existingBalloon != null) {
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // Animated balloon preview
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(scale)
                        .shadow(12.dp, CircleShape)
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
                            .size(70.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = (-15).dp, y = 15.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
                                        androidx.compose.ui.graphics.Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                    
                    if (text.isNotEmpty()) {
                        Text(
                            text = text,
                            color = TextDark,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
                
                // Input field
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("What's your task?") },
                    placeholder = { Text("Enter your goal or note...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 5
                )
                
                // Save button
                Button(
                    onClick = {
                        if (text.isNotBlank()) {
                            if (existingBalloon != null) {
                                viewModel.updateBalloon(
                                    existingBalloon.copy(text = text)
                                )
                            } else {
                                viewModel.addBalloon(text)
                            }
                            navController.navigateUp()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = text.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        if (existingBalloon != null) "Update Balloon" else "Create Balloon",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        // Delete confirmation dialog
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Balloon?") },
                text = { Text("Are you sure you want to delete this balloon?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            existingBalloon?.let { viewModel.deleteBalloon(it.id) }
                            showDeleteDialog = false
                            navController.navigateUp()
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

