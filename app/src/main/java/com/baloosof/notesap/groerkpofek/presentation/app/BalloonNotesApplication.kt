package com.baloosof.notesap.groerkpofek.presentation.app

import android.app.Application
import android.util.Log
import android.view.WindowManager
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.appsflyer.deeplink.DeepLink
import com.appsflyer.deeplink.DeepLinkListener
import com.appsflyer.deeplink.DeepLinkResult
import com.baloosof.notesap.di.appModule
import com.baloosof.notesap.groerkpofek.presentation.di.balloonNotesModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query


sealed interface BalloonNotesAppsFlyerState {
    data object BalloonNotesDefault : BalloonNotesAppsFlyerState
    data class BalloonNotesSuccess(val balloonNotesData: MutableMap<String, Any>?) :
        BalloonNotesAppsFlyerState

    data object BalloonNotesError : BalloonNotesAppsFlyerState
}

interface BalloonNotesAppsApi {
    @Headers("Content-Type: application/json")
    @GET(BALLOON_NOTES_LIN)
    fun balloonNotesGetClient(
        @Query("devkey") devkey: String,
        @Query("device_id") deviceId: String,
    ): Call<MutableMap<String, Any>?>
}

private const val BALLOON_NOTES_APP_DEV = "58sCvdw2tXvziByoHaq8Ae"
private const val BALLOON_NOTES_LIN = "com.baloosof.notsofcluapp"

class BalloonNotesApplication : Application() {

    private var balloonNotesIsResumed = false
    private var balloonNotesConversionTimeoutJob: Job? = null
    private var balloonNotesDeepLinkData: MutableMap<String, Any>? = null

    override fun onCreate() {
        super.onCreate()

        val appsflyer = AppsFlyerLib.getInstance()
        balloonNotesSetDebufLogger(appsflyer)
        balloonNotesMinTimeBetween(appsflyer)

        AppsFlyerLib.getInstance().subscribeForDeepLink(object : DeepLinkListener {
            override fun onDeepLinking(p0: DeepLinkResult) {
                when (p0.status) {
                    DeepLinkResult.Status.FOUND -> {
                        balloonNotesExtractDeepMap(p0.deepLink)
                        Log.d(BALLOON_NOTES_MAIN_TAG, "onDeepLinking found: ${p0.deepLink}")

                    }

                    DeepLinkResult.Status.NOT_FOUND -> {
                        Log.d(BALLOON_NOTES_MAIN_TAG, "onDeepLinking not found: ${p0.deepLink}")
                    }

                    DeepLinkResult.Status.ERROR -> {
                        Log.d(BALLOON_NOTES_MAIN_TAG, "onDeepLinking error: ${p0.error}")
                    }
                }
            }

        })


        appsflyer.init(
            BALLOON_NOTES_APP_DEV,
            object : AppsFlyerConversionListener {
                override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
                    balloonNotesConversionTimeoutJob?.cancel()
                    Log.d(BALLOON_NOTES_MAIN_TAG, "onConversionDataSuccess: $p0")

                    val afStatus = p0?.get("af_status")?.toString() ?: "null"
                    if (afStatus == "Organic") {
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                delay(5000)
                                val api = balloonNotesGetApi(
                                    "https://gcdsdk.appsflyer.com/install_data/v4.0/",
                                    null
                                )
                                val response = api.balloonNotesGetClient(
                                    devkey = BALLOON_NOTES_APP_DEV,
                                    deviceId = balloonNotesGetAppsflyerId()
                                ).awaitResponse()

                                val resp = response.body()
                                Log.d(BALLOON_NOTES_MAIN_TAG, "After 5s: $resp")
                                if (resp?.get("af_status") == "Organic" || resp?.get("af_status") == null) {
                                    balloonNotesResume(BalloonNotesAppsFlyerState.BalloonNotesError)
                                } else {
                                    balloonNotesResume(
                                        BalloonNotesAppsFlyerState.BalloonNotesSuccess(resp)
                                    )
                                }
                            } catch (d: Exception) {
                                Log.d(BALLOON_NOTES_MAIN_TAG, "Error: ${d.message}")
                                balloonNotesResume(BalloonNotesAppsFlyerState.BalloonNotesError)
                            }
                        }
                    } else {
                        balloonNotesResume(BalloonNotesAppsFlyerState.BalloonNotesSuccess(p0))
                    }
                }

                override fun onConversionDataFail(p0: String?) {
                    balloonNotesConversionTimeoutJob?.cancel()
                    Log.d(BALLOON_NOTES_MAIN_TAG, "onConversionDataFail: $p0")
                    balloonNotesResume(BalloonNotesAppsFlyerState.BalloonNotesError)
                }

