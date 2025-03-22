package com.module.language

import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import com.app.language.R
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.module.language.ConfigKey.LIGHT_MODE
import com.sdk.ads.adformat.AdsNative
import com.sdk.ads.model.AdUnitNative


class LanguageSetup(val context: Context) {
    var languageListener: LanguageListener? = null

    val getContent =  (context as AppCompatActivity).registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result  ->
        result?.let {
            if (it.resultCode == RESULT_OK){
                val language = it.data?.getStringExtra("language")
                val isUserSelect = it.data?.getBooleanExtra("isUserSelect",false)!!
                languageListener?.onLanguageSelected(language,isUserSelect)
            }
        }
    }

    companion object {
        var isShowLFOSelect = true
        var isShowNativeLFOSelect = true
        var idNative = ""
        var idNativeSelect : AdUnitNative? = null
        var countLimit = 5
        var languagesLimitItem = mutableListOf<Language>()
        var bgToolbar = R.drawable.shape_bg_toolbar
        var icCheckLanguage = R.drawable.ic_check_language
        var icCheckedLanguage = R.drawable.ic_checked
        var sizeLayoutLoadingAdNative = 300f
        var titleLanguage = "Language App"
        var isShowNative = true
        var isReloadNative = true
        var nativeAdsLanguage = MutableLiveData<NativeAd>()
        internal var nativeAdsLanguageSelect = MutableLiveData<NativeAd>()
        var screenMode = LIGHT_MODE
        var isFromSplash = true
        // code language selected default
        var isCodeSelected = "en"
        //bg layout root activity Language first open
        var backgroundColor = R.color.white
        // gravity title Language
        var isCenterTitle = false
        // color status bar activity
        var statusBarColor: Int? = null

        // color title Language
        var colorTitle: Int = R.color.white

        // set color txtDone
        var colorDone: Int = R.color.white
        var backgroundItem: Int = R.drawable.bg_border_10dp
        private var backgroundItemSelected: Int = R.drawable.bg_radius_16_stroke

        //hide navigation bar
        var isHideNavigationBar = false
        //setup show button back
        var isShowButtonBack = false
        var isShowButtonDone = true
        var iconButtonBack: Int = R.drawable.ic_back

        // config layout dialog confirm change language
        var layoutDialogConfirmChangeLanguage: Int = R.layout.dialog_confirm_change_language
        private var sizeTitleLanguage = 18f

        fun getSizeTitleLanguage(): Float = sizeTitleLanguage

        fun setSizeTitleLanguage(size: Float) {
            sizeTitleLanguage = size
        }

        fun getBackgroundItemSelected(): Int = backgroundItemSelected

        fun setBackgroundItemSelected(@DrawableRes background: Int) {
            backgroundItemSelected = background
        }
    }

    fun startLanguageFirstOpen(languageListener: LanguageListener) {
        this.languageListener = languageListener
        getContent.launch(Intent(context, LanguageActivity::class.java))
    }
}
