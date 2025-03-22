package com.ads.control.helper.adnative.callback

import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApInterstitialAd
import com.ads.control.ads.wrapper.ApNativeAd
import com.ads.control.ads.wrapper.ApRewardItem
import com.google.android.gms.ads.appopen.AppOpenAd
import java.util.concurrent.CopyOnWriteArrayList

/**
 *Created by KO Huyn on 11/26/2023
 */
internal class NativeAdCallback {
    private val listAdCallback: CopyOnWriteArrayList<AperoAdCallback> = CopyOnWriteArrayList()

    fun registerAdListener(adCallback: AperoAdCallback) {
        this.listAdCallback.add(adCallback)
    }

    fun unregisterAdListener(adCallback: AperoAdCallback) {
        this.listAdCallback.remove(adCallback)
    }

    fun unregisterAllAdListener() {
        this.listAdCallback.clear()
    }

    private fun invokeAdListener(action: (adCallback: AperoAdCallback) -> Unit) {
        listAdCallback.forEach(action)
    }

    fun invokeListenerAdCallback(): AperoAdCallback {
        return object : AperoAdCallback() {
            override fun onNextAction() {
                super.onNextAction()
                invokeAdListener { it.onNextAction() }
            }

            override fun onAdClosed() {
                super.onAdClosed()
                invokeAdListener { it.onAdClosed() }
            }

            override fun onAdFailedToLoad(adError: ApAdError?) {
                super.onAdFailedToLoad(adError)
                invokeAdListener { it.onAdFailedToLoad(adError) }
            }

            override fun onAdFailedToShow(adError: ApAdError?) {
                super.onAdFailedToShow(adError)
                invokeAdListener { it.onAdFailedToShow(adError) }
            }

            override fun onAdLeftApplication() {
                super.onAdLeftApplication()
                invokeAdListener { it.onAdLeftApplication() }
            }

            override fun onAdLoaded() {
                super.onAdLoaded()
                invokeAdListener { it.onAdLoaded() }
            }

            override fun onAdSplashReady() {
                super.onAdSplashReady()
                invokeAdListener { it.onAdSplashReady() }
            }

            override fun onInterstitialLoad(interstitialAd: ApInterstitialAd?) {
                super.onInterstitialLoad(interstitialAd)
                invokeAdListener { it.onInterstitialLoad(interstitialAd) }
            }

            override fun onAdClicked() {
                super.onAdClicked()
                invokeAdListener { it.onAdClicked() }
            }

            override fun onAdImpression() {
                super.onAdImpression()
                invokeAdListener { it.onAdImpression() }
            }

            override fun onNativeAdLoaded(nativeAd: ApNativeAd) {
                super.onNativeAdLoaded(nativeAd)
                invokeAdListener { it.onNativeAdLoaded(nativeAd) }
            }

            override fun onUserEarnedReward(rewardItem: ApRewardItem) {
                super.onUserEarnedReward(rewardItem)
                invokeAdListener { it.onUserEarnedReward(rewardItem) }
            }

            override fun onInterstitialShow() {
                super.onInterstitialShow()
                invokeAdListener { it.onInterstitialShow() }
            }

            override fun onNormalInterSplashLoaded() {
                super.onNormalInterSplashLoaded()
                invokeAdListener { it.onNormalInterSplashLoaded() }
            }

            override fun onInterPriorityLoaded(interstitialAd: ApInterstitialAd?) {
                super.onInterPriorityLoaded(interstitialAd)
                invokeAdListener { it.onInterPriorityLoaded(interstitialAd) }
            }

            override fun onInterPriorityMediumLoaded(interstitialAd: ApInterstitialAd?) {
                super.onInterPriorityMediumLoaded(interstitialAd)
                invokeAdListener { it.onInterPriorityMediumLoaded(interstitialAd) }
            }

            override fun onAdSplashPriorityReady() {
                super.onAdSplashPriorityReady()
                invokeAdListener { it.onAdSplashPriorityReady() }
            }

            override fun onAdSplashPriorityMediumReady() {
                super.onAdSplashPriorityMediumReady()
                invokeAdListener { it.onAdSplashPriorityMediumReady() }
            }

            override fun onAdPriorityFailedToLoad(adError: ApAdError?) {
                super.onAdPriorityFailedToLoad(adError)
                invokeAdListener { it.onAdPriorityFailedToLoad(adError) }
            }

            override fun onAdPriorityMediumFailedToLoad(adError: ApAdError?) {
                super.onAdPriorityMediumFailedToLoad(adError)
                invokeAdListener { it.onAdPriorityMediumFailedToLoad(adError) }
            }

            override fun onAdPriorityFailedToShow(adError: ApAdError?) {
                super.onAdPriorityFailedToShow(adError)
                invokeAdListener { it.onAdPriorityFailedToShow(adError) }
            }

            override fun onAdPriorityMediumFailedToShow(adError: ApAdError?) {
                super.onAdPriorityMediumFailedToShow(adError)
                invokeAdListener { it.onAdPriorityMediumFailedToShow(adError) }
            }

            override fun onAppOpenAdHighLoad(appOpenAd: AppOpenAd?) {
                super.onAppOpenAdHighLoad(appOpenAd)
                invokeAdListener { it.onAppOpenAdHighLoad(appOpenAd) }
            }

            override fun onAppOpenAdMediumLoad(appOpenAd: AppOpenAd?) {
                super.onAppOpenAdMediumLoad(appOpenAd)
                invokeAdListener { it.onAppOpenAdMediumLoad(appOpenAd) }
            }
        }
    }
}