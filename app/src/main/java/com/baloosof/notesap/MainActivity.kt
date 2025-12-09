package com.baloosof.notesap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.baloosof.notesap.ui.navigation.NavigationGraph
import com.baloosof.notesap.ui.theme.BalloonNotesTheme
import com.baloosof.notesap.ui.viewmodel.BalloonViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BalloonViewModel by viewModel()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            val theme by viewModel.theme.collectAsState()
            
            BalloonNotesTheme(appTheme = theme) {
                val navController = rememberNavController()
                NavigationGraph(navController = navController)
            }
        }
    }
}
