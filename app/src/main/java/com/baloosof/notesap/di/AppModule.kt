package com.baloosof.notesap.di

import com.baloosof.notesap.data.repository.BalloonRepository
import com.baloosof.notesap.ui.viewmodel.BalloonViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { BalloonRepository(androidContext()) }
    viewModel { BalloonViewModel(get()) }
}

