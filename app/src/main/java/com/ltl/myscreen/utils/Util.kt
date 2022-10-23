package com.ltl.myscreen.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.firebase.analytics.FirebaseAnalytics
import com.ltl.myscreen.utils.SharePreferencesManager

class Util {


    companion object {
        //rating dialog
        private const val KEY_RATING_SUCCES = "rating_succes"
        private const val KEY_FIRST_USE_TV = "use_tv"
        private const val KEY_COUT_BACK_PRESS = "back_press"
        const val KEY_SHOULD_SHOW_ON_BOARDING = "KEY_SHOULD_SHOW_ON_BOARDING"
        private const val KEY_LAST_OPEN_DAY = "KEY_LAST_OPEN_DAY"
        private const val KEY_COUNT_CAST_ON_DAY = "KEY_COUNT_CAST_ON_DAY"
        private const val KEY_FIRST_OPEN_APP = "KEY_FIRST_OPEN_APP"
        const val KEY_SPLASH_TIMEOUT = "splash_ad_timeout"
        private const val KEY_CURRENT_LANGUAGE = "KEY_CURRENT_LANGUAGE"
        private const val KEY_SHOWN_RATE_ON_DAY = "KEY_SHOWN_RATE_ON_DAY"
        private const val KEY_COUNT_OPEN_APP = "KEY_COUNT_OPEN_APP"
        private const val KEY_IS_SHOW_SUB_CAST_DONE = "KEY_IS_SHOW_SUB_CAST_DONE"
        private const val KEY_IS_SHOW_RATE_CAST_DONE = "KEY_IS_SHOW_RATE_CAST_DONE"
        public const val KEY_REMOTE_SHOW_IAP_CAST_DONE = "show_iap_cast_done"
        public const val KEY_REMOTE_SHOW_IAP_SPLASH = "show_iap_splash"


        const val KEY_REMOTE_SHOW_ad_native_exit_id = "ad_native_exit_id"
        const val KEY_REMOTE_SHOW_ad_inter_tutorial_start_id = "ad_inter_tutorial_start_id"
        const val KEY_REMOTE_SHOW_ad_inline_banner = "ad_inline_banner"
        const val KEY_REMOTE_SHOW_ad_native_id = "ad_native_id"
        const val KEY_REMOTE_SHOW_ad_interstitial_main_id = "ad_interstitial_main_id"
        const val KEY_REMOTE_SHOW_ad_interstitial_splash_id = "ad_interstitial_splash_id"
        const val KEY_REMOTE_SHOW_ad_native_tutorial = "ad_native_tutorial"
        const val KEY_REMOTE_SHOW_ad_inter_tutorial_final_id = "ad_inter_tutorial_final_id"
        const val KEY_REMOTE_SHOW_ad_inter_tutorial_slide2 = "ad_inter_tutorial_slide2"
        const val KEY_REMOTE_SHOW_NATIVE_FIRST_OPEN_LANGUAGE = "ad_native_language_first_open_app"
        const val IS_FIRST_OPEN_APP = "IS_FIRST_OPEN_APP"
        const val IS_SHOW_AD_RESUME = "is_show_ad_resume"
        const val IS_SHOW_LANGUAGE_FIRST_OPEN = "language_first_open"
        const val KEY_REMOTE_UI_ADS = "update_ui_ad"
        const val KEY_UPDATE_SETTING_SCREEN = "update_setting_screen"


        //force update
        const val KEY_UPDATE_APP = "update_app"
        const val KEY_OPTIONAL_UPDATE_TIMES_SHOW = "optional_update_times_show"
        const val OFF_POP_UP_UPDATE = "off_pop_up_update"
        const val DEFAULT_OPTIONAL_UPDATE_TIMES_SHOW = 1

        const val POLICY_URL =
            "https://firebasestorage.googleapis.com/v0/b/screen-mirroring-2.appspot.com/o/Privacy_Policy.html?alt=media&token=1c4cd90e-e7ab-4c3d-b949-9aef5a9fef65"

        fun setIsFirstOpenApp(isShow: Boolean) {
            SharePreferencesManager.getInstance().setValueBool(IS_FIRST_OPEN_APP, isShow)
        }

        fun isFirstOpenApp(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(IS_FIRST_OPEN_APP, true)
        }

        fun setShowAdResume(isShow: Boolean) {
            SharePreferencesManager.getInstance().setValueBool(IS_SHOW_AD_RESUME, isShow)
        }

        fun isShowAdResume(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(IS_SHOW_AD_RESUME, true)
        }


        fun setShowAdNativeLanguageFirstOpen(isShow: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_NATIVE_FIRST_OPEN_LANGUAGE, isShow)
        }

