package com.baloosof.notesap.groerkpofek.presentation.di

import com.baloosof.notesap.groerkpofek.data.repo.BalloonNotesRepository
import com.baloosof.notesap.groerkpofek.data.shar.BalloonNotesSharedPreference
import com.baloosof.notesap.groerkpofek.data.utils.BalloonNotesPushToken
import com.baloosof.notesap.groerkpofek.data.utils.BalloonNotesSystemService
import com.baloosof.notesap.groerkpofek.domain.usecases.BalloonNotesGetAllUseCase
import com.baloosof.notesap.groerkpofek.presentation.pushhandler.BalloonNotesPushHandler
import com.baloosof.notesap.groerkpofek.presentation.ui.load.BalloonNotesLoadViewModel
import com.baloosof.notesap.groerkpofek.presentation.ui.view.BalloonNotesViFun
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val balloonNotesModule = module {
    factory {
        BalloonNotesPushHandler()
    }
    single {
        BalloonNotesRepository()
    }
    single {
        BalloonNotesSharedPreference(get())
    }
    factory {
        BalloonNotesPushToken()
    }
    factory {
        BalloonNotesSystemService(get())
    }
    factory {
        BalloonNotesGetAllUseCase(
            get(), get(), get()
        )
    }
    factory {
        BalloonNotesViFun(get())
    }
    viewModel {
        BalloonNotesLoadViewModel(get(), get(), get())
    }
}