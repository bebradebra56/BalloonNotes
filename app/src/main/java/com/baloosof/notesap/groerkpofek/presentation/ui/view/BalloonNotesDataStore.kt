package com.baloosof.notesap.groerkpofek.presentation.ui.view

import android.annotation.SuppressLint
import android.widget.FrameLayout
import androidx.lifecycle.ViewModel

class BalloonNotesDataStore : ViewModel(){
    val balloonNotesViList: MutableList<BalloonNotesVi> = mutableListOf()
    var balloonNotesIsFirstCreate = true
    @SuppressLint("StaticFieldLeak")
    lateinit var balloonNotesContainerView: FrameLayout
    @SuppressLint("StaticFieldLeak")
    lateinit var balloonNotesView: BalloonNotesVi

}