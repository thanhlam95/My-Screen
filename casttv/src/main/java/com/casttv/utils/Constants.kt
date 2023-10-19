package com.casttv.utils

import android.app.ActivityManager
import android.content.Context
import android.content.res.Configuration
import android.net.wifi.WifiManager
import android.text.format.Formatter
import androidx.appcompat.app.AppCompatActivity
import com.connectsdk.device.ConnectableDevice
import java.util.Locale

object Constants {
    const val APP_NAME: String = "My Remote"
    const val BUNDLE_TYPE: String = "type media"
    var mTV: ConnectableDevice? = null
    var connectableDevice: ConnectableDevice? = null
    var serviceId: String? = null

    const val EMPTY = ""
    const val REQUEST_TIMEOUT = 30L
    const val BASE_URL = "https://api.github.com/"

    const val INTENT_IMAGE_MODEL = "intent image model"

    const val INTENT_LIST_IMAGE = "intent list image"
    const val INTENT_BUNDLE_PHOTO = "intent bundle photo"
    const val INTENT_BUNDLE_PHOTO_SELECT = "intent bundle photo select"
    const val INTENT_BUNDLE_PHOTO_PATH = "intent bundle photo path"
    const val INTENT_BUNDLE_PHOTO_NAME = "intent bundle photo name"
    const val INTENT_BUNDLE_PHOTO_DATE_CREATED = "intent bundle photo date created"
    const val INTENT_BUNDLE_PHOTO_DATA_TYPE = "intent bundle photo type"

    const val INTENT_LIST_VIDEO = "intent list video"
    const val INTENT_BUNDLE_VIDEO = "intent bundle video"
    const val INTENT_BUNDLE_VIDEO_SELECT = "intent bundle video select"
    const val INTENT_BUNDLE_VIDEO_PATH = "intent bundle video path"
    const val INTENT_BUNDLE_MIME = "intent bundle mime"
    const val INTENT_BUNDLE_ACTIVITY = "intent bundle activity"
    const val CAST_WEB = "cast web"
    const val NOT_CAST_WEB = "not cast web"

    const val REPLACE_ACT_A_TO_B = "REPLACE ACT A TO B"
    const val BOOKMARKS_MODEL = "history model"
    const val REQUEST_BOOKMARKS = 1111
    const val REQUEST_SUB = 5555

    var DEFAULT_SERVER_PORT = 54613

    const val INTENT_ITEM_PLAYLIST = "intent item playlist"

    const val BUNDLE_LIST_VIDEO_PLAY_ON_PHONE = "bundle list video play on phone"
    const val BUNDLE_VIDEO_PLAY_ON_PHONE = "bundle video play on phone"
    const val REQUEST_PERMISSION_CODE = 10
    const val SHARE_PREFERENCE_NAME = "preference_remote_controller"

    const val MANUFACTURER_SAMSUNG_TV = "Samsung Electronics"

    const val TIME_OUT_LOAD_DEVICES = 15 * 1000L

    var checkFragmentShow = 1
    var isShowPermission = false

    /* Bottom sheet playlist */
    var MODE_PLAY_LIST = 1
    const val CHANNEL_ID = "Remote_tv_service_vhv"
    const val CHANNEL_NAME = "Remote tv service VHV"

