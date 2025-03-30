package com.casttv

import com.casttv.local.IPreferenceHelper
import com.casttv.modle.GitResponse
import io.reactivex.Observable
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppDataManager @Inject constructor(
    private val mPreferencesHelper: IPreferenceHelper,
) : DataManager {
    override var token: String?
        get() = mPreferencesHelper.token
        set(value) {
            mPreferencesHelper.token = value
        }

/*    override fun getRepoGit(): Observable<GitResponse> {
        return getRepoGit()
    }*/


    override var modePlayList: Int
        get() = mPreferencesHelper.modePlayList
        set(value) {
            mPreferencesHelper.modePlayList = value
        }
    override var keySearchEngine: String?
        get() = mPreferencesHelper.keySearchEngine
        set(value) {
            mPreferencesHelper.keySearchEngine = value
        }

    override var keyGuide: Boolean
        get() = mPreferencesHelper.keyGuide
        set(value) {
            mPreferencesHelper.keyGuide = value
        }

    override var isPremium: Boolean
        get() = mPreferencesHelper.isPremium
        set(value) {
            mPreferencesHelper.isPremium = value
        }

    override var keyInstallApp: Long
        get() = mPreferencesHelper.keyInstallApp
        set(value) {
            mPreferencesHelper.keyInstallApp = value
        }
    override var checkShowVersion: Boolean
        get() = mPreferencesHelper.checkShowVersion
        set(value) {
            mPreferencesHelper.checkShowVersion = value
        }
}