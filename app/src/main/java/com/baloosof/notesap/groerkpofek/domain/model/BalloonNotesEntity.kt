package com.baloosof.notesap.groerkpofek.domain.model

import com.google.gson.annotations.SerializedName


data class BalloonNotesEntity (
    @SerializedName("ok")
    val balloonNotesOk: String,
    @SerializedName("url")
    val balloonNotesUrl: String,
    @SerializedName("expires")
    val balloonNotesExpires: Long,
)