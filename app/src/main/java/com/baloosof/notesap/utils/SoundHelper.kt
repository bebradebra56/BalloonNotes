package com.baloosof.notesap.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build

class SoundHelper(private val context: Context) {
    
    private val soundPool: SoundPool = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    } else {
        @Suppress("DEPRECATION")
        SoundPool(2, android.media.AudioManager.STREAM_MUSIC, 0)
    }
    
    // Note: Sound files would need to be added to res/raw/
    // For now, these are placeholders
    fun playPopSound() {
        // soundPool.play(popSoundId, 1f, 1f, 1, 0, 1f)
    }
    
    fun playFlyAwaySound() {
        // soundPool.play(flyAwaySoundId, 1f, 1f, 1, 0, 1f)
    }
    
    fun release() {
        soundPool.release()
    }
}

