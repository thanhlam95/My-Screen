package com.apero.common.utils

object RemoteUtils {
    const val INTER_SPLASH = "inter_splash"
    const val INTER_SELECT = "inter_select"
    const val AD_OPEN = "ad_open"
    const val AD_BANNER = "ad_banner"
    const val NATIVE_LANGUAGE = "native_language"
    const val NATIVE_VIEW_CATEGORY = "native_view_category"
    const val NATIVE_HOME_FOOTAGE = "native_home_footage"
    const val NATIVE_SELECT = "native_select"
    const val NATIVE_EDIT = "native_edit"
    const val NATIVE_AUDIO = "native_audio"
    const val NATIVE_EXPORTING = "native_exporting"
    const val REWARD_TEMPLATE = "reward_template"
    const val REWARD_1080P_2K = "reward_1080p_2k"

    var isShowAdsInterSplash: Boolean
        get() = SharedPreferencesUtils.getValue(INTER_SPLASH, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(INTER_SPLASH, value)
    var isShowAdsInterSelect: Boolean
        get() = SharedPreferencesUtils.getValue(INTER_SELECT, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(INTER_SELECT, value)
    var isShowAdsAdOpen: Boolean
        get() = SharedPreferencesUtils.getValue(AD_OPEN, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(AD_OPEN, value)
    var isShowAdsAdBanner: Boolean
        get() = SharedPreferencesUtils.getValue(AD_BANNER, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(AD_BANNER, value)
    var isShowAdsNativeLanguage: Boolean
        get() = SharedPreferencesUtils.getValue(NATIVE_LANGUAGE, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(NATIVE_LANGUAGE, value)
    var isShowAdsNativeViewCategory: Boolean
        get() = SharedPreferencesUtils.getValue(NATIVE_VIEW_CATEGORY, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(NATIVE_VIEW_CATEGORY, value)
    var isShowAdsNativeHomeFootage: Boolean
        get() = SharedPreferencesUtils.getValue(NATIVE_HOME_FOOTAGE, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(NATIVE_HOME_FOOTAGE, value)
    var isShowAdsNativeSelect: Boolean
        get() = SharedPreferencesUtils.getValue(NATIVE_SELECT, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(NATIVE_SELECT, value)
    var isShowAdsNativeEdit: Boolean
        get() = SharedPreferencesUtils.getValue(NATIVE_EDIT, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(NATIVE_EDIT, value)
    var isShowAdsNativeAudio: Boolean
        get() = SharedPreferencesUtils.getValue(NATIVE_AUDIO, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(NATIVE_AUDIO, value)
    var isShowAdsNativeExporting: Boolean
        get() = SharedPreferencesUtils.getValue(NATIVE_EXPORTING, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(NATIVE_EXPORTING, value)
    var isShowAdsRewardTemplate: Boolean
        get() = SharedPreferencesUtils.getValue(REWARD_TEMPLATE, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(REWARD_TEMPLATE, value)
    var isShowAdsReward1080P2K: Boolean
        get() = SharedPreferencesUtils.getValue(REWARD_1080P_2K, true) as Boolean
        set(value) = SharedPreferencesUtils.setValue(REWARD_1080P_2K, value)


}