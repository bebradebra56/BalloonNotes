package com.baloosof.notesap

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.baloosof.notesap.groerkpofek.BalloonNotesGlobalLayoutUtil
import com.baloosof.notesap.groerkpofek.balloonNotesSetupSystemBars
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication
import com.baloosof.notesap.groerkpofek.presentation.pushhandler.BalloonNotesPushHandler
import org.koin.android.ext.android.inject

class BalloonNotesActivity : AppCompatActivity() {

    private val balloonNotesPushHandler by inject<BalloonNotesPushHandler>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        balloonNotesSetupSystemBars()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_balloon_notes)

        val balloonNotesRootView = findViewById<View>(android.R.id.content)
        BalloonNotesGlobalLayoutUtil().balloonNotesAssistActivity(this)
        ViewCompat.setOnApplyWindowInsetsListener(balloonNotesRootView) { balloonNotesView, balloonNotesInsets ->
            val balloonNotesSystemBars = balloonNotesInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val balloonNotesDisplayCutout = balloonNotesInsets.getInsets(WindowInsetsCompat.Type.displayCutout())
            val balloonNotesIme = balloonNotesInsets.getInsets(WindowInsetsCompat.Type.ime())


            val balloonNotesTopPadding = maxOf(balloonNotesSystemBars.top, balloonNotesDisplayCutout.top)
            val balloonNotesLeftPadding = maxOf(balloonNotesSystemBars.left, balloonNotesDisplayCutout.left)
            val balloonNotesRightPadding = maxOf(balloonNotesSystemBars.right, balloonNotesDisplayCutout.right)
            window.setSoftInputMode(BalloonNotesApplication.balloonNotesInputMode)

            if (window.attributes.softInputMode == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN) {
                Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "ADJUST PUN")
                val balloonNotesBottomInset = maxOf(balloonNotesSystemBars.bottom, balloonNotesDisplayCutout.bottom)

                balloonNotesView.setPadding(balloonNotesLeftPadding, balloonNotesTopPadding, balloonNotesRightPadding, 0)

                balloonNotesView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = balloonNotesBottomInset
                }
            } else {
                Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "ADJUST RESIZE")

                val balloonNotesBottomInset = maxOf(balloonNotesSystemBars.bottom, balloonNotesDisplayCutout.bottom, balloonNotesIme.bottom)

                balloonNotesView.setPadding(balloonNotesLeftPadding, balloonNotesTopPadding, balloonNotesRightPadding, 0)

                balloonNotesView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = balloonNotesBottomInset
                }
            }



            WindowInsetsCompat.CONSUMED
        }
        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Activity onCreate()")
        balloonNotesPushHandler.balloonNotesHandlePush(intent.extras)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            balloonNotesSetupSystemBars()
        }
    }

    override fun onResume() {
        super.onResume()
        balloonNotesSetupSystemBars()
    }
}