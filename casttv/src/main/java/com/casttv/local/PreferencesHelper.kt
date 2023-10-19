package com.casttv.local

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class PreferenceHelper @Inject constructor(private val sharePref: SharedPreferences) {

    companion object {
        val HIDE_NAVIGATION: String = "hide_navigation"
        const val IS_FIRST_OPEN_APP = "is_first_open_app"
        const val TYPE_REMOTE = "type_remote"
        const val TYPE_ONE_REMOTE = "one_remote"
        const val TYPE_NORMAL_REMOTE = "normal_remote"
        const val CURRENT_LANGUAGE_CODE = "current_language_code"
        const val HAPIC_FEEDBACK = "HAPIC_FEEDBACK"
        const val LIST_SHOW_RATE_EXIT_APP = "list_show_rate_exit_app"
        const val IS_RATED = "is_rated"
        const val COUNT_OPEN_APP = "count_open_app"
        const val REMOTE_BANNER_MAIN = "Banner_Main"
        const val REMOTE_NATIVE_CONNECTING = "Native_Connecting"
        const val REMOTE_NATIVE_LANGUAGE = "Native_Language"
        const val REMOTE_NATIVE_LOADING = "Native_Loading"
        const val REMOTE_NATIVE_SELECT_TYPE_REMOTE = "Native_Select_type_remote"
        const val IS_SHOWED_WAITING_ALLOW_DIALOG = "IS_SHOWED_WAITING_ALLOW_DIALOG"
        const val UI_LANGUAGE_FIRST_OPEN = "ui_language_first_open"
        const val UI_AD_SCAN = "ui_ad_scan"
        const val UI_AD_CONNECT = "ui_ad_connect"
        const val COUNT_CONNECT_SUCCESS = "count_connect_success"
        const val REMOTE_INTER_TUTORIAL = "Inter_Tutorial"
        const val REMOTE_INTER_SKIP = "Inter_Skip"
        const val REMOTE_INTER_REMOTE = "Inter_remote"
        const val REMOTE_INTER_VIDEO_IMAGE = "Inter_media"
        const val REMOTE_BANNER_REMOTE = "banner_remote"
        const val REMOTE_INTER_SCAN = "inter_scanning"
        const val REMOTE_NATIVE_SELECT = "Native_select_remote"
        const val REMOTE_NATIVE_HOME = "Native_home"
        const val IS_FIRST_OPEN_REMOTE = "is_first_open_remote"
        const val IS_DONE_ONBOARDING = "is_done_onboarding"
        const val IS_FIRST_SELECT_MODE_REMOTE = "is_first_select_mode_remote"
        const val REMOTE_INTER_SPLASH_HIGH_FLOOR = "inter_splash_high_floor"
        const val REMOTE_NATIVE_ADS_LOADING = "native_ads_loading"
        const val REMOTE_UI_LANGUAGE_SETTING = "ui_language_setting"

        const val REQUEST_PERMISSION_TIMES = "request_permission_times"

        const val SAMETIME = "sametime"
        const val ALTERNATE = "alternate"
        const val OLD = "old"
        const val NEW = "new"
        const val REMOTE_NATIVE_ON_BOARDING = "native_on_boarding"

        const val REMOTE_KEY_BANNER_SCAN = "banner_scan"

        const val KEY_COUNT_CLICK_MEDIA_CAST = "click_media"

        const val REMOTE_KEY_BANNER_MAIN = "banner_main"
        const val REMOTE_KEY_BANNER_MEDIA = "banner_media"

    }

    private val edit = sharePref.edit()

    fun putLong(key: String, value: Long) {
        edit.putLong(key, value)
        edit.apply()
    }

    fun getLong(key: String, default: Long = 0): Long {
        return sharePref.getLong(key, default)
    }
    fun putInt(key: String, value: Int) {
        edit.putInt(key, value)
        edit.apply()
    }

    fun getInt(key: String, default: Int = 0): Int {
        return sharePref.getInt(key, default)
    }

    fun putString(key: String, value: String) {
        edit.putString(key, value)
        edit.apply()
    }

    fun getString(key: String, default: String = ""): String {
        return sharePref.getString(key, default) ?: default
    }

    fun putBoolean(key: String, value: Boolean) {
        edit.putBoolean(key, value)
        edit.apply()
    }

    fun getBoolean(key: String, default: Boolean): Boolean {
        return sharePref.getBoolean(key, default)
    }

    fun putFloat(key: String, value: Float) {
        edit.putFloat(key, value)
        edit.apply()
    }

    fun getFloat(key: String, default: Float = 0f): Float {
        return sharePref.getFloat(key, default)
    }

    fun setTypeRemote(type: String) {
        putString(TYPE_REMOTE, type)
    }

    fun getTypeRemote(): String {
        return getString(TYPE_REMOTE, TYPE_ONE_REMOTE)
    }

    fun setLanguage(code: String) {
        putString(CURRENT_LANGUAGE_CODE, code)
    }

    fun getLanguage(): String {
        return getString(CURRENT_LANGUAGE_CODE)
    }

    fun setFirstOpenApp(isFirst: Boolean) {
        putBoolean(IS_FIRST_OPEN_APP, isFirst)
    }

    fun getFirstOpenApp(): Boolean {
        return getBoolean(IS_FIRST_OPEN_APP, true)
    }

    fun setHapicFeedBack(on: Boolean) {
        putBoolean(HAPIC_FEEDBACK, on)
    }

    fun getHapicFeedBack(): Boolean {
        return getBoolean(HAPIC_FEEDBACK, false)
    }

    var countOpenApp: Int
        set(value) = putInt(COUNT_OPEN_APP, value)
        get() = getInt(COUNT_OPEN_APP)

    var listShowRateExitApp: String
        set(value) = putString(LIST_SHOW_RATE_EXIT_APP, value)
        get() = getString(LIST_SHOW_RATE_EXIT_APP, "2,4,6,8,10")

    var isRated: Boolean
        set(value) = putBoolean(IS_RATED, value)
        get() = getBoolean(IS_RATED, false)


    fun setShowBannerMain(on: Boolean) {
        putBoolean(REMOTE_BANNER_MAIN, on)
    }

    fun setShowNativeConnecting(on: Boolean) {
        putBoolean(REMOTE_NATIVE_CONNECTING, on)
    }

    fun getShowNativeConnecting(): Boolean {
        return getBoolean(REMOTE_NATIVE_CONNECTING, false)
    }

    fun setShowNativeLoading(on: Boolean) {
        putBoolean(REMOTE_NATIVE_LOADING, on)
    }

    fun getShowNativeLoading(): Boolean {
        return getBoolean(REMOTE_NATIVE_LOADING, false)
    }

    fun setShowNativeLanguage(on: Boolean) {
        putBoolean(REMOTE_NATIVE_LANGUAGE, on)
    }

    fun getShowNativeLanguage(): Boolean {
        return getBoolean(REMOTE_NATIVE_LANGUAGE, false)
    }

    fun setShowNativeSelectTypeRemote(on: Boolean) {
        putBoolean(REMOTE_NATIVE_SELECT_TYPE_REMOTE, on)
    }

    fun getShowNativeSelectTypeRemote(): Boolean {
        return getBoolean(REMOTE_NATIVE_SELECT_TYPE_REMOTE, false)
    }

    fun setIsShowedWaitingAllowDialog() {
        putBoolean(IS_SHOWED_WAITING_ALLOW_DIALOG, true)
    }

    fun isShowedWaitingAllowDialog(): Boolean {
        return getBoolean(IS_SHOWED_WAITING_ALLOW_DIALOG, false)
    }

    fun setUiLanguageFirstOpen(uiVer: String) {
        putString(UI_LANGUAGE_FIRST_OPEN, uiVer)
    }

    fun getUiLanguageFirstOpen(): String {
        return getString(UI_LANGUAGE_FIRST_OPEN)
    }

    fun setUiAdScan(uiVer: String) {
        putString(UI_AD_SCAN, uiVer)
    }

    fun getUiAdScan(): String {
        return getString(UI_AD_SCAN)
    }

    fun setUiAdConnect(uiVer: String) {
        putString(UI_AD_CONNECT, uiVer)
    }

    fun getUiAdConnect(): String {
        return getString(UI_AD_CONNECT)
    }

    var countConnectSuccess: Int
        get() = getInt(COUNT_CONNECT_SUCCESS)
        set(value) {
            putInt(COUNT_CONNECT_SUCCESS, value)
        }

    fun isRemoteInterTutorial(): Boolean {
        return getBoolean(REMOTE_INTER_TUTORIAL, false)
    }

    fun setRemoteInterTutorial(isShow: Boolean) {
        putBoolean(REMOTE_INTER_TUTORIAL, isShow)
    }

    fun isRemoteInterSkip(): Boolean {
        return getBoolean(REMOTE_INTER_SKIP, false)
    }

    fun setRemoteInterSkip(isShow: Boolean) {
        putBoolean(REMOTE_INTER_SKIP, isShow)
    }

    fun setFirstOpenRemote(isFirst: Boolean) {
        putBoolean(IS_FIRST_OPEN_REMOTE, isFirst)
    }

    fun getFirstOpenRemote(): Boolean {
        return getBoolean(IS_FIRST_OPEN_REMOTE, true)
    }

    var isDoneOnboarding: Boolean
        get() = getBoolean(IS_DONE_ONBOARDING, false)
        set(value) { putBoolean(IS_DONE_ONBOARDING, value) }

    fun setFirstSelectModeRemote(isFirst: Boolean) {
        putBoolean(IS_FIRST_SELECT_MODE_REMOTE, isFirst)
    }

    fun isFirstSelectModeRemote(): Boolean {
        return getBoolean(IS_FIRST_SELECT_MODE_REMOTE, true)
    }

    var remoteInterSplashHighFloor: String
        /*phase 6*/
        get() = getString(REMOTE_INTER_SPLASH_HIGH_FLOOR, ALTERNATE)
        set(value) = putString(REMOTE_INTER_SPLASH_HIGH_FLOOR, ALTERNATE)

    var remoteNativeAdsLoading: String
        get() = getString(REMOTE_NATIVE_ADS_LOADING, SAMETIME)
        set(value) = putString(REMOTE_NATIVE_ADS_LOADING, value)

    var remoteUiLanguageSetting: String
        get() = getString(REMOTE_UI_LANGUAGE_SETTING, NEW)
        set(value) = putString(REMOTE_UI_LANGUAGE_SETTING, value)

    var countClickMediaCast: Long
        get() = getLong(KEY_COUNT_CLICK_MEDIA_CAST, 0)
        set(value) = putLong(KEY_COUNT_CLICK_MEDIA_CAST, value)

    fun setShowNativeOnBoarding(isShow: Boolean) {
        putBoolean(REMOTE_NATIVE_ON_BOARDING, isShow)
    }

    fun isShowNativeOnBoarding(): Boolean {
        return getBoolean(REMOTE_NATIVE_ON_BOARDING, true)
    }

    var requestPermissionTimes: Int
        get() = getInt(REQUEST_PERMISSION_TIMES, 0)
        set(value) = putInt(REQUEST_PERMISSION_TIMES, value)
    var isShowBannerMedia: Boolean
        get() = getBoolean(REMOTE_KEY_BANNER_MEDIA, true)
        set(value) = putBoolean(REMOTE_KEY_BANNER_MEDIA, value)
    var isShowBannerScan: Boolean
        get() = getBoolean(REMOTE_KEY_BANNER_SCAN, true)
        set(value) = putBoolean(REMOTE_KEY_BANNER_SCAN, value)
}