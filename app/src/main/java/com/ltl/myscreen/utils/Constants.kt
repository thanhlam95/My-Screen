package com.ltl.myscreen.utils


object Constants {
    const val CROP_RETURN_CODE: String = "returnCode"
    const val NEW_CROP_URL: String = "newUrl"
    const val REQUEST_KEY_CROP: String = "cropResult"
    const val CROP_RECT_RESULT = "cropRect"

    const val SAVING_ACTIVITY_URI: String = "uri"
    const val DEFAULT_COUNTDOWN_TIME_VALUE: String = "3"
    const val INTENT_ACTION_OPEN_SETTING: String = "openSetting"
    const val INTENT_ACTION_KEY: String = "action"
    const val TIMER_KEY: String = "timer"

    @JvmField
    var FILEPREFIX_KEY: String = "fileprefix"

    @JvmField
    var FILENAME_KEY: String = "filename"

    @JvmField
    var RES_KEY: String = "resolution"

    @JvmField
    var PREFERENCE_SHAKE_GESTURE_KEY: String = "shake_gesture"

    @JvmField
    var ORIENTATION_KEY: String = "orientation"

    @kotlin.jvm.JvmField
    var PREFERENCE_CAMERA_OVERLAY_KEY: String = "camera_overlay"

    @JvmField
    var SAVELOCATION_KEY: String = "savelocation"

    @JvmField
    var BITRATE_KEY: String = "bitrate"

    @JvmField
    var FPS_KEY: String = "fps"

    @JvmField
    var PREFERENCE_APP_CHOOSER_KEY: String = "app_chosen"

    @JvmField
    var PREFERENCE_ENABLE_TARGET_APP_KEY: String = "enable_app_target"
    const val URL_POLICY = "https://firebasestorage.googleapis.com/v0/b/screen-recorder-6d384.appspot.com/o/Privacy_Policy.html?alt=media&token=33834785-d2fd-4bba-a835-b8765606ea13"
    const val SUBJECT = "FeedBack"
    const val SHARE = "Share App"
    const val EMAIL = "trustedapp.help@gmail.com"
    const val FOLDER_SAVE = "ScreenRecorder"

    const val NAME_FORMAT = "fileprefix"
    const val DATE_FORMAT ="filename"
    const val DATE_FORMAT_PATTERN = "dd/MM/yyyy"

    const val CAPTURE = "capture"
    const val SCREEN_SHORT_RESULT_CODE = "screenshort_resultcode"
    const val SCREEN_SHORT_INTENT = "screenshort_intent"
    const val SCREEN_SHORT_TYPE = "screenshort_type"
    const val PATH = "path"
    const val FROM = "from"
    const val VIDEO = "video"
    const val PHOTO = "photo"
    const val BLUETOOTH = "Bluetooth"
    const val EMAIL_SHARE = "Email"
    const val GMAIL = "Gmail"
    const val GOOGLE_DRIVE = "Google_drive"

    const val FIREBASE_REMOTE_AD_INTER_SPLASH = "interstitial_splash"
    const val FIREBASE_REMOTE_AD_APP_RESUME = "app_open_resume"
    const val FIREBASE_REMOTE_AD_INTER_PLAY = "interstitial_play"
    const val FIREBASE_REMOTE_AD_BANNER = "banner"
    const val FIREBASE_REMOTE_AD_INTER_SAVE = "interstitial_save"
    const val FIREBASE_REMOTE_AD_NATIVE_DONE = "native_done"
    const val FIREBASE_REMOTE_AD_NATIVE_DISCARD = "native_discard"
    const val FIREBASE_REMOTE_AD_INTER_BACK = "interstitial_back"
    const val FIREBASE_REMOTE_AD_NATIVE_PHOTO = "native_photo"
    const val FIREBASE_REMOTE_AD_NATIVE_VIDEO = "native_video"
    const val FIREBASE_REMOTE_AD_NATIVE_SHARE = "native_share"

    const val KILOBYTE = 1024

    //notification
    const val NOTIFICATION_DEFAULT_ID = 1
    const val NOTIFICATION_CHANNEL_ID_API_26 = 2
    const val FILE_MP4_EXTENSION = "mp4"
    const val FILE_MP4_MINE_TYPE = "video/mp4"

    //setting
    const val LANGUAGE_CODE = "language_code"
    const val RESOLUTION_SETTING = "resolution_setting"
    const val VIDEO_QUALITY_SETTING = "video_quality_setting"
    const val FPS_SETTING = "fps_setting"
    const val VIDEO_ORIENTATION_SETTING = "video_orientation_setting"
    const val RECORDING_MODE_SETTING = "recording_mode_setting"
    const val COUNTDOWN_SETTING = "countdown_before_start_setting"

