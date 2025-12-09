package com.baloosof.notesap.groerkpofek.data.utils

import android.util.Log
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import java.lang.Exception

class BalloonNotesPushToken {

    suspend fun balloonNotesGetToken(
        balloonNotesMaxAttempts: Int = 7,
        balloonNotesDelayMs: Long = 1500
    ): String {

        repeat(balloonNotesMaxAttempts - 1) {
            try {
                val balloonNotesToken = FirebaseMessaging.getInstance().token.await()
                return balloonNotesToken
            } catch (e: Exception) {
                Log.e(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Token error (attempt ${it + 1}): ${e.message}")
                delay(balloonNotesDelayMs)
            }
        }

        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            Log.e(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Token error final: ${e.message}")
            "null"
        }
    }


}