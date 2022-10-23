package com.ltl.myscreen.utils

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics

object FirebaseAnalyticUtils {
    private var firebaseAnalytics: FirebaseAnalytics? = null

    fun init(context: Context) {
        firebaseAnalytics = FirebaseAnalytics.getInstance(context)
    }

    fun logTrackingSubsciption() {
        if (firebaseAnalytics == null) return
        firebaseAnalytics!!.logEvent(FirebaseAnalytics.Event.ADD_TO_CART, null)
    }

    fun logTrackingPurchased(trigger: String, typeSubscription: String) {
        if (firebaseAnalytics == null) return
        val bundle = Bundle()
        bundle.putString("open_app", Util.getCountOpenApp().toString())
        bundle.putString("open_from", trigger)
        bundle.putString("type_subscription", typeSubscription)
        firebaseAnalytics!!.logEvent("subscription_success", bundle)
    }

    fun logTrackingEventName(event: String ) {
        if (firebaseAnalytics == null) return
        val bundle = Bundle()
        firebaseAnalytics!!.logEvent(event, bundle)
    }
}