package com.ltl.myscreen

import android.content.Intent
import com.ads.control.admob.Admob
import com.ads.control.ads.AperoAd
import com.ads.control.application.AdsMultiDexApplication
import com.ads.control.billing.AppPurchase
import com.ads.control.config.AperoAdConfig
import com.casttv.service.DeviceConnectService
import com.connectsdk.discovery.DiscoveryManager
import com.facebook.drawee.backends.pipeline.Fresco
import com.ltl.myscreen.utils.FirebaseAnalyticUtils
import com.ltl.myscreen.utils.SharePreferencesManager

class App : AdsMultiDexApplication() {
    companion object {
        private var instance: App? = null

        fun getInstance(): App {
            return instance!!
        }
    }

    private var storageCommon: StorageCommon? = null

    fun getStorageCommon(): StorageCommon {
        return storageCommon!!
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        storageCommon = StorageCommon()
        Fresco.initialize(this)
        SharePreferencesManager.initializeInstance(this)
        AppPurchase.getInstance().initBilling(this, arrayListOf(), arrayListOf())
        FirebaseAnalyticUtils.init(this)
        DiscoveryManager.init(applicationContext)
        val environment =
            if (BuildConfig.build_debug) AperoAdConfig.ENVIRONMENT_DEVELOP else AperoAdConfig.ENVIRONMENT_PRODUCTION
        aperoAdConfig = AperoAdConfig(this, AperoAdConfig.PROVIDER_ADMOB, environment)

        aperoAdConfig.listDeviceTest = getListTestDeviceId()
        aperoAdConfig.idAdResume = getOpenAppAdId()

        AperoAd.getInstance().init(this, aperoAdConfig)
        Admob.getInstance().setOpenActivityAfterShowInterAds(true)
        AperoAd.getInstance().setCountClickToShowAds(2,2)

        DiscoveryManager.init(applicationContext)
        DiscoveryManager.getInstance().start()
        DeviceConnectService.enqueueWork(this, Intent())
    }


    private fun getListTestDeviceId(): MutableList<String> {
        val listDeviceTest = mutableListOf<String>()
        listDeviceTest.add("41D972D680DC05B456522CEA0CAE96DA")
        return listDeviceTest
    }

    private fun getOpenAppAdId(): String {
        return BuildConfig.ads_app_resume
    }

}