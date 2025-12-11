package com.baloosof.notesap.groerkpofek.domain.model

import com.google.gson.annotations.SerializedName


private const val BALLOON_NOTES_A = "com.baloosof.notsofcluapp"
private const val BALLOON_NOTES_B = "balloonnotes-5b8bb"
data class BalloonNotesParam (
    @SerializedName("af_id")
    val balloonNotesAfId: String,
    @SerializedName("bundle_id")
    val balloonNotesBundleId: String = BALLOON_NOTES_A,
    @SerializedName("os")
    val balloonNotesOs: String = "Android",
    @SerializedName("store_id")
    val balloonNotesStoreId: String = BALLOON_NOTES_A,
    @SerializedName("locale")
    val balloonNotesLocale: String,
    @SerializedName("push_token")
    val balloonNotesPushToken: String,
    @SerializedName("firebase_project_id")
    val balloonNotesFirebaseProjectId: String = BALLOON_NOTES_B,

    )