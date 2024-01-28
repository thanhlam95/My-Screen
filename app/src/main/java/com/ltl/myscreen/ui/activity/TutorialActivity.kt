package com.ltl.myscreen.ui.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.viewpager.widget.ViewPager
import com.ads.control.admob.Admob
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApInterstitialAd
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.formats.NativeAdOptions
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityTutorialBinding
import com.ltl.myscreen.ui.adapter.PaperAdapter
import com.ltl.myscreen.ui.base.BaseActivity
import com.ltl.myscreen.ui.fragment.TutorialFragment
import com.ltl.myscreen.utils.FirebaseAnalyticUtils
import com.ltl.myscreen.utils.Util

class TutorialActivity : BaseActivity<ActivityTutorialBinding>(R.layout.activity_tutorial) {

    lateinit var fragment1: TutorialFragment
    lateinit var fragment2: TutorialFragment
    lateinit var fragment3: TutorialFragment
    var pagerAdapter: PaperAdapter? = null
    var pos = 0
    var firstStart = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firstStart = intent.getBooleanExtra("firstStart", false)
        fragment1 = TutorialFragment.newInstance(1)
        fragment2 = TutorialFragment.newInstance(2)
        fragment3 = TutorialFragment.newInstance(3)

        binding.ivBack.setOnClickListener {
            handleBack()
        }
        pagerAdapter = PaperAdapter(supportFragmentManager)
        pagerAdapter!!.addTab(fragment1, "")
        pagerAdapter!!.addTab(fragment2, "")
        pagerAdapter!!.addTab(fragment3, "")
        binding.vpTutorial.adapter = pagerAdapter
        binding.vpTutorial.offscreenPageLimit = 3
        binding.circleIndicator.setViewPager(binding.vpTutorial)
        binding.vpTutorial.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {

            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {

            }

            override fun onPageSelected(position: Int) {
                pos = position

                when (position) {
                    0 -> {
//                        binding.imgBack.visibility = View.GONE
                    }
                    1 -> {
//                        binding.imgBack.visibility = View.VISIBLE
//                        binding.imgNext.visibility = View.VISIBLE
                    }
                    else -> {
//                        binding.imgNext.visibility = View.GONE
                    }
                }
            }
        })

        binding.imgNext.setOnClickListener {
//            Log.e("btnNextTutorial", "" + pos + "/" + Admod.getInstance().interstialIsLoaded())
            binding.vpTutorial.currentItem = pos + 1
        }
        binding.imgBack.setOnClickListener {
//            Log.e("btnNextTutorial", "" + pos + "/" + Admod.getInstance().interstialIsLoaded())
            if (pos > 0)
                binding.vpTutorial.currentItem = pos - 1
        }

        binding.imgSelectTv.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("select_tv")
            handleBack()
//            AperoAd.getInstance().forceShowInterstitial(
//                this,
//                App.getInstance().getStorageCommon().interstitialAdCastTv,
//                object :
//                    AperoAdCallback() {
//                    override fun onNextAction() {
//
//                    }
//                }, true
//            )
        }
        if (firstStart){
            App.getInstance().getStorageCommon().nativeTutorial.forEachIndexed { index, nativeAd ->
                if (index == 0)
                    fragment1.onNativeAdLoaded(nativeAd)
                else if (index==1)
                    fragment2.onNativeAdLoaded(nativeAd)
                else
                fragment3.onNativeAdLoaded(nativeAd)
             }
        } else {
            loadNatives()
        }
        loadInterCastTv()
    }

    fun actionNext(){
        binding.vpTutorial.currentItem = pos + 1
    }

    fun actionStart(){
        FirebaseAnalyticUtils.logTrackingEventName("select_tv")
        handleBack()
    }

    private fun loadInterCastTv(){
        if (App.getInstance().getStorageCommon().interstitialAdCastTv == null || App.getInstance()
                .getStorageCommon().interstitialAdCastTv.isNotReady
        ) {
            AperoAd.getInstance().getInterstitialAds(this, BuildConfig.ads_inter_cast_tv, object :
                AperoAdCallback() {
                override fun onInterstitialLoad(interstitialAd: ApInterstitialAd?) {
                    super.onInterstitialLoad(interstitialAd)
                    App.getInstance().getStorageCommon().interstitialAdCastTv = interstitialAd
                }

                override fun onAdFailedToLoad(adError: ApAdError?) {
                    super.onAdFailedToLoad(adError)
                    Log.e("TAG", "onAdFailedToLoad: ads_inter_cast_tv_medium", )
                }
            })

        }
    }
    var adLoader: AdLoader? = null
    var countLoading = 0
    private fun loadNatives() {
        val videoOptions = VideoOptions.Builder()
            .setStartMuted(true)
            .build()

        val adOptions = NativeAdOptions.Builder()
            .setVideoOptions(videoOptions)
            .build()
        adLoader = AdLoader.Builder(this, BuildConfig.ads_native_tutorial)
            .forNativeAd { nativeAd ->
                Log.i("TAG", "loadNatives tutorial success : $countLoading")
                when (countLoading) {
                    0 -> fragment1.onNativeAdLoaded(nativeAd)
                    1 -> fragment2.onNativeAdLoaded(nativeAd)
                    2 -> fragment3.onNativeAdLoaded(nativeAd)
                }
                if (adLoader!!.isLoading)
                    countLoading++
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    when (countLoading) {
                        0 -> {
                            fragment1.onNativeAdFailed()
                            fragment2.onNativeAdFailed()
                            fragment3.onNativeAdFailed()
                        }
                        1 -> {
                            fragment2.onNativeAdFailed()
                            fragment3.onNativeAdFailed()
                        }
                        2 -> fragment3.onNativeAdFailed()
                    }
                    Log.e("loadNatives", "onAdFailedToLoad: $countLoading  msg: " + error.message)
                }

                override fun onAdClicked() {
                    super.onAdClicked()

                }
            })
            .withNativeAdOptions(adOptions)
            .build()
        adLoader!!.loadAds(Admob.getInstance().adRequest, 3)

    }

    override fun onBackPressed() {
        handleBack()
    }

    private fun handleBack(){
        if (firstStart) {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra(Util.KEY_SHOULD_SHOW_ON_BOARDING, true)
            startActivity(intent)
            finish()
        } else {
            super.onBackPressed()
        }
    }

    companion object {
        fun start(context: Context, firstStart: Boolean) {
            val intent = Intent(context, TutorialActivity::class.java)
            intent.putExtra("firstStart", firstStart)
            context.startActivity(intent)
        }
    }
}