package com.sdk.ads.adformat

import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.*
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.sdk.ads.AdsManager.Companion.getAdRequest
import com.sdk.ads.callback.RewardCallback
import com.sdk.billing.BillingManager
import com.sdk.event.EventManager

object AdsReward {
    private val TAG = "AdsInterstitial"
    fun loadRewardInterstitial(context: Context, id: String, rewardCallback: RewardCallback?) {

        if (BillingManager.getInstance().isPurchased(context)) {
            return
        }
        RewardedInterstitialAd.load(context, id, getAdRequest(), object : RewardedInterstitialAdLoadCallback() {
            override fun onAdLoaded(rewardedAd: RewardedInterstitialAd) {
                rewardCallback?.onRewardInterstitialLoaded(rewardedAd)
                rewardedAd.onPaidEventListener = OnPaidEventListener { adValue: AdValue ->

                }
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                rewardCallback?.onAdLoadFail(loadAdError)
                Log.e(TAG, "RewardInterstitial onAdFailedToLoad: " + loadAdError.message)
            }
        })
    }

    fun showRewardInterstitial(activity: AppCompatActivity, reward: RewardedInterstitialAd?, callback: RewardCallback, isReloadAd: Boolean = false) {
        if (BillingManager.getInstance().isPurchased(activity)) {
            callback.onAdClose()
            return
        }
        if (reward == null) {
            callback.onAdClose()
            return
        }
        reward.show(activity, OnUserEarnedRewardListener { rewardItem ->
            callback.onUserEarnedReward(rewardItem)
        })
    }


    fun loadAndShowRewardInterstitial(activity: AppCompatActivity, id: String, interstitialCallback: RewardCallback) {
        loadRewardInterstitial(activity, id, object : RewardCallback() {
            override fun onRewardInterstitialLoaded(reward: RewardedInterstitialAd?) {
                super.onRewardInterstitialLoaded(reward)
                showRewardInterstitial(activity,reward,interstitialCallback)
            }
        })
    }

    fun loadReward(context: Context, id: String, rewardCallback: RewardCallback?) {

        if (BillingManager.getInstance().isPurchased(context)) {
            return
        }
        RewardedAd.load(context, id, getAdRequest(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(rewardedAd: RewardedAd) {
                rewardCallback?.onRewardLoaded(rewardedAd)
                rewardedAd.onPaidEventListener = OnPaidEventListener { adValue: AdValue ->
                    Log.d(TAG, "OnPaidEvent Reward:" + adValue.valueMicros)
                    EventManager.onTrackRevenueAdImpression(
                        context,
                        adValue,
                        rewardedAd.adUnitId)
                }
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                super.onAdFailedToLoad(loadAdError)
                Log.e(TAG, "RewardedAd onAdFailedToLoad: " + loadAdError.message)
            }
        })
    }

    fun showReward(activity: AppCompatActivity, reward: RewardedAd?, callback: RewardCallback ) {
        if (BillingManager.getInstance().isPurchased(activity)) {
            callback.onAdClose()
            return
        }
        if (reward == null) {
            callback.onAdClose()
            return
        }
        reward.show(activity, OnUserEarnedRewardListener { rewardItem ->
            callback.onUserEarnedReward(rewardItem)
        })
    }


    fun loadAndShowReward(activity: AppCompatActivity, id: String, interstitialCallback: RewardCallback) {
        loadReward(activity, id, object : RewardCallback() {
            override fun onRewardInterstitialLoaded(reward: RewardedInterstitialAd?) {
                super.onRewardInterstitialLoaded(reward)
                showRewardInterstitial(activity,reward,interstitialCallback)
            }
        })
    }
}
