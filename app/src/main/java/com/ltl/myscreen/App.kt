package com.ltl.myscreen

import androidx.multidex.MultiDexApplication
import com.facebook.drawee.backends.pipeline.Fresco
import com.ltl.myscreen.utils.FirebaseAnalyticUtils
import com.ltl.myscreen.utils.SharePreferencesManager
import com.sdk.ads.AdsManager

class App : MultiDexApplication() {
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
//        AppPurchase.getInstance().initBilling(this, arrayListOf(), arrayListOf())
        FirebaseAnalyticUtils.init(this)

        AdsManager.getInstance().init(this, BuildConfig.ads_appopen_resume, addDeviceTest())

    }

    private fun addDeviceTest(): ArrayList<String> {
        val listDeviceTest = ArrayList<String>()
        listDeviceTest.add("916F5B638CFDCFE10EA30E146B94880C")
        return listDeviceTest
    }


    private fun getOpenAppAdId(): String {
        return BuildConfig.ads_app_resume
    }

}