        fun isShowAdNativeLanguageFirstOpen(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_NATIVE_FIRST_OPEN_LANGUAGE, true)
        }

        fun setShowAdNativeExit(check: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_ad_native_exit_id, check)
        }

        fun isShowAdNativeExit(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_native_exit_id, true)
        }

        fun setShowInterTutorialStart(check: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_ad_inter_tutorial_start_id, check)
        }

        fun isShowInterTutorialStart(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_inter_tutorial_start_id, false)
        }

        fun setShowBannerInline(check: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_ad_inline_banner, check)
        }

        fun isShowBannerInline(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_inline_banner, true)
        }

        fun setShowNativeId(check: Boolean) {
            SharePreferencesManager.getInstance().setValueBool(KEY_REMOTE_SHOW_ad_native_id, check)
        }

        fun isShowNativeId(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_native_id, false)
        }

        fun setShowInterMain(check: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_ad_interstitial_main_id, check)
        }

        fun isShowInterMain(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_interstitial_main_id, true)
        }

        fun setShowInterSplash(check: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_ad_interstitial_splash_id, check)
        }

        fun isShowInterSplash(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_interstitial_splash_id, true)
        }

        fun setShowNativeTutorial(check: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_ad_native_tutorial, check)
        }

        fun isShowNativeTutorial(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_native_tutorial, true)
        }

        fun setShowInterTutorialFinal(check: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_ad_inter_tutorial_final_id, check)
        }

        fun isShowInterTutorialFinal(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_inter_tutorial_final_id, true)
        }

        fun setShowInterTutorialSlide2(check: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_REMOTE_SHOW_ad_inter_tutorial_slide2, check)
        }

        fun isShowInterTutorialSlide2(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_REMOTE_SHOW_ad_inter_tutorial_slide2, true)
        }


        fun setShowSubCastDone(check: Boolean) {
            SharePreferencesManager.getInstance().setValueBool(KEY_IS_SHOW_SUB_CAST_DONE, check)
        }

        fun isShowSubCastDone(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_IS_SHOW_SUB_CAST_DONE, true)
        }

        fun setShowRateCastDone(check: Boolean) {
            SharePreferencesManager.getInstance().setValueBool(KEY_IS_SHOW_RATE_CAST_DONE, check)

        }

        fun isShowRateCastDone(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_IS_SHOW_RATE_CAST_DONE, true)

        }

        fun setRatingSuccess(check: Boolean) {
            SharePreferencesManager.getInstance().setValueBool(KEY_RATING_SUCCES, check)

        }

        fun isRatingSuccess(): Boolean {
            return SharePreferencesManager.getInstance().getValueBool(KEY_RATING_SUCCES, false)

        }

        fun setFirstUseTV(check: Boolean) {
            SharePreferencesManager.getInstance().setValueBool(KEY_FIRST_USE_TV, check)

        }

        fun istFirstUseTV(): Boolean {
            return SharePreferencesManager.getInstance().getValueBool(KEY_FIRST_USE_TV, true)

        }

//        fun setShownRateOnDay(isShown : Boolean) {
//            SharePreferencesManager.getInstance().setValueBool(KEY_SHOWN_RATE_ON_DAY, isShown)
//        }
//
//        fun isShownRateOnDay() : Boolean {
//            return SharePreferencesManager.getInstance().getValueBool(KEY_SHOWN_RATE_ON_DAY, false)
//        }

        fun setCoutBackPress(cout: Int) {
            SharePreferencesManager.getInstance().setIntValue(KEY_COUT_BACK_PRESS, cout)

        }

        fun getCoutBackPress(): Int {
            return SharePreferencesManager.getInstance().getIntValue(KEY_COUT_BACK_PRESS, 1)
        }

        fun setShouldShowOnBoarding(shouldShow: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(KEY_SHOULD_SHOW_ON_BOARDING, shouldShow);
        }

        fun getShouldShowOnBoarding(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(KEY_SHOULD_SHOW_ON_BOARDING, true);
        }

        fun getCountOpenApp(): Int {
            return SharePreferencesManager.getInstance().getIntValue(KEY_COUNT_OPEN_APP, 0)
        }

        fun setCountOpenApp(count: Int) {
            SharePreferencesManager.getInstance().setIntValue(KEY_COUNT_OPEN_APP, count)
        }

//        fun setLastOpenDay(date: String) {
//            SharePreferencesManager.getInstance().setValue(KEY_LAST_OPEN_DAY, date)
//        }
//
//        fun getLastOpenDay(): String {
//            return SharePreferencesManager.getInstance().getValue(KEY_LAST_OPEN_DAY, SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
//        }
//
//        fun setCountCastOnDay(count: Int) {
//            SharePreferencesManager.getInstance().setIntValue(KEY_COUNT_CAST_ON_DAY, count)
//        }
//
//        fun getCountCastOnDay(): Int {
//            return SharePreferencesManager.getInstance().getIntValue(KEY_COUNT_CAST_ON_DAY, 0)
//        }

