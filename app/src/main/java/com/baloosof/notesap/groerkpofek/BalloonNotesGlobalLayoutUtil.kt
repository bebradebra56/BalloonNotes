package com.baloosof.notesap.groerkpofek

import android.app.Activity
import android.graphics.Rect
import android.view.View
import android.widget.FrameLayout
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication

class BalloonNotesGlobalLayoutUtil {

    private var balloonNotesMChildOfContent: View? = null
    private var balloonNotesUsableHeightPrevious = 0

    fun balloonNotesAssistActivity(activity: Activity) {
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        balloonNotesMChildOfContent = content.getChildAt(0)

        balloonNotesMChildOfContent?.viewTreeObserver?.addOnGlobalLayoutListener {
            possiblyResizeChildOfContent(activity)
        }
    }

    private fun possiblyResizeChildOfContent(activity: Activity) {
        val balloonNotesUsableHeightNow = balloonNotesComputeUsableHeight()
        if (balloonNotesUsableHeightNow != balloonNotesUsableHeightPrevious) {
            val balloonNotesUsableHeightSansKeyboard = balloonNotesMChildOfContent?.rootView?.height ?: 0
            val balloonNotesHeightDifference = balloonNotesUsableHeightSansKeyboard - balloonNotesUsableHeightNow

            if (balloonNotesHeightDifference > (balloonNotesUsableHeightSansKeyboard / 4)) {
                activity.window.setSoftInputMode(BalloonNotesApplication.balloonNotesInputMode)
            } else {
                activity.window.setSoftInputMode(BalloonNotesApplication.balloonNotesInputMode)
            }
//            mChildOfContent?.requestLayout()
            balloonNotesUsableHeightPrevious = balloonNotesUsableHeightNow
        }
    }

    private fun balloonNotesComputeUsableHeight(): Int {
        val r = Rect()
        balloonNotesMChildOfContent?.getWindowVisibleDisplayFrame(r)
        return r.bottom - r.top  // Visible height без status bar
    }
}