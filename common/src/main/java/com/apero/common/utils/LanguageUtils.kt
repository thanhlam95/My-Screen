package com.apero.common.utils

import android.content.Context
import android.content.res.Configuration
import android.text.TextUtils
import com.apero.common.utils.SharedPreferencesUtils.LANGUAGE
import java.util.*

object LanguageUtils {
    const val LANGUAGE_CODE_EN = "en"
    const val LANGUAGE_CODE_HI = "hi"
    const val LANGUAGE_CODE_PT = "pt"
    const val LANGUAGE_CODE_KO = "ko"
    const val LANGUAGE_CODE_ES = "es"

    private var myLocale: Locale? = null

    // Load lại ngôn ngữ đã lưu và thay đổi chúng
    fun loadLocale(context: Context) {
        val language: String = SharedPreferencesUtils.getValue(LANGUAGE, LANGUAGE_CODE_EN).toString()
        if (TextUtils.isEmpty(language)) {
            val config = Configuration()
            val locale = Locale.getDefault()
            Locale.setDefault(locale)
            config.locale = locale
            context.resources
                .updateConfiguration(config, context.resources.displayMetrics)

        } else {
            changeLanguage(language, context)
        }
    }

    // method phục vụ cho việc thay đổi ngôn ngữ.
    fun changeLanguage(language: String, context: Context) {
        if (TextUtils.isEmpty(language)) return
        myLocale = Locale(language)
        SharedPreferencesUtils.setValue(LANGUAGE, language)
        myLocale?.let { Locale.setDefault(it) }
        val config = Configuration()
        config.locale = myLocale
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }
}