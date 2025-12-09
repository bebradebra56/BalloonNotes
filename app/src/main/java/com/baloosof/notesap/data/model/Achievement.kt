package com.baloosof.notesap.data.model

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val isUnlocked: Boolean = false
)

object AchievementTypes {
    const val SENT_TO_SKY = "sent_to_sky"
    const val POPPED = "popped"
    const val TOTAL_COMPLETED = "total_completed"
    const val CONSECUTIVE_DAYS = "consecutive_days"
}

