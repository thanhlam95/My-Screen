package com.ltl.myscreen.ui.activity

import android.content.Intent
import android.content.res.Resources
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.util.Log
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApNativeAd
import com.ads.control.ads.wrapper.StatusAd
import com.ads.control.billing.AppPurchase
import com.google.android.gms.ads.LoadAdError
import com.ltl.apero.languageopen.ConfigKey
import com.ltl.apero.languageopen.Language
import com.ltl.apero.languageopen.LanguageFirstOpen
import com.ltl.apero.languageopen.LanguageListener
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.utils.SharePreferenceUtils
import com.ltl.myscreen.utils.Util.Companion.isShowLanguageFirstOpen

class SplashActivity : AppCompatActivity() {

    private var languageFirstOpen: LanguageFirstOpen? = null
    private var isFirstOpen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        if (SharePreferenceUtils.getCountOpenApp() == 0)
            isFirstOpen = true
        SharePreferenceUtils.setCountOpenApp()
        AperoAd.getInstance().loadSplashInterstitialAds(
            this,
            BuildConfig.ads_inter_splash,
            30000,
            3000,
            aperoAdCallback
        )
        loadNativeMain()
        if (isFirstOpen) {
            languageFirstOpen = LanguageFirstOpen(this)
            configLanguageFirstOpen()
            loadLanguageFirstOpenAd()
        }
    }

    private fun loadNativeMain() {
        AperoAd.getInstance().loadNativeAdResultCallback(
            this,
            BuildConfig.ads_native_main,
            R.layout.native_large_admod,
            object :
                AperoAdCallback() {
                override fun onNativeAdLoaded(nativeAd: ApNativeAd) {
                    super.onNativeAdLoaded(nativeAd)
                    App.getInstance().getStorageCommon().nativeMain.value = nativeAd
                }

                override fun onAdFailedToLoad(adError: ApAdError?) {
                    super.onAdFailedToLoad(adError)
                    App.getInstance().getStorageCommon().nativeMain.value =
                        ApNativeAd(StatusAd.AD_LOAD_FAIL)
                }
            })
    }

    private val aperoAdCallback = object : AperoAdCallback() {
        override fun onNextAction() {
            if (isFirstOpen) {
                languageFirstOpen!!.startLanguageFirstOpen(LanguageListener { language, isUserSelect ->
                    Log.i("LanguageResult", "select :$language   isUserSelect:$isUserSelect")
                    SharePreferenceUtils.setLanguage(this@SplashActivity,language)
                    TutorialActivity.start(this@SplashActivity,true)
                    finish()
                })
            } else {
                startMain()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AperoAd.getInstance().onCheckShowSplashWhenFail(this, aperoAdCallback, 1000)
    }

    private fun startMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }


    private fun configLanguageFirstOpen() {
        val list: MutableList<Language> = ArrayList()
        list.add(
            Language(
                "en",
                getString(com.ltl.apero.languageopen.R.string.language_english),
                com.ltl.apero.languageopen.R.drawable.ic_language_en,
                false
            )
        )
        list.add(
            Language(
                "hi",
                getString(com.ltl.apero.languageopen.R.string.language_hindi),
                com.ltl.apero.languageopen.R.drawable.ic_language_hi,
                false
            )
        )
        list.add(
            Language(
                "ja",
                getString(com.ltl.apero.languageopen.R.string.language_japan),
                com.ltl.apero.languageopen.R.drawable.ic_language_ja,
                false
            )
        )
        list.add(
            Language(
                "ko",
                getString(com.ltl.apero.languageopen.R.string.language_korean),
                com.ltl.apero.languageopen.R.drawable.ic_language_ko,
                false
            )
        )
        list.add(
            Language(
                "fr",
                getString(com.ltl.apero.languageopen.R.string.language_french),
                com.ltl.apero.languageopen.R.drawable.ic_language_fr,
                false
            )
        )
        list.add(
            Language(
                "nl",
                getString(com.ltl.apero.languageopen.R.string.language_nederlands),
                com.ltl.apero.languageopen.R.drawable.ic_language_nl,
                false
            )
        )
        list.add(
            Language(
                "pt",
                getString(com.ltl.apero.languageopen.R.string.language_portuguese),
                com.ltl.apero.languageopen.R.drawable.ic_language_pt,
                false
            )
        )
        list.add(
            Language(
                "es",
                getString(com.ltl.apero.languageopen.R.string.language_spanish),
                com.ltl.apero.languageopen.R.drawable.ic_language_es,
                false
            )
        )
        list.add(
            Language(
                "zh",
                getString(com.ltl.apero.languageopen.R.string.language_china),
                com.ltl.apero.languageopen.R.drawable.ic_language_cn,
                false
            )
        )
        list.add(
            Language(
                "ms",
                getString(com.ltl.apero.languageopen.R.string.language_malaysia),
                com.ltl.apero.languageopen.R.drawable.ic_language_ma,
                false
            )
        )
        list.add(
            Language(
                "fil",
                getString(com.ltl.apero.languageopen.R.string.language_filipina),
                com.ltl.apero.languageopen.R.drawable.ic_language_phi,
                false
            )
        )
        list.add(
            Language(
                "it",
                getString(com.ltl.apero.languageopen.R.string.language_italia),
                com.ltl.apero.languageopen.R.drawable.ic_language_ita,
                false
            )
        )
        list.add(
            Language(
                "ru",
                getString(com.ltl.apero.languageopen.R.string.language_rusian),
                com.ltl.apero.languageopen.R.drawable.ic_language_ru,
                false
            )
        )
        list.add(
            Language(
                "id",
                getString(com.ltl.apero.languageopen.R.string.language_indo),
                com.ltl.apero.languageopen.R.drawable.ic_language_indo,
                false
            )
        )
        LanguageFirstOpen.colorDone = R.color.white
        LanguageFirstOpen.screenMode = ConfigKey.LIGHT_MODE
        LanguageFirstOpen.languagesLimitItem = list
        LanguageFirstOpen.sizeLayoutLoadingAdNative = 300f
        LanguageFirstOpen.icCheckedLanguage = com.ltl.apero.languageopen.R.drawable.ic_checked
        LanguageFirstOpen.bgToolbar = com.ltl.apero.languageopen.R.drawable.shape_bg_toolbar
        LanguageFirstOpen.titleLanguage = getString(R.string.language)


    }

    private fun loadLanguageFirstOpenAd() {

        AperoAd.getInstance()
            .loadNativeAdResultCallback(
                this,
                BuildConfig.ads_native_Language,
                com.ltl.apero.languageopen.R.layout.view_native_ads_language_first,
                object : AperoAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: ApNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        LanguageFirstOpen.nativeAdsLanguage.postValue(nativeAd)
                    }

                    override fun onAdFailedToLoad(adError: ApAdError?) {
                        super.onAdFailedToLoad(adError)
                        LanguageFirstOpen.nativeAdsLanguage.postValue(ApNativeAd(StatusAd.AD_LOAD_FAIL))
                    }
                })
    }
}