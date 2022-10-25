package com.ltl.myscreen.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApInterstitialAd
import com.ads.control.billing.AppPurchase
import com.ads.control.funtion.PurchaseListener
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityMainBinding
import com.ltl.myscreen.ui.base.BaseActivity

class MainActivity : BaseActivity<ActivityMainBinding>(R.layout.activity_main) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.ctlScreenCast.setOnClickListener {
            AperoAd.getInstance().forceShowInterstitial(
                this,
                App.getInstance().getStorageCommon().interstitialAd,
                object :
                    AperoAdCallback() {
                    override fun onNextAction() {
                        startActivity(Intent(this@MainActivity, ConnectActivity::class.java))
                    }
                }, true
            )
        }

        binding.imgGoogle.setOnClickListener { WebViewActivity.startGoogle(this) }
        binding.imgYoutube.setOnClickListener { WebViewActivity.startYoutube(this) }
        binding.ctlVideoPlayer.setOnClickListener {
            Toast.makeText(
                this,
                "Feature will be in next version",
                Toast.LENGTH_SHORT
            ).show()
            AppPurchase.getInstance().consumePurchase(AppPurchase.PRODUCT_ID_TEST)
//            AppPurchase.getInstance().purchase(this,AppPurchase.PRODUCT_ID_TEST)
        }

        loadAds()

        AppPurchase.getInstance().setPurchaseListener(object : PurchaseListener{
            override fun onProductPurchased(p0: String?, p1: String?) {
                finish()
                startActivity(Intent(this@MainActivity,MainActivity::class.java))
            }

            override fun displayErrorMessage(p0: String?) {

            }

            override fun onUserCancelBilling() {

            }

        })
    }

    private fun loadAds() {
        if (AppPurchase.getInstance().isPurchased){
            binding.includeNative.flShimemr.shimmerContainerNative.stopShimmer()
            binding.includeNative.flShimemr.shimmerContainerNative.visibility =
                View.GONE
            binding.includeNative.frAds.visibility = View.GONE
            return
        }
        App.getInstance().getStorageCommon().nativeMain?.observe(this) {
            if (!AppPurchase.getInstance().isPurchased(this)) {
                if (it != null) {
                    if (it.isLoadFail) {
                        binding.includeNative.flShimemr.shimmerContainerNative.stopShimmer()
                        binding.includeNative.flShimemr.shimmerContainerNative.visibility =
                            View.GONE
                        binding.includeNative.frAds.visibility = View.GONE
                    } else {
                        AperoAd.getInstance()
                            .populateNativeAdView(
                                this,
                                it,
                                binding.includeNative.frAds,
                                binding.includeNative.flShimemr.shimmerContainerNative
                            )

                    }
                }

            }
        }

        if (App.getInstance().getStorageCommon().interstitialAd == null || App.getInstance()
                .getStorageCommon().interstitialAd.isNotReady
        ) {
            AperoAd.getInstance().getInterstitialAds(this, BuildConfig.ads_inter_cast_tv, object :
                AperoAdCallback() {
                override fun onInterstitialLoad(interstitialAd: ApInterstitialAd?) {
                    super.onInterstitialLoad(interstitialAd)
                    App.getInstance().getStorageCommon().interstitialAd = interstitialAd
                }
            })

        }
    }
}