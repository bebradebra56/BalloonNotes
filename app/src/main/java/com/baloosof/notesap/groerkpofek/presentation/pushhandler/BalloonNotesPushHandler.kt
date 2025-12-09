package com.baloosof.notesap.groerkpofek.presentation.pushhandler

import android.os.Bundle
import android.util.Log
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication

class BalloonNotesPushHandler {
    fun balloonNotesHandlePush(extras: Bundle?) {
        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Extras from Push = ${extras?.keySet()}")
        if (extras != null) {
            val map = balloonNotesBundleToMap(extras)
            Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Map from Push = $map")
            map?.let {
                if (map.containsKey("url")) {
                    BalloonNotesApplication.BALLOON_NOTES_FB_LI = map["url"]
                    Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "UrlFromActivity = $map")
                }
            }
        } else {
            Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Push data no!")
        }
    }

    private fun balloonNotesBundleToMap(extras: Bundle): Map<String, String?>? {
        val map: MutableMap<String, String?> = HashMap()
        val ks = extras.keySet()
        val iterator: Iterator<String> = ks.iterator()
        while (iterator.hasNext()) {
            val key = iterator.next()
            map[key] = extras.getString(key)
        }
        return map
    }

}