package com.sdk.ads

import android.app.Application
import android.os.Build
import android.os.Bundle
import android.webkit.WebView
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.*

class AdsManager {
    private var application: Application? = null
    val TAG = "AdsManager"

    companion object {
        @Volatile
        private var instance: AdsManager? = null

        fun getInstance() =
            instance ?: synchronized(this) {
                instance ?: AdsManager().also { instance = it }
            }
        fun getAdRequest(): AdRequest {
            return AdRequest.Builder().build()
        }

        fun getAdRequestCollapsibleBanner(gravity: String): AdRequest {
            val builder = AdRequest.Builder()
            val admobExtras = Bundle()
            admobExtras.putString("collapsible", gravity)
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, admobExtras)
            return builder.build()
        }
    }

    fun init(context: Application,appOpenId:String, testDeviceList: List<String?>?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val processName = Application.getProcessName()
            val packageName = context.packageName
            if (packageName != processName) {
                WebView.setDataDirectorySuffix(processName)
            }
        }
        MobileAds.initialize(context) {

        }
        MobileAds.setRequestConfiguration(RequestConfiguration.Builder().setTestDeviceIds(testDeviceList).build())
        this.application = context
        AppOpenAdManager.getInstance().init(appOpenId,context)
        AppOpenAdManager.getInstance().loadAd(context)
    }





}
