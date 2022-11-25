package com.ltl.myscreen

import com.ads.control.admob.Admob
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdConfig
import com.ads.control.application.AdsMultiDexApplication
import com.ads.control.billing.AppPurchase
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
        instance =this
        storageCommon = StorageCommon()
        Fresco.initialize(this)
        SharePreferencesManager.initializeInstance(this)
        AppPurchase.getInstance().setProductId(AppPurchase.PRODUCT_ID_TEST)
        AppPurchase.getInstance().initBilling(this)
        FirebaseAnalyticUtils.init(this)
        aperoAdConfig.listDeviceTest = getListTestDeviceId()
//        aperoAdConfig.idAdResume = getOpenAppAdId()
        aperoAdConfig.setVariant(BuildConfig.build_debug)
        aperoAdConfig.application = this

        AperoAd.getInstance().init(this, aperoAdConfig)
        Admob.getInstance().setOpenActivityAfterShowInterAds(true)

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