    const val AUTO_SETTING = "auto"
    const val RECORDING_MDOE_NORMAL_SETTING = 0
    const val RECORDING_MDOE_PER_SETTING = 1
    const val DEF_COUNTDOWN_SETTING = "3"
    const val OFF_COUNTDOWN_VALUE = "0"
    const val OFF_COUNTDOWN_SETTING = "Off"
    const val AUTO_INT_SETTING = 0
    const val PORTRAIT_SETTING = 1
    const val LANDSCAPE_SETTING = 2

    const val POPUP_AFTER_TAKE_SCREEN = "popup_after_take_screen"
    const val HIDE_RECORDING = "hide_recording_saved"
    const val SHAKE_PHONE = "shake_hone_to_stop"
    const val KEEP_RECORDING = "popup_after_take_screen"

    const val AIRCIRCLE_TRANSPARENCY = "aircircle_transparency"
    const val AIRCIRCLE_SIZE = "aircircle_size"

    const val RECORD_AUDIO_SETTING = "record_audio_setting"
    const val MICROPHONE_VOLUME = "microphone_volume"
    const val INTERNAL_AUDIO_VOLUME = "internal_audio_volume"
    const val NOISE_REDUCTION_SETTING = "noise_reduction_setting"
    const val TOOL_BRUSH = 1
    const val TOOL_CAMERA = 2
    const val TOOL_SCREENSHOT = 3
    const val TOOL_AUDIO = 4
    const val TOOL_RECORDER = 5

    const val BITRATE_12MBPS = "12 Mbps"
    const val BITRATE_8MBPS = "8 Mbps"
    const val BITRATE_5MBPS = "5 Mbps"
    const val BITRATE_4MBPS = "4 Mbps"
    const val BITRATE_3MBPS = "3 Mbps"
    const val BITRATE_2MBPS = "2 Mbps"
    const val BITRATE_1_5_MBPS = "1.5 Mbps"
    const val BITRATE_1MBPS = "1 Mbps"

    const val FPS_60 = "60 FPS"
    const val FPS_50 = "50 FPS"
    const val FPS_40 = "40 FPS"
    const val FPS_30 = "30 FPS"
    const val FPS_25 = "25 FPS"
    const val FPS_15 = "15 FPS"
    const val FILE_AAC_EXTENSION = "aac"

    const val VIDEO_RESOLUTION_2K = "2K"
    const val VIDEO_RESOLUTION_1080 = "1080P"
    const val VIDEO_RESOLUTION_720 = "720P"
    const val VIDEO_RESOLUTION_480 = "480P"
    const val VIDEO_RESOLUTION_360 = "360P"

    val VIDEO_FRAME_SIZE = hashMapOf(
        VIDEO_RESOLUTION_2K to 2211840,
        VIDEO_RESOLUTION_1080 to 2073600,
        VIDEO_RESOLUTION_720 to 921600,
        VIDEO_RESOLUTION_480 to 408960,
        VIDEO_RESOLUTION_360 to 230400
    )

    const val AUDIO_SOURCE_NONE = 0
    const val AUDIO_SOURCE_MIC = 1
    const val AUDIO_SOURCE_INTERNAL = 2
    const val AUDIO_SOURCE_MIC_AND_INTERNAL = 3

    const val FLOATING_BUTTON_TOOL = 1
    const val FLOATING_BUTTON_HOME = 2
    const val FLOATING_BUTTON_SETTING = 3
    const val FLOATING_BUTTON_BRUSH = 4
    const val FLOATING_BUTTON_CAMERA = 5
    const val FLOATING_BUTTON_SCREENSHOT = 6
    const val PREF_CUSTOM_FLOAT_NON_REC_BUTTON = "custom_float_non_rec_button"
    const val PREF_CUSTOM_FLOAT_REC_BUTTON = "custom_float_rec_button"

    const val URI_IMAGE_FLOATING_BUTTON = "uri_image_floating_button"

    //first Open
    const val IS_FIRST_OPEN_APP = "is_first_open_app"

    const val SORT_BY_DATE = 1
    const val SORT_BY_SIZE = 0
    const val COMPRESS_FILE_PATH ="compress_file_path"
    const val QUALITY_HIGH = 60
    const val QUALITY_MEDIUM = 50
    const val QUALITY_LOW = 30
    const val RESOLUTION_1440P = 1440
    const val RESOLUTION_1080P = 1080
    const val RESOLUTION_720P = 720
    const val RESOLUTION_540P = 540
    const val RESOLUTION_480P = 480
    const val RESOLUTION_360P = 360
    const val RESOLUTION_240P = 240

}