                override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
                    Log.d(BALLOON_NOTES_MAIN_TAG, "onAppOpenAttribution")
                }

                override fun onAttributionFailure(p0: String?) {
                    Log.d(BALLOON_NOTES_MAIN_TAG, "onAttributionFailure: $p0")
                }
            },
            this
        )

        appsflyer.start(this, BALLOON_NOTES_APP_DEV, object :
            AppsFlyerRequestListener {
            override fun onSuccess() {
                Log.d(BALLOON_NOTES_MAIN_TAG, "AppsFlyer started")
            }

            override fun onError(p0: Int, p1: String) {
                Log.d(BALLOON_NOTES_MAIN_TAG, "AppsFlyer start error: $p0 - $p1")
            }
        })
        balloonNotesStartConversionTimeout()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@BalloonNotesApplication)
            modules(
                listOf(
                    balloonNotesModule, appModule
                )
            )
        }
    }

    private fun balloonNotesExtractDeepMap(dl: DeepLink) {
        val map = mutableMapOf<String, Any>()
        dl.deepLinkValue?.let { map["deep_link_value"] = it }
        dl.mediaSource?.let { map["media_source"] = it }
        dl.campaign?.let { map["campaign"] = it }
        dl.campaignId?.let { map["campaign_id"] = it }
        dl.afSub1?.let { map["af_sub1"] = it }
        dl.afSub2?.let { map["af_sub2"] = it }
        dl.afSub3?.let { map["af_sub3"] = it }
        dl.afSub4?.let { map["af_sub4"] = it }
        dl.afSub5?.let { map["af_sub5"] = it }
        dl.matchType?.let { map["match_type"] = it }
        dl.clickHttpReferrer?.let { map["click_http_referrer"] = it }
        dl.getStringValue("timestamp")?.let { map["timestamp"] = it }
        dl.isDeferred?.let { map["is_deferred"] = it }
        for (i in 1..10) {
            val key = "deep_link_sub$i"
            dl.getStringValue(key)?.let {
                if (!map.containsKey(key)) {
                    map[key] = it
                }
            }
        }
        Log.d(BALLOON_NOTES_MAIN_TAG, "Extracted DeepLink data: $map")
        balloonNotesDeepLinkData = map
    }

    private fun balloonNotesStartConversionTimeout() {
        balloonNotesConversionTimeoutJob = CoroutineScope(Dispatchers.Main).launch {
            delay(35000)
            if (!balloonNotesIsResumed) {
                Log.d(BALLOON_NOTES_MAIN_TAG, "TIMEOUT: No conversion data received in 30s")
                balloonNotesResume(BalloonNotesAppsFlyerState.BalloonNotesError)
            }
        }
    }

    private fun balloonNotesResume(state: BalloonNotesAppsFlyerState) {
        balloonNotesConversionTimeoutJob?.cancel()
        if (state is BalloonNotesAppsFlyerState.BalloonNotesSuccess) {
            val convData = state.balloonNotesData ?: mutableMapOf()
            val deepData = balloonNotesDeepLinkData ?: mutableMapOf()
            val merged = mutableMapOf<String, Any>().apply {
                putAll(convData)
                for ((key, value) in deepData) {
                    if (!containsKey(key)) {
                        put(key, value)
                    }
                }
            }
            if (!balloonNotesIsResumed) {
                balloonNotesIsResumed = true
                balloonNotesConversionFlow.value = BalloonNotesAppsFlyerState.BalloonNotesSuccess(merged)
            }
        } else {
            if (!balloonNotesIsResumed) {
                balloonNotesIsResumed = true
                balloonNotesConversionFlow.value = state
            }
        }
    }

    private fun balloonNotesGetAppsflyerId(): String {
        val appsflyrid = AppsFlyerLib.getInstance().getAppsFlyerUID(this) ?: ""
        Log.d(BALLOON_NOTES_MAIN_TAG, "AppsFlyer: AppsFlyer Id = $appsflyrid")
        return appsflyrid
    }

    private fun balloonNotesSetDebufLogger(appsflyer: AppsFlyerLib) {
        appsflyer.setDebugLog(true)
    }

    private fun balloonNotesMinTimeBetween(appsflyer: AppsFlyerLib) {
        appsflyer.setMinTimeBetweenSessions(0)
    }

    private fun balloonNotesGetApi(url: String, client: OkHttpClient?): BalloonNotesAppsApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(client ?: OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create()
    }

    companion object {

        var balloonNotesInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        val balloonNotesConversionFlow: MutableStateFlow<BalloonNotesAppsFlyerState> = MutableStateFlow(
            BalloonNotesAppsFlyerState.BalloonNotesDefault
        )
        var BALLOON_NOTES_FB_LI: String? = null
        const val BALLOON_NOTES_MAIN_TAG = "BalloonNotesMainTag"
    }
}