//        fun setFirstOpenApp(isFirst: Boolean) {
//            SharePreferencesManager.getInstance().setValueBool(KEY_FIRST_OPEN_APP, isFirst)
//        }
//
//        fun getFirstOpenApp(): Boolean {
//            return SharePreferencesManager.getInstance().getValueBool(KEY_FIRST_OPEN_APP, true)
//        }

        fun setSplashTimeout(timeout: Int) {
            SharePreferencesManager.getInstance().setIntValue(KEY_SPLASH_TIMEOUT, timeout)
        }

        fun getSplashTimeout(): Int {
            return SharePreferencesManager.getInstance().getIntValue(KEY_SPLASH_TIMEOUT, 30000)
        }

        fun setCurrentLanguage(position: Int) {
            SharePreferencesManager.getInstance().setIntValue(KEY_CURRENT_LANGUAGE, position)
        }

        fun getCurrentLanguage(): Int {
            return SharePreferencesManager.getInstance().getIntValue(KEY_CURRENT_LANGUAGE, -1)
        }

        fun setShowLanguageFirstOpen(shouldShow: Boolean) {
            SharePreferencesManager.getInstance()
                .setValueBool(IS_SHOW_LANGUAGE_FIRST_OPEN, shouldShow);
        }

        fun isShowLanguageFirstOpen(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValueBool(IS_SHOW_LANGUAGE_FIRST_OPEN, true)
        }

        fun setShowAdsNewUI(value: String) {
            SharePreferencesManager.getInstance()
                .setValue(KEY_REMOTE_UI_ADS, value);
        }

        fun isShowAdsNewUI(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValue(KEY_REMOTE_UI_ADS, "ui_ad_new") == "ui_ad_new"
        }

        fun setUpdateSettingScreen(value: String) {
            SharePreferencesManager.getInstance().setValue(KEY_UPDATE_SETTING_SCREEN, value)
        }

        fun isUpdateSettingScreen(): Boolean {
            return SharePreferencesManager.getInstance()
                .getValue(KEY_UPDATE_SETTING_SCREEN, "setting_old") == "setting_new"
        }


        fun shareApp(context: Context) {
            val sendIntent = Intent()
            sendIntent.action = Intent.ACTION_SEND
            val appName = context.packageName
            sendIntent.putExtra(
                Intent.EXTRA_TEXT,
                "${Constant.STORE_APP_DETAILS}$appName"
            )
            sendIntent.type = "text/plain"
            val shareIntent = Intent.createChooser(sendIntent, null)
            context.startActivity(shareIntent)
        }

        fun showPolicy(context: Context) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(POLICY_URL)))
            } catch (ignored: java.lang.Exception) {
            }
        }

        fun reviewApp(context: Context, shouldFinish: Boolean) {
            val manager = ReviewManagerFactory.create(context)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task: com.google.android.play.core.tasks.Task<ReviewInfo?>? ->
                if (task!!.isSuccessful) {
                    // We can get the ReviewInfo object
                    val reviewInfo: ReviewInfo = task.getResult()
                    Log.e("ReviewInfo", "" + reviewInfo.toString())
                    val flow = manager.launchReviewFlow(context as Activity, reviewInfo)
                    flow.addOnCompleteListener { task ->
                        Log.e("ReviewSucces", "" + task.toString())
                        context.runOnUiThread {
                            Toast.makeText(
                                context,
                               "Thank you for rating",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        if (shouldFinish)
                            context.finish()
                    }
                } else {
                    // There was some problem, continue regardless of the result.
                    Log.e("ReviewError", "" + task.exception.toString())
                }
            }
        }

        //force update
        fun setStyleUpdate(value: String) {
            SharePreferencesManager.getInstance().setValue(KEY_UPDATE_APP, value)
        }

        fun getStyleUpdate(): String {
            return SharePreferencesManager.getInstance().getValue(KEY_UPDATE_APP)
        }

        fun setUpdateTime(value: Int) {
            SharePreferencesManager.getInstance()
                .setIntValue(KEY_OPTIONAL_UPDATE_TIMES_SHOW, value)
        }

        fun getUpdateTime(): Int {
            return SharePreferencesManager.getInstance().getIntValue(
                KEY_OPTIONAL_UPDATE_TIMES_SHOW,
                DEFAULT_OPTIONAL_UPDATE_TIMES_SHOW
            )
        }
    }
}