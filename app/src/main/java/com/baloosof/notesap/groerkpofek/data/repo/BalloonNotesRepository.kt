package com.baloosof.notesap.groerkpofek.data.repo

import android.util.Log
import com.baloosof.notesap.groerkpofek.domain.model.BalloonNotesEntity
import com.baloosof.notesap.groerkpofek.domain.model.BalloonNotesParam
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication.Companion.BALLOON_NOTES_MAIN_TAG
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface BalloonNotesApi {
    @Headers("Content-Type: application/json")
    @POST("config.php")
    fun balloonNotesGetClient(
        @Body jsonString: JsonObject,
    ): Call<BalloonNotesEntity>
}


private const val BALLOON_NOTES_MAIN = "https://balloonnottes.com/"
class BalloonNotesRepository {

    suspend fun balloonNotesGetClient(
        balloonNotesParam: BalloonNotesParam,
        balloonNotesConversion: MutableMap<String, Any>?
    ): BalloonNotesEntity? {
        val gson = Gson()
        val api = balloonNotesGetApi(BALLOON_NOTES_MAIN, null)

        val balloonNotesJsonObject = gson.toJsonTree(balloonNotesParam).asJsonObject
        balloonNotesConversion?.forEach { (key, value) ->
            val element: JsonElement = gson.toJsonTree(value)
            balloonNotesJsonObject.add(key, element)
        }
        return try {
            val balloonNotesRequest: Call<BalloonNotesEntity> = api.balloonNotesGetClient(
                jsonString = balloonNotesJsonObject,
            )
            val balloonNotesResult = balloonNotesRequest.awaitResponse()
            Log.d(BALLOON_NOTES_MAIN_TAG, "Retrofit: Result code: ${balloonNotesResult.code()}")
            if (balloonNotesResult.code() == 200) {
                Log.d(BALLOON_NOTES_MAIN_TAG, "Retrofit: Get request success")
                Log.d(BALLOON_NOTES_MAIN_TAG, "Retrofit: Code = ${balloonNotesResult.code()}")
                Log.d(BALLOON_NOTES_MAIN_TAG, "Retrofit: ${balloonNotesResult.body()}")
                balloonNotesResult.body()
            } else {
                null
            }
        } catch (e: java.lang.Exception) {
            Log.d(BALLOON_NOTES_MAIN_TAG, "Retrofit: Get request failed")
            Log.d(BALLOON_NOTES_MAIN_TAG, "Retrofit: ${e.message}")
            null
        }
    }


    private fun balloonNotesGetApi(url: String, client: OkHttpClient?) : BalloonNotesApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(client ?: OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create()
    }


}
