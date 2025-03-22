package com.ltl.myscreen.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.ltl.myscreen.BuildConfig
import com.sdk.ads.adformat.AdsInterstitial
import com.sdk.ads.adformat.AdsNative
import com.sdk.ads.adformat.AdsReward
import com.sdk.ads.callback.InterstitialCallback
import com.sdk.ads.callback.NativeCallback
import com.sdk.ads.callback.RewardCallback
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


    var interViewFile: MyInterstitial = MyInterstitial(null)
    var nativeConfirmSuccess: NativeAd? = null
    var rewardEffect: RewardedAd? = null

    val eventCloseAdSplash = MutableLiveData<Boolean>()

    fun loadInterViewFile(context: AppCompatActivity){
        if (!interViewFile.isReady()){
           AdsInterstitial.getAdInterstitial(context,BuildConfig.ads_interstitial_select_file, object : InterstitialCallback(){
               override fun onInterstitialLoad(interstitialAd: MyInterstitial) {
                   super.onInterstitialLoad(interstitialAd)
                   Log.e(TAG, "loadInterViewFile onInterstitialLoad" )
                   interViewFile = interstitialAd
               }

               override fun onAdLoadFail(error: LoadAdError) {
                   super.onAdLoadFail(error)
                   Log.e(TAG, "loadInterViewFile onAdLoadFail: ${error.message} " )
               }
            })
        }
    }




    fun loadNativeConfirmSuccess(activity: Activity){
         AdsNative.loadNative(activity, BuildConfig.ads_native_verify, object : NativeCallback(){
             override fun onNativeLoaded(nativeAd: NativeAd) {
                 super.onNativeLoaded(nativeAd)
                 nativeConfirmSuccess = nativeAd
             }
        })
    }

    var nativeOb1: NativeAd? = null
    var nativeOb2: NativeAd? = null
    var nativeOb3: NativeAd? = null


    fun loadOnboarding1(activity: Activity, pos: Int, result: (NativeAd) -> Unit) {
        val idAds = if (pos == 0) BuildConfig.ads_native_ob1 else if (pos == 1) BuildConfig.ads_native_ob2 else BuildConfig.ads_native_ob3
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
