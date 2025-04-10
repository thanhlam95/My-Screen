package com.ltl.myscreen

import android.content.Intent
import androidx.multidex.MultiDexApplication
import com.casttv.service.DeviceConnectService
import com.connectsdk.discovery.DiscoveryManager
import com.facebook.drawee.backends.pipeline.Fresco
import com.ltl.myscreen.utils.FirebaseAnalyticUtils
import com.ltl.myscreen.utils.SharePreferencesManager
import com.sdk.ads.AdsManager
import com.sdk.billing.BillingManager
import com.sdk.billing.PurchaseItem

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
        initBilling()
        AdsManager.getInstance().init(this, BuildConfig.ads_app_resume, addDeviceTest())

        DiscoveryManager.init(applicationContext)

        DiscoveryManager.init(applicationContext)
        DiscoveryManager.getInstance().start()
        DeviceConnectService.enqueueWork(this, Intent())
    }

    private fun initBilling() {
        val listPurchaseItem: MutableList<PurchaseItem> = java.util.ArrayList()
        /*        listPurchaseItem.add(PurchaseItem(ID_IAP_LIFETIME, BillingManager.TYPE_IAP.PURCHASE))
                listPurchaseItem.add(PurchaseItem(ID_SUBS_MONTHLY,"subs-monthly",  BillingManager.TYPE_IAP.SUBSCRIPTION))
                listPurchaseItem.add(PurchaseItem(ID_SUBS_WEEKLY,"subs-weekly",  BillingManager.TYPE_IAP.SUBSCRIPTION))
                listPurchaseItem.add(PurchaseItem(ID_SUBS_MONTHLY_FREE_TRIAL,"subs-monthly-free-trial",  BillingManager.TYPE_IAP.SUBSCRIPTION))
                listPurchaseItem.add(PurchaseItem(ID_SUBS_YEARLY_FREE_TRIAL,"subs-yearly-free-trial",  BillingManager.TYPE_IAP.SUBSCRIPTION))*/

        BillingManager.getInstance().initBilling(this, listPurchaseItem)

    }

    private fun addDeviceTest(): ArrayList<String> {
        val listDeviceTest = ArrayList<String>()
        listDeviceTest.add("916F5B638CFDCFE10EA30E146B94880C")
        return listDeviceTest
    }


}