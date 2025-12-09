package com.baloosof.notesap.groerkpofek.domain.usecases

import android.util.Log
import com.baloosof.notesap.groerkpofek.data.repo.BalloonNotesRepository
import com.baloosof.notesap.groerkpofek.data.utils.BalloonNotesPushToken
import com.baloosof.notesap.groerkpofek.data.utils.BalloonNotesSystemService
import com.baloosof.notesap.groerkpofek.domain.model.BalloonNotesEntity
import com.baloosof.notesap.groerkpofek.domain.model.BalloonNotesParam
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication

class BalloonNotesGetAllUseCase(
    private val balloonNotesRepository: BalloonNotesRepository,
    private val balloonNotesSystemService: BalloonNotesSystemService,
    private val balloonNotesPushToken: BalloonNotesPushToken,
) {
    suspend operator fun invoke(conversion: MutableMap<String, Any>?) : BalloonNotesEntity?{
        val params = BalloonNotesParam(
            balloonNotesLocale = balloonNotesSystemService.balloonNotesGetLocale(),
            balloonNotesPushToken = balloonNotesPushToken.balloonNotesGetToken(),
            balloonNotesAfId = balloonNotesSystemService.balloonNotesGetAppsflyerId()
        )
        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Params for request: $params")
        return balloonNotesRepository.balloonNotesGetClient(params, conversion)
    }



}