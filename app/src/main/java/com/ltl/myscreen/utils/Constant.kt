package com.ltl.myscreen.utils

import android.content.Context
import com.sdk.language.Language

import com.sdk.ads.R
object Constant {
    /*language_first_open_app*/
    const val ENGLISH = "en"
    const val JAPAN = "ja"
    const val KOREAN = "ko"
    const val PORT = "pt"
    const val SPANISH = "es"
    const val HINDI = "hi"

    const val FROM_BUTTON_SUBSCRIPTION = "from_button_subscription"
    const val FROM_SETTING_SUBSCRIPTION = "from_setting_subcription"
    const val FROM_BUTTON_DRAWER = "from_button_drawer"
    const val FROM_CAST_DONE = "from_cast_done"

    const val CAST_SETTING = "android.settings.CAST_SETTINGS"
    const val PACKAGE_MANAGER_SAMSUNG_WFD = "com.samsung.wfd.LAUNCH_WFD_PICKER_DLG"
    const val STORE_APP_DETAILS = "http://play.google.com/store/apps/details?id="
    const val KILOBYTE = 1024



    fun getListLanguage(context: Context): MutableList<Language> {
        val list: MutableList<Language> = ArrayList()
        list.add(Language("fr", context.getString(R.string.language_french), context.getString(R.string.language_french_original), R.drawable.ic_language_fr, true))
        list.add(Language("en", context.getString(R.string.language_english),context.getString(R.string.language_english_original), R.drawable.ic_language_en, false))
        list.add(Language("hi",  context.getString(R.string.language_hindi), context.getString(R.string.language_hindi_original), R.drawable.ic_language_hi, false))
        list.add(Language("fil",  context.getString(R.string.language_filipina), context.getString(R.string.language_filipina_original), R.drawable.ic_language_phi, false))
        list.add(Language("de", context.getString(R.string.language_german),context.getString(R.string.language_german_original), R.drawable.ic_language_ger, false))
        list.add(Language("es", context.getString(R.string.language_spanish),context.getString(R.string.language_spanish_original), R.drawable.ic_language_es, false))
        list.add(Language("ko", context.getString(R.string.language_korean),context.getString(R.string.language_korean_original), R.drawable.ic_language_ko, false))
        list.add(Language("ja", context.getString(R.string.language_japan), context.getString(R.string.language_japan_original), R.drawable.ic_language_ja, false))
        list.add(Language("in", context.getString(R.string.language_indo), context.getString(R.string.language_indo_original), R.drawable.ic_language_indo, false))
        list.add(Language("ml", context.getString(R.string.language_malaysia),context.getString(R.string.language_malaysia_original), R.drawable.ic_language_ma, false))



        return list
    }
}