package com.sdk.consent

import android.app.Activity
import android.os.Handler
import android.util.Log
import com.google.android.ump.*
import com.sdk.event.FirebaseEventManager
import java.util.concurrent.atomic.AtomicBoolean

class ConsentManager {
    val TAG: String = "ConsentManager"
    private lateinit var consentInformation: ConsentInformation
    private val isCallbackUMPSuccess = AtomicBoolean(false)
    private var activity: Activity? = null
    private var runTimeout: Runnable? = null
    private var handler: Handler? = null

    constructor(activity: Activity?) {
        this.activity = activity
    }

    fun startRequestConsentForm(
        isDebugMode: Boolean,
        idDeviceTest: String? = null,
        resultRequest: (() -> Unit)
    ) {
        val builder = ConsentRequestParameters.Builder()
        Log.i(TAG, "startRequestConsentForm")
        runTimeout = Runnable {
            Log.e(TAG, "startRequestConsentForm: timeout")
            FirebaseEventManager.trackingEvent(activity!!, "CMP_timeout")
            resultRequest.invoke()
        }
        handler = Handler(activity!!.mainLooper)
        handler!!.postDelayed(runTimeout!!, 70000)
        if (isDebugMode) {
            val debugSettings = ConsentDebugSettings.Builder(activity)
                .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                .addTestDeviceHashedId(idDeviceTest)
                .build()
            builder.setConsentDebugSettings(debugSettings)
        }
        val params = builder
            .setTagForUnderAgeOfConsent(false)
            .build()
        consentInformation =
            UserMessagingPlatform.getConsentInformation(activity!!.applicationContext)
        consentInformation.requestConsentInfoUpdate(
            activity!!,
            params,
            {
                val isConsentFormAvailable = consentInformation.isConsentFormAvailable
                Log.i(
                    TAG,
                    "RequestConsentForm: isConsentFormAvailable: $isConsentFormAvailable"
                )
                if (isConsentFormAvailable) {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        activity!!
                    ) { loadAndShowError: FormError? ->
                        if (loadAndShowError != null) {
                            Log.i(TAG, "RequestConsentForm: error = null")
                            if (!isCallbackUMPSuccess.getAndSet(true)) {
                                handler?.removeCallbacks(runTimeout!!)
                                resultRequest.invoke()
                            }
                        } else {
                            Log.i(TAG, "RequestConsentForm: error ${loadAndShowError?.getMessage()} ")
                            if (!isCallbackUMPSuccess.getAndSet(true)) {
                                handler?.removeCallbacks(runTimeout!!)
                                resultRequest.invoke()
                            }
                        }
                    }
                } else {
                    if (!isCallbackUMPSuccess.getAndSet(true)) {
                        handler?.removeCallbacks(runTimeout!!)
                        resultRequest.invoke()
                    }
                }
            },
            {
                // Consent gathering failed.
                Log.i(TAG, "RequestConsentForm: requestConsentError")
                if (!isCallbackUMPSuccess.getAndSet(true)) {
                    handler?.removeCallbacks(runTimeout!!)
                    resultRequest.invoke()
                }
            })
        if (consentInformation.canRequestAds()) {
            Log.i(TAG, "RequestConsentForm: canRequestAds")
            if (!isCallbackUMPSuccess.getAndSet(true)) {
                handler?.removeCallbacks(runTimeout!!)
                resultRequest.invoke()
            }
        }
    }
}
