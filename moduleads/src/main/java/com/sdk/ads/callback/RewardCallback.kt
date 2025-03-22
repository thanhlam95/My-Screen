package com.sdk.ads.callback

import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd

open class RewardCallback : AdsCallback() {

    open fun onAdClose() {}
    open fun onAdShowedFullScreenContent() {}
    open fun onRewardInterstitialLoaded(reward: RewardedInterstitialAd?) {}
    open fun onAdFailedToShowFullScreenContent(adError: AdError) {}
    open fun onUserEarnedReward(rewardItem: RewardItem) {}
    open fun onRewardLoaded(reward: RewardedAd) {}
}
