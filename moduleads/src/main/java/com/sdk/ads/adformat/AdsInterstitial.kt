package com.sdk.ads.adformat

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdValue
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnPaidEventListener
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.sdk.ads.AdsManager
import com.sdk.ads.callback.InterstitialCallback
import com.sdk.ads.model.AdUnitInterstitial
import com.sdk.ads.model.MyInterstitial
import com.sdk.billing.BillingManager
import com.sdk.event.EventManager

object AdsInterstitial {
    private val TAG = "AdsInterstitial"
    fun getAdInterstitial(context: Context, id: String, interstitialCallback: InterstitialCallback?) {

        if (BillingManager.getInstance().isPurchased(context)) {
            interstitialCallback?.onInterstitialLoad(MyInterstitial())
            return
        }
        InterstitialAd.load(context, id, AdsManager.getAdRequest(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    interstitialCallback?.onInterstitialLoad(MyInterstitial(interstitialAd))
                    interstitialAd.onPaidEventListener = OnPaidEventListener { adValue: AdValue ->
                        Log.d(TAG, "onPaidEventListener :" + adValue.valueMicros)
                        EventManager.onTrackRevenueAdImpression(
                            context,
                            adValue,
                            interstitialAd.adUnitId
                        )

                    }
                    Log.i(TAG, "InterstitialAd onAdLoaded")
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    // Handle the error
                    Log.i(TAG, loadAdError.message)
                    interstitialCallback?.onAdLoadFail(loadAdError)
                }
            })
    }

    fun showAdInterstitial(activity: Activity, mInterstitialAd: MyInterstitial?, callback: InterstitialCallback, isReloadAd: Boolean = false) {
        if (BillingManager.getInstance().isPurchased(activity)) {
            callback.onAdClose()
            return
        }
        if (mInterstitialAd?.interstitialAd == null) {
            callback.onAdClose()
            return
        }

        mInterstitialAd.interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                super.onAdDismissedFullScreenContent()
                callback.onAdClose()
                if (isReloadAd) {
                    getAdInterstitial(activity, mInterstitialAd.interstitialAd!!.adUnitId, object : InterstitialCallback() {
                        override fun onInterstitialLoad(interstitialAd: MyInterstitial) {
                            super.onInterstitialLoad(interstitialAd)
                            Log.d(TAG, "onInterstitial reloaded ")
                            mInterstitialAd.interstitialAd = interstitialAd.interstitialAd
                        }
                    })
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                super.onAdFailedToShowFullScreenContent(adError)
                callback.onAdFailedToShowFullScreenContent(adError)
                Log.e(TAG, "onAdFailedToShowFullScreenContent: ${adError.message}")
                callback.onAdClose()
                mInterstitialAd.ready = false
            }

            override fun onAdShowedFullScreenContent() {
                super.onAdShowedFullScreenContent()
                Log.d(TAG, "onAdShowedFullScreenContent ")
                mInterstitialAd.ready = false
                callback.onAdImpression()
            }

            override fun onAdClicked() {
                super.onAdClicked()
            }

            override fun onAdImpression() {
                super.onAdImpression()
                Log.d(TAG, "onAdImpression ")
                if (callback != null) {
                    callback.onAdImpression()
                }
            }
        }
        mInterstitialAd.interstitialAd?.show(activity)
    }


    fun loadAndShowInterstitial(activity: Activity, id: String, interstitialCallback: InterstitialCallback) {
        getAdInterstitial(activity, id, object : InterstitialCallback() {
            override fun onInterstitialLoad(interstitialAd: MyInterstitial) {
                super.onInterstitialLoad(interstitialAd)
                showAdInterstitial(activity, interstitialAd, interstitialCallback)
            }
        })
    }

    fun loadAndShowInterstitial(activity: Activity, id: AdUnitInterstitial, interstitialCallback: InterstitialCallback) {
        getAdInterstitial(activity, id.idHigh, object : InterstitialCallback() {
            override fun onInterstitialLoad(interstitialAd: MyInterstitial) {
                super.onInterstitialLoad(interstitialAd)
                Log.d(TAG, "onInterstitialLoad: idHigh")
                showAdInterstitial(activity, interstitialAd, interstitialCallback)
            }

            override fun onAdLoadFail(error: LoadAdError) {
                super.onAdLoadFail(error)
                Log.d(TAG, "onAdLoadFail: idHigh")
                getAdInterstitial(activity, id.idDefault, object : InterstitialCallback() {
                    override fun onInterstitialLoad(interstitialAd: MyInterstitial) {
                        super.onInterstitialLoad(interstitialAd)
                        Log.d(TAG, "onInterstitialLoad: idDefault")
                        showAdInterstitial(activity, interstitialAd, interstitialCallback)
                    }

                    override fun onAdLoadFail(error: LoadAdError) {
                        super.onAdLoadFail(error)
                        Log.d(TAG, "onAdLoadFail: idDefault")
                        interstitialCallback.onAdClose()
                    }
                })
            }
        })
    }
}
