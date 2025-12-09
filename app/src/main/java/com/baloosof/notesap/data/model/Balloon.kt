package com.baloosof.notesap.data.model

data class Balloon(
    val id: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val inflationLevel: Float = 0f, // 0.0 to 1.0
    val isCompleted: Boolean = false
)

