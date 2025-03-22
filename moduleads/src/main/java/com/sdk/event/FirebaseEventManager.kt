package com.sdk.event

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics

object FirebaseEventManager {

    const val TAG: String = "FirebaseEventManager"



    fun trackingEvent(context: Context, eventName:String){
        FirebaseAnalytics.getInstance(context).logEvent(eventName,null)
    }
}
