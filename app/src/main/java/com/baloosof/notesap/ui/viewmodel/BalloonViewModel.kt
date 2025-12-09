package com.baloosof.notesap.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baloosof.notesap.data.model.Achievement
import com.baloosof.notesap.data.model.AppTheme
import com.baloosof.notesap.data.model.Balloon
import com.baloosof.notesap.data.repository.BalloonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BalloonViewModel(
    private val repository: BalloonRepository
) : ViewModel() {
    
    val balloons: StateFlow<List<Balloon>> = repository.getBalloonsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val achievements: StateFlow<List<Achievement>> = repository.getAchievementsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val theme: StateFlow<AppTheme> = repository.getThemeFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppTheme.DAY)
    
    private val _showCompletionDialog = MutableStateFlow<Balloon?>(null)
    val showCompletionDialog: StateFlow<Balloon?> = _showCompletionDialog.asStateFlow()
    
    fun addBalloon(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val balloon = repository.createBalloon(text)
            repository.addBalloon(balloon)
        }
    }
    
    fun updateBalloon(balloon: Balloon) {
        viewModelScope.launch {
            repository.updateBalloon(balloon)
        }
    }
    
    fun deleteBalloon(balloonId: String) {
        viewModelScope.launch {
            repository.deleteBalloon(balloonId)
        }
    }
    
    fun showCompletionDialog(balloon: Balloon) {
        _showCompletionDialog.value = balloon
    }
    
    fun hideCompletionDialog() {
        _showCompletionDialog.value = null
    }
    
    fun completeBalloon(balloonId: String, sentToSky: Boolean) {
        viewModelScope.launch {
            repository.completeBalloon(balloonId, sentToSky)
            _showCompletionDialog.value = null
        }
    }
    
    fun inflateAllBalloons() {
        viewModelScope.launch {
            balloons.value.forEach { balloon ->
                if (!balloon.isCompleted && balloon.inflationLevel < 1f) {
                    val newInflation = (balloon.inflationLevel + 0.1f).coerceAtMost(1f)
                    repository.updateBalloon(balloon.copy(inflationLevel = newInflation))
                }
            }
        }
    }
    
    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            repository.setTheme(theme)
        }
    }
}

