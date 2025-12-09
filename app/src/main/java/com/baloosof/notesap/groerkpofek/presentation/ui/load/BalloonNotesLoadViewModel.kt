package com.baloosof.notesap.groerkpofek.presentation.ui.load

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.baloosof.notesap.groerkpofek.data.shar.BalloonNotesSharedPreference
import com.baloosof.notesap.groerkpofek.data.utils.BalloonNotesSystemService
import com.baloosof.notesap.groerkpofek.domain.usecases.BalloonNotesGetAllUseCase
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesAppsFlyerState
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BalloonNotesLoadViewModel(
    private val balloonNotesGetAllUseCase: BalloonNotesGetAllUseCase,
    private val balloonNotesSharedPreference: BalloonNotesSharedPreference,
    private val balloonNotesSystemService: BalloonNotesSystemService
) : ViewModel() {

    private val _balloonNotesHomeScreenState: MutableStateFlow<BalloonNotesHomeScreenState> =
        MutableStateFlow(BalloonNotesHomeScreenState.BalloonNotesLoading)
    val balloonNotesHomeScreenState = _balloonNotesHomeScreenState.asStateFlow()

    private var balloonNotesGetApps = false


    init {
        viewModelScope.launch {
            when (balloonNotesSharedPreference.balloonNotesAppState) {
                0 -> {
                    if (balloonNotesSystemService.balloonNotesIsOnline()) {
                        BalloonNotesApplication.balloonNotesConversionFlow.collect {
                            when(it) {
                                BalloonNotesAppsFlyerState.BalloonNotesDefault -> {}
                                BalloonNotesAppsFlyerState.BalloonNotesError -> {
                                    balloonNotesSharedPreference.balloonNotesAppState = 2
                                    _balloonNotesHomeScreenState.value =
                                        BalloonNotesHomeScreenState.BalloonNotesError
                                    balloonNotesGetApps = true
                                }
                                is BalloonNotesAppsFlyerState.BalloonNotesSuccess -> {
                                    if (!balloonNotesGetApps) {
                                        balloonNotesGetData(it.balloonNotesData)
                                        balloonNotesGetApps = true
                                    }
                                }
                            }
                        }
                    } else {
                        _balloonNotesHomeScreenState.value =
                            BalloonNotesHomeScreenState.BalloonNotesNotInternet
                    }
                }
                1 -> {
                    if (balloonNotesSystemService.balloonNotesIsOnline()) {
                        if (BalloonNotesApplication.BALLOON_NOTES_FB_LI != null) {
                            _balloonNotesHomeScreenState.value =
                                BalloonNotesHomeScreenState.BalloonNotesSuccess(
                                    BalloonNotesApplication.BALLOON_NOTES_FB_LI.toString()
                                )
                        } else if (System.currentTimeMillis() / 1000 > balloonNotesSharedPreference.balloonNotesExpired) {
                            Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Current time more then expired, repeat request")
                            BalloonNotesApplication.balloonNotesConversionFlow.collect {
                                when(it) {
                                    BalloonNotesAppsFlyerState.BalloonNotesDefault -> {}
                                    BalloonNotesAppsFlyerState.BalloonNotesError -> {
                                        _balloonNotesHomeScreenState.value =
                                            BalloonNotesHomeScreenState.BalloonNotesSuccess(
                                                balloonNotesSharedPreference.balloonNotesSavedUrl
                                            )
                                        balloonNotesGetApps = true
                                    }
                                    is BalloonNotesAppsFlyerState.BalloonNotesSuccess -> {
                                        if (!balloonNotesGetApps) {
                                            balloonNotesGetData(it.balloonNotesData)
                                            balloonNotesGetApps = true
                                        }
                                    }
                                }
                            }
                        } else {
                            Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Current time less then expired, use saved url")
                            _balloonNotesHomeScreenState.value =
                                BalloonNotesHomeScreenState.BalloonNotesSuccess(
                                    balloonNotesSharedPreference.balloonNotesSavedUrl
                                )
                        }
                    } else {
                        _balloonNotesHomeScreenState.value =
                            BalloonNotesHomeScreenState.BalloonNotesNotInternet
                    }
                }
                2 -> {
                    _balloonNotesHomeScreenState.value =
                        BalloonNotesHomeScreenState.BalloonNotesError
                }
            }
        }
    }


    private suspend fun balloonNotesGetData(conversation: MutableMap<String, Any>?) {
        val balloonNotesData = balloonNotesGetAllUseCase.invoke(conversation)
        if (balloonNotesSharedPreference.balloonNotesAppState == 0) {
            if (balloonNotesData == null) {
                balloonNotesSharedPreference.balloonNotesAppState = 2
                _balloonNotesHomeScreenState.value =
                    BalloonNotesHomeScreenState.BalloonNotesError
            } else {
                balloonNotesSharedPreference.balloonNotesAppState = 1
                balloonNotesSharedPreference.apply {
                    balloonNotesExpired = balloonNotesData.balloonNotesExpires
                    balloonNotesSavedUrl = balloonNotesData.balloonNotesUrl
                }
                _balloonNotesHomeScreenState.value =
                    BalloonNotesHomeScreenState.BalloonNotesSuccess(balloonNotesData.balloonNotesUrl)
            }
        } else  {
            if (balloonNotesData == null) {
                _balloonNotesHomeScreenState.value =
                    BalloonNotesHomeScreenState.BalloonNotesSuccess(balloonNotesSharedPreference.balloonNotesSavedUrl)
            } else {
                balloonNotesSharedPreference.apply {
                    balloonNotesExpired = balloonNotesData.balloonNotesExpires
                    balloonNotesSavedUrl = balloonNotesData.balloonNotesUrl
                }
                _balloonNotesHomeScreenState.value =
                    BalloonNotesHomeScreenState.BalloonNotesSuccess(balloonNotesData.balloonNotesUrl)
            }
        }
    }


    sealed class BalloonNotesHomeScreenState {
        data object BalloonNotesLoading : BalloonNotesHomeScreenState()
        data object BalloonNotesError : BalloonNotesHomeScreenState()
        data class BalloonNotesSuccess(val data: String) : BalloonNotesHomeScreenState()
        data object BalloonNotesNotInternet: BalloonNotesHomeScreenState()
    }
}