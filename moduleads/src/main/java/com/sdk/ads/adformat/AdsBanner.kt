package com.sdk.ads.adformat

import android.app.Activity
import android.content.res.Resources
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import com.google.android.gms.ads.*
import com.sdk.ads.AdsManager
import com.sdk.ads.callback.BannerCallback
import com.sdk.billing.BillingManager
import com.sdk.event.EventManager

object AdsBanner {
    fun loadBannerAds(
        activity: Activity, id: String,
        adContainer: FrameLayout, viewLoading: FrameLayout,
        callback: BannerCallback?
    ) {

        if (BillingManager.getInstance().isPurchased(activity)) {
            viewLoading.visibility = View.GONE
            return
        }
        viewLoading.visibility = View.VISIBLE
        try {
            val adView = AdView(activity)
            adView.adUnitId = id
            adContainer.addView(adView)
            val adSize: AdSize = getAdSize(activity)
            val adHeight= adSize.height

            viewLoading.layoutParams.height = (adHeight * Resources.getSystem().displayMetrics.density + 0.5f).toInt()
            adView.setAdSize(adSize)
            adView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            adView.adListener = object : AdListener() {
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    adContainer.visibility = View.GONE
                    viewLoading.visibility = View.GONE
                    callback?.onAdLoadFail(loadAdError)
                }

                override fun onAdLoaded() {
                    viewLoading.visibility = View.GONE
                    adContainer.visibility = View.VISIBLE
                    adView.onPaidEventListener = OnPaidEventListener { adValue: AdValue ->
                        EventManager.onTrackRevenueAdImpression(
                            activity,
                            adValue,
                            adView.adUnitId,

                            )
                    }
                    callback?.onBannerLoaded()
                }

                override fun onAdClicked() {
                    super.onAdClicked()

                }

                override fun onAdImpression() {
                    super.onAdImpression()
                    callback?.onAdImpression()
                }
            }
            adView.loadAd(AdsManager.getAdRequest())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadBannerCollapsibleAds(
        activity: Activity, id: String,
        adContainer: FrameLayout, viewLoading: FrameLayout,
        gravity: String,
        callback: BannerCallback?
    ) {

        if (BillingManager.getInstance().isPurchased(activity)) {
            viewLoading.visibility = View.GONE
            return
        }
        viewLoading.visibility = View.VISIBLE
        try {
            val adView = AdView(activity)
            adView.adUnitId = id
            adContainer.addView(adView)
            val adSize: AdSize = getAdSize(activity)
            val adHeight= adSize.height

            viewLoading.layoutParams.height = (adHeight * Resources.getSystem().displayMetrics.density + 0.5f).toInt()
            adView.setAdSize(adSize)
            adView.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            adView.adListener = object : AdListener() {
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    adContainer.visibility = View.GONE
                    viewLoading.visibility = View.GONE
                    callback?.onAdLoadFail(loadAdError)
                }

                override fun onAdLoaded() {
                    viewLoading.visibility = View.GONE
                    adContainer.visibility = View.VISIBLE
                    adView.onPaidEventListener = OnPaidEventListener { adValue: AdValue ->
                        EventManager.onTrackRevenueAdImpression(
                            activity,
                            adValue,
                            adView.adUnitId,

                            )
                    }
                    callback?.onBannerLoaded()
                }

                override fun onAdClicked() {
                    super.onAdClicked()

                }

                override fun onAdImpression() {
                    super.onAdImpression()
                    callback?.onAdImpression()
                }
            }
            adView.loadAd(AdsManager.getAdRequestCollapsibleBanner(gravity))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getAdSize(mActivity: Activity): AdSize {

        // Step 2 - Determine the screen width (less decorations) to use for the ad width.
        val display = mActivity.windowManager.defaultDisplay
        val outMetrics = DisplayMetrics()
        display.getMetrics(outMetrics)
        val widthPixels = outMetrics.widthPixels.toFloat()
        val density = outMetrics.density
        val adWidth = (widthPixels / density).toInt()

        // Step 3 - Get adaptive ad size and return for setting on the ad view.
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(mActivity, adWidth)
    }


    const val COLLAPSIBLE_TOP: String = "top"
    const val COLLAPSIBLE_BOTTOM: String = "bottom"
}
