package com.casttv.local

import android.annotation.SuppressLint
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import javax.inject.Inject

class PreferencesHelper @Inject constructor(context: Context, prefFileName: String) :
    IPreferenceHelper {

    companion object {
        private const val MASTER_KEY_ALIAS = "Base_ALIAS"
        private const val KEY_SIZE = 256

        const val TOKEN_KEY = "token"

        const val MODE_PLAYLIST_KEY = "mode_playlist_key"

        const val KEY_SEARCH_ENGINE = "key_search_engine"

        const val KEY_GUIDE = "key_guide"

        const val KEY_PREMIUM = "key_premium"

        const val KEY_INSTALL_APP = "key_install_app"

        const val CHECK_SHOW_VERSION = "check_show_version"

    }

    @SuppressLint("NewApi")
    private var masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private var sharedPreferences = EncryptedSharedPreferences.create(
        prefFileName,
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )


    override var token: String?
        get() = sharedPreferences.getString(TOKEN_KEY, "")
        set(value) {
            sharedPreferences.edit().apply {
                putString(TOKEN_KEY, value)
            }.apply()
        }


    override var modePlayList: Int
        get() = sharedPreferences.getInt(MODE_PLAYLIST_KEY, 1)
        set(value) {
            sharedPreferences.edit().apply {
                putInt(TOKEN_KEY, value)
            }.apply()
        }

    override var keySearchEngine: String?
        get() = sharedPreferences.getString(KEY_SEARCH_ENGINE, "https://www.google.com/search?q=")
        set(value) {
            sharedPreferences.edit().apply {
                putString(KEY_SEARCH_ENGINE, value)

            }.apply()
        }

    override var keyGuide: Boolean
        get() = sharedPreferences.getBoolean(KEY_GUIDE, false)
        set(value) {
            sharedPreferences.edit().apply {
                putBoolean(KEY_GUIDE, value)

            }.apply()
        }

    override var isPremium: Boolean
        get() = sharedPreferences.getBoolean(KEY_PREMIUM, false)
        set(value) {
            sharedPreferences.edit().apply {
                putBoolean(KEY_PREMIUM, value)

            }.apply()
        }

    override var keyInstallApp: Long
        get() = sharedPreferences.getLong(
            KEY_INSTALL_APP,
            0L)
        set(value) {
            sharedPreferences.edit().apply {
                putLong(KEY_INSTALL_APP, value)

            }.apply()
        }

    override var checkShowVersion: Boolean
        get() = sharedPreferences.getBoolean(CHECK_SHOW_VERSION, false)
        set(value) {
            sharedPreferences.edit().apply {
                putBoolean(CHECK_SHOW_VERSION, value)

            }.apply()
        }
}