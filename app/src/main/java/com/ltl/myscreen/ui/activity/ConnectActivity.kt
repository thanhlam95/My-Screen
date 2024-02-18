package com.ltl.myscreen.ui.activity

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.wifi.WifiManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast
import com.ads.control.admob.Admob
import com.ads.control.admob.AppOpenManager
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApNativeAd
import com.ads.control.billing.AppPurchase
import com.ads.control.funtion.AdCallback
import com.ads.control.util.AppConstant
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.DeviceSpecs
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityConnectBinding
import com.ltl.myscreen.ui.base.BaseActivity
import com.ltl.myscreen.utils.DeviceDetectUtil
import com.ltl.myscreen.utils.Constant

class ConnectActivity : BaseActivity<ActivityConnectBinding>(R.layout.activity_connect) {
    private val TAG = "ConnectActivity"
    private val ACTION_WIFI_DISPLAY_SETTINGS = "android.settings.WIFI_DISPLAY_SETTINGS"
    var wifi: WifiManager? = null
    private var app_preferences: SharedPreferences? = null
    var device: DeviceSpecs? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadBannerRecord()
        binding.ivBack.setOnClickListener { finish() }
        binding.ivHelp.setOnClickListener {
            loadBannerRecord()
            startActivity(
                Intent(
                    this,
                    TutorialActivity::class.java
                )
            )
        }
        binding.tvConnect.setOnClickListener {
            loadBannerRecord()
            enablingWiFiDisplay()
        }
        binding.tvConnect.text = getString(R.string.screen_cast_title)
        wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        binding.tvConnect.isEnabled = false
        binding.llInfoWifi.postDelayed({
            if (wifi!!.isWifiEnabled) {
                binding.ivWifiConnected.setImageResource(R.drawable.wifi_connected)
                binding.tvWifiName.text = wifi!!.connectionInfo.ssid
            } else {
                binding.ivWifiConnected.setImageResource(R.drawable.wifi_disconnected)
            }
            binding.loadingWifi.visibility = View.GONE
            binding.tvWifiConnect.visibility = View.VISIBLE
            binding.tvWifiName.visibility = View.VISIBLE
            binding.tvConnect.isEnabled = true
        },1500)

        device = DeviceSpecs()
    }

    private fun loadNativeAds() {
/*
        if (AppPurchase.getInstance().isPurchased) {
            binding.includeNative.shimmerContainerNative.stopShimmer()
            binding.includeNative.shimmerContainerNative.visibility =
                View.GONE
            binding.flAdplaceholder.visibility = View.GONE
            return
        }

        AperoAd.getInstance().loadNativeAdResultCallback(
            this,
            BuildConfig.ads_native_cast_tv,
            R.layout.native_large_admod,
            object :
                AperoAdCallback() {
                override fun onNativeAdLoaded(nativeAd: ApNativeAd) {
                    super.onNativeAdLoaded(nativeAd)
                    Log.e(TAG, "loadNativeAds: onNativeAdLoaded")

                    AperoAd.getInstance()
                        .populateNativeAdView(
                            this@ConnectActivity,
                            nativeAd,
                            binding.flAdplaceholder,
                            binding.includeNative.shimmerContainerNative
                        )

                }

                override fun onAdFailedToLoad(adError: ApAdError?) {
                    super.onAdFailedToLoad(adError)
                    Log.e(TAG, "loadNativeAds: onAdFailedToLoad ${adError?.message}")
                }
                override fun onAdClicked() {
                    super.onAdClicked()
                    Log.d(
                        TAG,
                        "loadNativeAds onAdClicked: "
                    )
                    loadNativeAds()
                }
            })
*/

    }


    private fun loadBannerRecord(){
        Admob.getInstance().loadCollapsibleBanner(
            this,
            BuildConfig.ads_banner_collap_connect,
            AppConstant.CollapsibleGravity.BOTTOM,
            object : AdCallback() {
                override fun onAdClicked() {
                    super.onAdClicked()
                }

                override fun onAdLoaded() {
                    super.onAdLoaded()
                }
            }
        )
    }

    private fun enablingWiFiDisplay() {
//        AppOpenManager.getInstance().disableAdResumeByClickAction()
        if (wifi!!.isWifiEnabled) {
            wifiDisplay()
            return
        }
        wifi!!.isWifiEnabled = true
        wifiDisplay()
    }

    private fun wifiDisplay() {
        try {
            if (DeviceDetectUtil.isMiUi()) {
                val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
            } else {
                val intent = Intent(Constant.CAST_SETTING)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
            }
        } catch (e: ActivityNotFoundException) {
            e.printStackTrace()
            try {
                startActivity(packageManager.getLaunchIntentForPackage(Constant.PACKAGE_MANAGER_SAMSUNG_WFD))
            } catch (e2: Exception) {
                try {
                    startActivity(Intent(ACTION_WIFI_DISPLAY_SETTINGS))
                } catch (e3: Exception) {
                    Toast.makeText(applicationContext, "Device not supported", Toast.LENGTH_LONG)
                        .show()
                }
            }
        }
    }

}