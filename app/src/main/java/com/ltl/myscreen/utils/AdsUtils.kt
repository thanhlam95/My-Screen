package com.ltl.myscreen.utils

import android.app.Activity
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.rewarded.RewardedAd
import com.ltl.myscreen.BuildConfig
import com.sdk.ads.adformat.AdsInterstitial
import com.sdk.ads.adformat.AdsNative
import com.sdk.ads.callback.InterstitialCallback
import com.sdk.ads.callback.NativeCallback
import com.sdk.ads.model.MyInterstitial

class AdsUtils {
    val TAG = "AdsUtils"
    companion object{
        private var instance : AdsUtils? = null
        fun getInstance():AdsUtils{
            if (instance == null){
                instance = AdsUtils()
            }
            return instance!!
        }
    }


    var interCastTv: MyInterstitial = MyInterstitial(null)
    var nativeConfirmSuccess: NativeAd? = null
    var rewardEffect: RewardedAd? = null

    val eventCloseAdSplash = MutableLiveData<Boolean>()




    var nativeOb1: NativeAd? = null
    var nativeOb2: NativeAd? = null
    var nativeOb3: NativeAd? = null

    fun loadInterCastTv(context: AppCompatActivity){
        if (!interCastTv.isReady()){
            AdsInterstitial.getAdInterstitial(context,BuildConfig.ads_inter_cast_tv, object : InterstitialCallback(){
                override fun onInterstitialLoad(interstitialAd: MyInterstitial) {
                    super.onInterstitialLoad(interstitialAd)
                    Log.e(TAG, "loadInterViewFile onInterstitialLoad" )
                    interCastTv = interstitialAd
                }

                override fun onAdLoadFail(error: LoadAdError) {
                    super.onAdLoadFail(error)
                    Log.e(TAG, "loadInterViewFile onAdLoadFail: ${error.message} " )
                }
            })
        }

    }

    fun showInterCastTv(activity: AppCompatActivity, isReload: Boolean = false, callback: (Boolean) -> Unit) {
        if (interCastTv.isReady()) {
            AdsInterstitial.showAdInterstitial(activity, getInstance().interCastTv, object : InterstitialCallback() {
                override fun onAdClose() {
                    callback.invoke(true)
                }
            }, isReload)
        } else {
            callback.invoke(false)
            loadInterCastTv(activity)
        }
    }

    fun loadOnboarding1(activity: Activity, pos: Int, result: (NativeAd) -> Unit) {
        val idAds = if (pos == 0) BuildConfig.ads_native_tutorial else if (pos == 1) BuildConfig.ads_native_tutorial else BuildConfig.ads_native_tutorial
        AdsNative.loadNative(
            activity,
            idAds,
            object : NativeCallback() {
                override fun onNativeLoaded(nativeAd: NativeAd) {
                    super.onNativeLoaded(nativeAd)
                    result.invoke(nativeAd)
                    if (pos == 0)
                        nativeOb1 = nativeAd
                    else if (pos == 1)
                        nativeOb2 = nativeAd
                    else
                        nativeOb3 = nativeAd
                }

                override fun onAdClicked() {
                    super.onAdClicked()
                }
            })
    }
}
