package com.baloosof.notesap.groerkpofek.presentation.notificiation

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.os.bundleOf
import com.baloosof.notesap.BalloonNotesActivity
import com.baloosof.notesap.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication

private const val BALLOON_NOTES_CHANNEL_ID = "balloon_notes_notifications"
private const val BALLOON_NOTES_CHANNEL_NAME = "BalloonNotes Notifications"
private const val BALLOON_NOTES_NOT_TAG = "BalloonNotes"

class BalloonNotesPushService : FirebaseMessagingService(){
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Обработка notification payload
        remoteMessage.notification?.let {
            if (remoteMessage.data.contains("url")) {
                balloonNotesShowNotification(it.title ?: BALLOON_NOTES_NOT_TAG, it.body ?: "", data = remoteMessage.data["url"])
            } else {
                balloonNotesShowNotification(it.title ?: BALLOON_NOTES_NOT_TAG, it.body ?: "", data = null)
            }
        }

        // Обработка data payload
        if (remoteMessage.data.isNotEmpty()) {
            balloonNotesHandleDataPayload(remoteMessage.data)
        }
    }

    private fun balloonNotesShowNotification(title: String, message: String, data: String?) {
        val balloonNotesNotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Создаем канал уведомлений для Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                BALLOON_NOTES_CHANNEL_ID,
                BALLOON_NOTES_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            balloonNotesNotificationManager.createNotificationChannel(channel)
        }

        val balloonNotesIntent = Intent(this, BalloonNotesActivity::class.java).apply {
            putExtras(bundleOf(
                "url" to data
            ))
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val balloonNotesPendingIntent = PendingIntent.getActivity(
            this,
            0,
            balloonNotesIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val balloonNotesNotification = NotificationCompat.Builder(this, BALLOON_NOTES_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.balloon_notes_noti_icon)
            .setAutoCancel(true)
            .setContentIntent(balloonNotesPendingIntent)
            .build()

        balloonNotesNotificationManager.notify(System.currentTimeMillis().toInt(), balloonNotesNotification)
    }

    private fun balloonNotesHandleDataPayload(data: Map<String, String>) {
        data.forEach { (key, value) ->
            Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Data key=$key value=$value")
        }
    }
}