    //Duong add
    fun setLanguage(context: Context, language: String) {
        val locale = Locale(language)
        val config = Configuration()
        config.locale = locale
        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    fun getPathLocal(context: Context, port: Int? = DEFAULT_SERVER_PORT): String {
        return "http://${formatIpAddress(context)}:${port}/"
    }

    fun formatIpAddress(context: Context): String? {
        return Formatter.formatIpAddress((context.getSystemService(Context.WIFI_SERVICE) as WifiManager).connectionInfo.ipAddress)
    }

    fun getLocalIpStr(context: Context): String? {
        val wifiManager = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val wifiInfo = wifiManager.connectionInfo
        return intToIpAddr(wifiInfo.ipAddress)
    }

    private fun intToIpAddr(ip: Int): String? {
        return (ip and 0xff).toString() + "." + (ip shr 8 and 0xff) + "." + (ip shr 16 and 0xff) + "." + (ip shr 24 and 0xff)
    }

    fun randomPort(): Int {
        return (1025..8888).random()
    }

    //check show search main
    var checkSearchMain = false

    /* Popular web */
    const val YOUTUBE = "youtube"
    const val VIMEO = "vimeo"
    const val BUZZ_VIDEO = "buzzvideo"
    const val GOOGLE = "google"
    const val SOUNDCLOUD = "soundcloud"
    const val YAHOO = "yahoo"
    const val IMDB = "imdb"
    const val TWITCH = "twitch"
    const val FOX = "fox"
    const val LIVESTREAM = "livestream"
    const val ESPN = "espn"
    const val YTB_GAMING = "ytbgaming"

    // Splash
    const val KEY_SCREEN: String = "key_screen"
    const val KEY_SPLASH: String = "key_splash"
    const val KEY_LANGUAGE: String = "key_language"
    const val KEY_TUTOR: String = "key_tutorial"
    const val KEY_INTENT_TUTOR: String = "key_intent_tutorial"
    const val KEY_SUB: String = "key_sub"
    const val KEY_SEARCH_DEVICE: String = "key_search_device"
    const val KEY_MAIN_ACT: String = "key_main"
    const val KEY_HOME_ONE_ACT: String = "key_home_one"
    const val KEY_HOME_TWO_ACT: String = "key_home_two"
    const val KEY_WEB_CAST_ACT: String = "key_web_cast"
    const val KEY_MORE_FRAG: String = "key_more_frag"
    const val KEY_MAIN_NEW: String = "key_main_new"

    // Home Web
    const val KEY_HOME_WEB = "key_home_web"
    const val KEY_HOME_YOUTUBE = "https://www.youtube.com/"
    const val KEY_HOME_VIMEO = "https://www.vimeo.com/"
    const val KEY_HOME_BUZZ_VIDEO = "https://www.buzzvideos.com/"
    const val KEY_HOME_GOOGLE = "https://www.google.com/"
    const val KEY_HOME_SOUND_CLOUD = "https://soundcloud.com/"
    const val KEY_HOME_YAHOO = "https://vn.yahoo.com/"
    const val KEY_HOME_IMDB = "https://www.imdb.com/"
    const val KEY_HOME_TWITCH = "https://www.twitch.tv/"
    const val KEY_HOME_FOX = "https://www.fox.com/"
    const val KEY_HOME_LIVESTREAM = "https://livestream.com/"
    const val KEY_HOME_ESPN = "https://www.espn.com/"
    const val KEY_HOME_MORE = "https://www.google.com/"

    // Main Fragment
    const val KEY_MAIN_FRAGMENT = "key_main_fragment"
    const val KEY_VIDEO_FRAGMENT = "key_video_fragment"
    const val KEY_IMAGE_FRAGMENT = "key_image_fragment"
    const val KEY_AUDIO_FRAGMENT = "key_audio_fragment"

    //DialogUtil
    const val CONNECT_DEVICE_SUCCESS = 1
    const val CONNECT_DEVICE_CONNECTING = 2
    const val CONNECT_DEVICE_FALSE = 3

    fun isMyServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        for (service in (context.getSystemService(AppCompatActivity.ACTIVITY_SERVICE) as ActivityManager).getRunningServices(
            Int.MAX_VALUE
        )) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }

    // sample file name
    const val DEFAULT_SAMPLE_FILE_VIDEO = "sample_video_remote.mp4"
    const val DEFAULT_SAMPLE_FILE_AUDIO = "sample_audio_remote.mp3"
    const val DEFAULT_SAMPLE_FILE_PHOTO = "sample_photo_remote.png"

    const val SAVED_SAMPLE_FILE_VIDEO = "File Sample.mp4"
    const val SAVED_SAMPLE_FILE_AUDIO = "File Sample.mp3"
    const val SAVED_SAMPLE_FILE_PHOTO = "File Sample.png"
    const val TIME_OUT_CONNECT_DEVICE: Long = 30000

    const val ACTION_CONNECT_DEVICES = "ACTION_CONNECT_DEVICES"
}
