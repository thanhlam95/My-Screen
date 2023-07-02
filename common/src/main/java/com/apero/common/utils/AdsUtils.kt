package com.apero.common.utils

import android.app.Activity
import android.content.Context
import androidx.lifecycle.MutableLiveData
import com.ads.control.ads.AperoAd
import com.ads.control.ads.wrapper.ApInterstitialAd
import com.ads.control.ads.wrapper.ApNativeAd
import com.ads.control.ads.wrapper.ApRewardAd
import com.ads.control.ads.wrapper.StatusAd
import com.ads.control.billing.AppPurchase

object AdsUtils {
    var nativeFailToLoad = ApNativeAd(StatusAd.AD_LOAD_FAIL)
    var nativeEdit = MutableLiveData<ApNativeAd>()
    var nativeAudio = MutableLiveData<ApNativeAd>()
    var nativeSelect = MutableLiveData<ApNativeAd>()
    var nativeExporting = MutableLiveData<ApNativeAd>()
    var nativeExportDone = MutableLiveData<ApNativeAd>()

    var interSelect: ApInterstitialAd? = null

    var rewardAdExport: ApRewardAd? = null
    var rewardAdTemplate: ApRewardAd? = null

    fun loadRewardExport(activity: Activity, rewardId: String) {
        if (NetworkUtil.isConnectionAvailable(activity) &&
            RemoteUtils.isShowAdsReward1080P2K &&
            !AppPurchase.getInstance().isPurchased &&
            rewardAdExport == null
        ) {
            rewardAdExport = AperoAd.getInstance().getRewardAd(activity, rewardId)
        }
    }

    fun loadRewardTemplate(activity: Activity, rewardId: String) {
        if (NetworkUtil.isConnectionAvailable(activity) &&
            RemoteUtils.isShowAdsRewardTemplate &&
            !AppPurchase.getInstance().isPurchased &&
            rewardAdTemplate == null
        ) {
            rewardAdTemplate = AperoAd.getInstance().getRewardAd(activity, rewardId)
        }
    }

    fun loadInterSelectAd(context: Context, id: String) {
        if (NetworkUtil.isConnectionAvailable(context)
            && RemoteUtils.isShowAdsInterSelect
            && !AppPurchase.getInstance().isPurchased
            && interSelect == null
        ) {
            interSelect = AperoAd.getInstance().getInterstitialAds(context, id)
        }
    }
}