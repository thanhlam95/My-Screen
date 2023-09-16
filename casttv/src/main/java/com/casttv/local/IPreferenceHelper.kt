package com.casttv.local

interface IPreferenceHelper {
    var token: String?

    var modePlayList: Int

    var keySearchEngine: String?

    var keyGuide: Boolean

    var isPremium: Boolean

    var keyInstallApp: Long

    var checkShowVersion: Boolean
}