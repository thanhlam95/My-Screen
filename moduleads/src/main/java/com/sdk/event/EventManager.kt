package com.sdk.event

import android.content.Context
import com.google.android.gms.ads.AdValue

class EventManager {
    companion object {
        fun onTrackRevenuePurchase(toFloat: Float, currency: String, idPurchaseCurrent: String, typeIap: Int) {

        }

        fun onTrackRevenueAdImpression(context: Context, adValue: AdValue, adUnitId: String) {

        }
    }
}
