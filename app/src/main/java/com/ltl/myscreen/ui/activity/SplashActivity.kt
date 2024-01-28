package com.ltl.myscreen.ui.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.ads.control.admob.Admob
import com.ads.control.admob.AdsConsentManager
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApNativeAd
import com.ads.control.ads.wrapper.StatusAd
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.formats.NativeAdOptions
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.ltl.apero.languageopen.ConfigKey
import com.ltl.apero.languageopen.Language
import com.ltl.apero.languageopen.LanguageFirstOpen
import com.ltl.apero.languageopen.LanguageListener
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.utils.SharePreferenceUtils


class SplashActivity : AppCompatActivity() {
    val TAG = "SplashActivity"
    private var languageFirstOpen: LanguageFirstOpen? = null
    private var isFirstOpen = false
    private var data: Uri? = null
    private var pathFile: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        if (SharePreferenceUtils.getCountOpenApp() == 0)
            isFirstOpen = true
        SharePreferenceUtils.setCountOpenApp()

        data = intent.data
        if (data != null) {

            getDataIntent()
        }
        checkUMP()
        if (isFirstOpen) {
            languageFirstOpen = LanguageFirstOpen(this)
            configLanguageFirstOpen()
        }

        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result

            Log.d(TAG, "token fcm:$token")
        })
    }


    private fun checkUMP() {
        val adsConsentManager = AdsConsentManager(this)
        adsConsentManager.requestUMP{
            loadAdSplash()
            if (isFirstOpen) {
                loadLanguageFirstOpenAd()
            }
        }

    }

    private fun loadAdSplash(){
        AperoAd.getInstance().loadSplashInterstitialAds(
            this,
            BuildConfig.ads_inter_splash,
            30000,
            3000,
            true,
            aperoAdCallback
        )
    }


    private fun getDataIntent() {
        /*         try {
                    Log.e(TAG, "getDataIntent Authority: " + data!!.authority)
                    if ("application/pdf" == intent.type) {
                        pathFile = data!!.path
                        return
                    }
                    pathFile = RealPathUtil.getPathFromData(this, intent)
                    if (!File(pathFile).exists()) {
                        Log.e("DataPDF", "File not exist :$pathFile")
                        finish()
                        return
                    }
                } catch (exx: Exception) {
                    exx.printStackTrace()
                }*/
    }


    private val aperoAdCallback = object : AperoAdCallback() {
        override fun onNextAction() {
            if (isFirstOpen) {
                loadNativeTutorial()
                languageFirstOpen!!.startLanguageFirstOpen(LanguageListener { language, isUserSelect ->
                    Log.i("LanguageResult", "select :$language   isUserSelect:$isUserSelect")
                    SharePreferenceUtils.setLanguage(this@SplashActivity, language)
                    TutorialActivity.start(this@SplashActivity, true)
                    finish()
                })
            } else {
                startMain()
            }
        }
    }

    private fun loadNativeTutorial() {
        val videoOptions = VideoOptions.Builder()
            .setStartMuted(true)
            .build()
        App.getInstance().getStorageCommon().nativeTutorial.clear()
        val adOptions = NativeAdOptions.Builder()
            .setVideoOptions(videoOptions)
            .build()
       val adLoader = AdLoader.Builder(this, BuildConfig.ads_native_tutorial)
            .forNativeAd { nativeAd ->
                Log.i("TAG", "loadNatives tutorial success :")
                App.getInstance().getStorageCommon().nativeTutorial.add(nativeAd)
            }.withNativeAdOptions(adOptions)
            .build()
        adLoader.loadAds(Admob.getInstance().adRequest, 3)

    }

    override fun onResume() {
        super.onResume()
        AperoAd.getInstance().onCheckShowSplashWhenFail(this, aperoAdCallback, 1000)
    }

    private fun startMain() {
        if (pathFile != null) {
            openPdfIntent(pathFile!!)
            return
        }

        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }


    private fun openPdfIntent(path: String) {
        /*     val file = File(path)
             val intentMain = Intent(this, MainActivity::class.java)
             intentMain.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
             startActivity(intentMain)
             finish()
             if (file.exists()) {
                 var i: Intent? = null
                 Log.e("openPdfIntent", "path:$path")
                 i = if (path.endsWith(".txt")) {
                     Intent(this, ReadAllDocActivity::class.java)
                 } else if (path.endsWith(".ppt") || path.endsWith(".pptx")) {
                     Intent(this, ReadAllDocActivity::class.java)
                 } else if (path.endsWith(".xls") || path.endsWith(".xlsx") || path.endsWith(".xlsm")) {
                     Intent(this, ReadAllDocActivity::class.java)
                 } else if (path.endsWith(".pdf") || intent != null && "application/pdf" == intent.type) {
                     PdfViewActivity.start(this, intent.data!!)
                     finish()
                     return
                 } else if (path.endsWith(".doc") || path.endsWith(".docx")) {
                     Intent(this, ReadAllDocActivity::class.java)
                 } else {
                     Toast.makeText(this, "No support file", Toast.LENGTH_SHORT).show()
                     return
                 }
                 i.putExtra(MainConstant.INTENT_FILED_FILE_URI, data)
                 i.putExtra(MainConstant.INTENT_FILED_FILE_PATH, path)
                 i.putExtra(MainConstant.INTENT_FILED_FILE_NAME, file.name)
                 startActivity(i)
             } else {
                 if (intent != null && "application/pdf" == intent.type) {
                     Log.e("openPdfIntent", "uri:" + intent.data)
                     PdfViewActivity.start(this, intent.data!!)
                     finish()
                     return
                 } else Toast.makeText(this, "File not exist", Toast.LENGTH_SHORT).show()
             }
             finish()*/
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
                R.layout.custom_view_native_language,
                object : AperoAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: ApNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        Log.d(TAG, "loadLanguageFirstOpenAd onNativeAdLoaded: ")
                        LanguageFirstOpen.nativeAdsLanguage.postValue(nativeAd)
                    }

                    override fun onAdFailedToLoad(adError: ApAdError?) {
                        super.onAdFailedToLoad(adError)
                        LanguageFirstOpen.nativeAdsLanguage.postValue(ApNativeAd(StatusAd.AD_LOAD_FAIL))
                    }

                    override fun onAdClicked() {
                        super.onAdClicked()
                        Log.d(TAG, "loadLanguageFirstOpenAd onNativeAdLoaded: ")
                        loadLanguageFirstOpenAd()
                    }
                })
    }
}