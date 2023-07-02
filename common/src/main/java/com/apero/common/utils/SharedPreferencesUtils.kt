package com.apero.common.utils

import android.content.Context
import android.content.SharedPreferences

object SharedPreferencesUtils {
    private const val SHARED_PREFERENCES_NAME = "video_editor"
    const val LANGUAGE = "LANGUAGE"
    private var mSharePref: SharedPreferences? = null
    const val IS_FIRST_OPEN = "IS_FIRST_OPEN"

    fun initializeInstance(context: Context) {
        if (mSharePref == null) {
            mSharePref = context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE)
        }
    }

    fun setValue(keyWord: String, value: Any?) {
        val editor = mSharePref?.edit()
        when (value) {
            is Int -> editor?.putInt(keyWord, value)
            is Float -> editor?.putFloat(keyWord, value)
            is Long -> editor?.putLong(keyWord, value)
            is Boolean -> editor?.putBoolean(keyWord, value)
            is String -> editor?.putString(keyWord, value)
        }
        editor?.apply()
    }

    fun getValue(keyWord: String, defaultValue: Any?): Any? {
        return when (defaultValue) {
            is Int -> mSharePref?.getInt(keyWord, defaultValue)
            is Long -> mSharePref?.getLong(keyWord, defaultValue)
            is Float -> mSharePref?.getFloat(keyWord, defaultValue)
            is Boolean -> mSharePref?.getBoolean(keyWord, defaultValue)
            is String -> mSharePref?.getString(keyWord, defaultValue)
            else -> return defaultValue
        }
    }
}
