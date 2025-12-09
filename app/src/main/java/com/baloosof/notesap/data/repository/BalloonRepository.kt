package com.baloosof.notesap.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.baloosof.notesap.data.model.Achievement
import com.baloosof.notesap.data.model.AchievementTypes
import com.baloosof.notesap.data.model.AppTheme
import com.baloosof.notesap.data.model.Balloon
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "balloon_notes")

class BalloonRepository(private val context: Context) {
    
    private val BALLOONS_KEY = stringPreferencesKey("balloons")
    private val THEME_KEY = stringPreferencesKey("theme")
    private val SENT_COUNT_KEY = intPreferencesKey("sent_count")
    private val POPPED_COUNT_KEY = intPreferencesKey("popped_count")
    private val TOTAL_COMPLETED_KEY = intPreferencesKey("total_completed")
    private val LAST_ACTIVE_DAY_KEY = stringPreferencesKey("last_active_day")
    private val CONSECUTIVE_DAYS_KEY = intPreferencesKey("consecutive_days")
    
    fun getBalloonsFlow(): Flow<List<Balloon>> = context.dataStore.data.map { prefs ->
        val balloonsJson = prefs[BALLOONS_KEY] ?: "[]"
        deserializeBalloons(balloonsJson)
    }
    
    suspend fun addBalloon(balloon: Balloon) {
        context.dataStore.edit { prefs ->
            val currentBalloons = prefs[BALLOONS_KEY]?.let { deserializeBalloons(it) } ?: emptyList()
            val updatedBalloons = currentBalloons + balloon
            prefs[BALLOONS_KEY] = serializeBalloons(updatedBalloons)
        }
    }
    
    suspend fun updateBalloon(balloon: Balloon) {
        context.dataStore.edit { prefs ->
            val currentBalloons = prefs[BALLOONS_KEY]?.let { deserializeBalloons(it) } ?: emptyList()
            val updatedBalloons = currentBalloons.map { if (it.id == balloon.id) balloon else it }
            prefs[BALLOONS_KEY] = serializeBalloons(updatedBalloons)
        }
    }
    
    suspend fun deleteBalloon(balloonId: String) {
        context.dataStore.edit { prefs ->
            val currentBalloons = prefs[BALLOONS_KEY]?.let { deserializeBalloons(it) } ?: emptyList()
            val updatedBalloons = currentBalloons.filter { it.id != balloonId }
            prefs[BALLOONS_KEY] = serializeBalloons(updatedBalloons)
        }
    }
    
    suspend fun completeBalloon(balloonId: String, sentToSky: Boolean) {
        context.dataStore.edit { prefs ->
            val currentBalloons = prefs[BALLOONS_KEY]?.let { deserializeBalloons(it) } ?: emptyList()
            val updatedBalloons = currentBalloons.filter { it.id != balloonId }
            prefs[BALLOONS_KEY] = serializeBalloons(updatedBalloons)
            
            // Update stats
            if (sentToSky) {
                val sentCount = prefs[SENT_COUNT_KEY] ?: 0
                prefs[SENT_COUNT_KEY] = sentCount + 1
            } else {
                val poppedCount = prefs[POPPED_COUNT_KEY] ?: 0
                prefs[POPPED_COUNT_KEY] = poppedCount + 1
            }
            
            val totalCompleted = prefs[TOTAL_COMPLETED_KEY] ?: 0
            prefs[TOTAL_COMPLETED_KEY] = totalCompleted + 1
            
            // Update consecutive days
            updateConsecutiveDays(prefs)
        }
    }
    
    private fun updateConsecutiveDays(prefs: MutablePreferences) {
        val today = System.currentTimeMillis() / (1000 * 60 * 60 * 24) // Days since epoch
        val lastActiveDay = prefs[LAST_ACTIVE_DAY_KEY]?.toLongOrNull()
        val consecutiveDays = prefs[CONSECUTIVE_DAYS_KEY] ?: 0
        
        if (lastActiveDay == null) {
            prefs[CONSECUTIVE_DAYS_KEY] = 1
        } else if (lastActiveDay != today) {
            val yesterday = today - 1
            if (lastActiveDay == yesterday) {
                prefs[CONSECUTIVE_DAYS_KEY] = consecutiveDays + 1
            } else {
                prefs[CONSECUTIVE_DAYS_KEY] = 1
            }
        }
        prefs[LAST_ACTIVE_DAY_KEY] = today.toString()
    }
    
    fun getAchievementsFlow(): Flow<List<Achievement>> = context.dataStore.data.map { prefs ->
        val sentCount = prefs[SENT_COUNT_KEY] ?: 0
        val poppedCount = prefs[POPPED_COUNT_KEY] ?: 0
        val totalCompleted = prefs[TOTAL_COMPLETED_KEY] ?: 0
        val consecutiveDays = prefs[CONSECUTIVE_DAYS_KEY] ?: 0
        
        listOf(
            Achievement(
                id = "sky_10",
                title = "Sky Lover",
                description = "Send 10 balloons to sky",
                targetCount = 10,
                currentCount = sentCount,
                isUnlocked = sentCount >= 10
            ),
            Achievement(
                id = "sky_50",
                title = "Cloud Rider",
                description = "Send 50 balloons to sky",
                targetCount = 50,
                currentCount = sentCount,
                isUnlocked = sentCount >= 50
            ),
            Achievement(
                id = "pop_25",
                title = "Pop Master",
                description = "Pop 25 balloons",
                targetCount = 25,
                currentCount = poppedCount,
                isUnlocked = poppedCount >= 25
            ),
            Achievement(
                id = "total_100",
                title = "Century Club",
                description = "Complete 100 tasks",
                targetCount = 100,
                currentCount = totalCompleted,
                isUnlocked = totalCompleted >= 100
            ),
            Achievement(
                id = "streak_7",
                title = "Week Warrior",
                description = "7 days streak",
                targetCount = 7,
                currentCount = consecutiveDays,
                isUnlocked = consecutiveDays >= 7
            )
        )
    }
    
    fun getThemeFlow(): Flow<AppTheme> = context.dataStore.data.map { prefs ->
        val themeString = prefs[THEME_KEY] ?: AppTheme.DAY.name
        AppTheme.valueOf(themeString)
    }
    
    suspend fun setTheme(theme: AppTheme) {
        context.dataStore.edit { prefs ->
            prefs[THEME_KEY] = theme.name
        }
    }
    
    // Simple serialization (in production, use Gson or kotlinx.serialization)
    private fun serializeBalloons(balloons: List<Balloon>): String {
        return balloons.joinToString("|") { balloon ->
            "${balloon.id}~${balloon.text}~${balloon.createdAt}~${balloon.inflationLevel}~${balloon.isCompleted}"
        }
    }
    
    private fun deserializeBalloons(data: String): List<Balloon> {
        if (data.isEmpty() || data == "[]") return emptyList()
        return data.split("|").mapNotNull { balloonData ->
            try {
                val parts = balloonData.split("~")
                Balloon(
                    id = parts[0],
                    text = parts[1],
                    createdAt = parts[2].toLong(),
                    inflationLevel = parts[3].toFloat(),
                    isCompleted = parts[4].toBoolean()
                )
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun createBalloon(text: String): Balloon {
        return Balloon(
            id = UUID.randomUUID().toString(),
            text = text,
            inflationLevel = 0.3f
        )
    }
}

