package com.ltl.myscreen.ui.activity

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApNativeAd
import com.ads.control.ads.wrapper.StatusAd
import com.google.android.gms.ads.LoadAdError
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        AperoAd.getInstance().loadSplashInterstitialAds(this,BuildConfig.ads_inter_splash,30000,3000,aperoAdCallback)
        loadNativeMain()
    }

    private fun loadNativeMain() {
        AperoAd.getInstance().loadNativeAdResultCallback(this,BuildConfig.ads_native_main,R.layout.native_large_admod,object :
            AperoAdCallback() {
            override fun onNativeAdLoaded(nativeAd: ApNativeAd) {
                super.onNativeAdLoaded(nativeAd)
                App.getInstance().getStorageCommon().nativeMain.value = nativeAd
            }

            override fun onAdFailedToLoad(adError: ApAdError?) {
                super.onAdFailedToLoad(adError)
                App.getInstance().getStorageCommon().nativeMain.value = ApNativeAd(StatusAd.AD_LOAD_FAIL)
            }
        })
    }

    private val aperoAdCallback = object : AperoAdCallback() {
        override fun onNextAction() {
            startMain()
        }
    }

    override fun onResume() {
        super.onResume()
        AperoAd.getInstance().onCheckShowSplashWhenFail(this,aperoAdCallback,1000)
    }

    private fun startMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}