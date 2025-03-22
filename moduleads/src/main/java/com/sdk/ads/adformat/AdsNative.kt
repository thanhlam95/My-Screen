package com.sdk.ads.adformat

import com.sdk.ads.R
import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import com.google.android.gms.ads.*
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.sdk.ads.AdsManager
import com.sdk.ads.callback.NativeCallback
import com.sdk.ads.model.AdUnitNative
import com.sdk.billing.BillingManager
import com.sdk.event.EventManager

object AdsNative {
    val TAG = "AdsNative"
    private fun loadAndShowNative(
        context: Context,
        viewLoading: FrameLayout,
        containLayout: FrameLayout,
        id: String,
        layout: Int,
        callback: NativeCallback?
    ) {

        if (BillingManager.getInstance().isPurchased(context)) {
            viewLoading.visibility = View.GONE
            return
        }
        containLayout.visibility = View.GONE
        viewLoading.visibility = View.VISIBLE


        val videoOptions = VideoOptions.Builder()
            .setStartMuted(true)
            .build()

        val adOptions = NativeAdOptions.Builder()
            .setVideoOptions(videoOptions)
            .build()


        val adLoader = AdLoader.Builder(context, id)
            .forNativeAd { nativeAd ->
                nativeAd.setOnPaidEventListener { adValue: AdValue ->
                    EventManager.onTrackRevenueAdImpression(
                        context,
                        adValue,
                        id
                    )
                }
                showAdNative(context, viewLoading, containLayout, nativeAd, layout)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "onAdFailedToLoad: " + error.message)
                    viewLoading.visibility = View.GONE
                    containLayout.visibility = View.GONE
                }


                override fun onAdClicked() {
                    super.onAdClicked()
                    if (callback != null) {
                        callback.onAdClicked()
                        Log.d(TAG, "onAdClicked")
                    }
                }
            })
            .withNativeAdOptions(adOptions)
            .build()

        adLoader.loadAd(AdsManager.getAdRequest())
    }

    fun loadNative(context: Context, id: AdUnitNative, callback: NativeCallback?) {
        loadNative(context,id.idHigh,object : NativeCallback(){
            override fun onNativeLoaded(nativeAd: NativeAd) {
                super.onNativeLoaded(nativeAd)
                callback?.onNativeLoaded(nativeAd)
            }

            override fun onAdLoadFail(error: LoadAdError) {
                super.onAdLoadFail(error)
                loadNative(context,id.idDefault,object : NativeCallback(){
                    override fun onNativeLoaded(nativeAd: NativeAd) {
                        super.onNativeLoaded(nativeAd)
                        callback?.onNativeLoaded(nativeAd)
                    }

                    override fun onAdLoadFail(error: LoadAdError) {
                        super.onAdLoadFail(error)
                        callback?.onAdLoadFail(error)
                    }
                })
            }
        })
    }


    fun loadNative(context: Context, id: String, callback: NativeCallback?) {

        if (BillingManager.getInstance().isPurchased(context)) {
            return
        }
        val videoOptions = VideoOptions.Builder()
            .setStartMuted(true)
            .build()

        val adOptions = NativeAdOptions.Builder()
            .setVideoOptions(videoOptions)
            .build()

        val adLoader = AdLoader.Builder(context, id)
            .forNativeAd { nativeAd ->
                nativeAd.setOnPaidEventListener { adValue: AdValue ->
                    EventManager.onTrackRevenueAdImpression(
                        context,
                        adValue,
                        id
                    )
                }
                callback?.onNativeLoaded(nativeAd)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "onAdFailedToLoad: " + error.message)
                    callback?.onAdLoadFail(error)
                }

                override fun onAdClicked() {
                    super.onAdClicked()
                    callback?.onAdClicked()
                    Log.d(TAG, "onAdClicked")

                }
            })
            .withNativeAdOptions(adOptions)
            .build()

        adLoader.loadAd(AdsManager.getAdRequest())
    }

    fun showAdNative(
        context: Context,
        viewLoading: View,
        containLayout: FrameLayout,
        nativeAd: NativeAd,
        layout: Int
    ) {
        viewLoading.visibility = View.GONE
        containLayout.visibility = View.VISIBLE
        @SuppressLint("InflateParams") val adView = LayoutInflater.from(context)
            .inflate(layout, null) as NativeAdView

        populateNativeAdView(nativeAd, adView)
        containLayout.removeAllViews()
        containLayout.addView(adView)
    }

    fun populateNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
        adView.mediaView = adView.findViewById<MediaView>(R.id.ad_media)
        // Set other ad assets.
        adView.headlineView = adView.findViewById<View>(R.id.ad_headline)
        adView.bodyView = adView.findViewById<View>(R.id.ad_body)
        adView.callToActionView = adView.findViewById<View>(R.id.ad_call_to_action)
        adView.iconView = adView.findViewById<View>(R.id.ad_app_icon)
        adView.priceView = adView.findViewById<View>(R.id.ad_price)
//        adView.starRatingView = adView.findViewById<View>(R.id.ad_stars)
        //        adView.setStoreView(adView.findViewById(R.id.ad_store));
        adView.advertiserView = adView.findViewById<View>(R.id.ad_advertiser)

        // The headline is guaranteed to be in every UnifiedNativeAd.
        try {
            (adView.headlineView as TextView?)!!.text = nativeAd.headline
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            if (nativeAd.body == null) {
                adView.bodyView!!.visibility = View.INVISIBLE
            } else {
                adView.bodyView!!.visibility = View.VISIBLE
                (adView.bodyView as TextView?)!!.text = nativeAd.body
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            if (nativeAd.callToAction == null) {
                adView.callToActionView?.visibility = View.INVISIBLE
            } else {
                adView.callToActionView?.visibility = View.VISIBLE
                (adView.callToActionView as TextView?)!!.text = nativeAd.callToAction
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            if (nativeAd.icon == null) {
                adView.iconView?.visibility = View.GONE
            } else {
                (adView.iconView as ImageView?)!!.setImageDrawable(
                    nativeAd.icon!!.drawable
                )
                adView.iconView!!.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            if (nativeAd.price == null) {
                adView.priceView?.visibility = View.INVISIBLE
            } else {
                adView.priceView?.visibility = View.VISIBLE
                (adView.priceView as TextView?)!!.text = nativeAd.price
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }


        try {
            if (nativeAd.starRating == null) {
                adView.starRatingView?.visibility = View.INVISIBLE
            } else {
                (adView.starRatingView!! as RatingBar).rating = nativeAd.starRating!!.toFloat()
                adView.starRatingView!!.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            if (nativeAd.advertiser == null) {
                adView.advertiserView!!.visibility = View.INVISIBLE
            } else {
                (adView.advertiserView as TextView?)!!.text = nativeAd.advertiser
                adView.advertiserView!!.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        adView.setNativeAd(nativeAd)
    }


}
