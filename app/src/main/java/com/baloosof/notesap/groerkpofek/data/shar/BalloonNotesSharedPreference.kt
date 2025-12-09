package com.baloosof.notesap.groerkpofek.data.shar

import android.content.Context
import androidx.core.content.edit

class BalloonNotesSharedPreference(context: Context) {
    private val balloonNotesPrefs = context.getSharedPreferences("balloonNotesSharedPrefsAb", Context.MODE_PRIVATE)

    var balloonNotesSavedUrl: String
        get() = balloonNotesPrefs.getString(BALLOON_NOTES_SAVED_URL, "") ?: ""
        set(value) = balloonNotesPrefs.edit { putString(BALLOON_NOTES_SAVED_URL, value) }

    var balloonNotesExpired : Long
        get() = balloonNotesPrefs.getLong(BALLOON_NOTES_EXPIRED, 0L)
        set(value) = balloonNotesPrefs.edit { putLong(BALLOON_NOTES_EXPIRED, value) }

    var balloonNotesAppState: Int
        get() = balloonNotesPrefs.getInt(BALLOON_NOTES_APPLICATION_STATE, 0)
        set(value) = balloonNotesPrefs.edit { putInt(BALLOON_NOTES_APPLICATION_STATE, value) }

    var balloonNotesNotificationRequest: Long
        get() = balloonNotesPrefs.getLong(BALLOON_NOTES_NOTIFICAITON_REQUEST, 0L)
        set(value) = balloonNotesPrefs.edit { putLong(BALLOON_NOTES_NOTIFICAITON_REQUEST, value) }

    var balloonNotesNotificationRequestedBefore: Boolean
        get() = balloonNotesPrefs.getBoolean(BALLOON_NOTES_NOTIFICATION_REQUEST_BEFORE, false)
        set(value) = balloonNotesPrefs.edit { putBoolean(
            BALLOON_NOTES_NOTIFICATION_REQUEST_BEFORE, value) }

    companion object {
        private const val BALLOON_NOTES_SAVED_URL = "balloonNotesSavedUrl"
        private const val BALLOON_NOTES_EXPIRED = "balloonNotesExpired"
        private const val BALLOON_NOTES_APPLICATION_STATE = "balloonNotesApplicationState"
        private const val BALLOON_NOTES_NOTIFICAITON_REQUEST = "balloonNotesNotificationRequest"
        private const val BALLOON_NOTES_NOTIFICATION_REQUEST_BEFORE = "balloonNotesNotificationRequestedBefore"
    }
}