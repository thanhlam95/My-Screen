package com.sdk.ads.view

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.RelativeLayout
import com.sdk.ads.R
import com.sdk.ads.adformat.AdsBanner
import com.sdk.ads.callback.BannerCallback

class MyBannerAdView  : RelativeLayout {
    private val TAG = "MyBannerAdView"
    var adContainer: FrameLayout? = null
    var viewLoading: FrameLayout? = null
    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {         init()
    }

    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {         init()
    }
    private fun init(attrs: AttributeSet?) {
        init()
    }


    private fun init() {
        inflate(context, R.layout.layout_banner, this)
        adContainer = findViewById(R.id.banner_container)
        viewLoading = findViewById(R.id.flLoading)
    }

    fun loadBanner(activity: Activity, id:String,  callback: BannerCallback? = null){
        AdsBanner.loadBannerAds(activity,id,adContainer!!,viewLoading!!, callback)
    }

    fun loadBanner(activity: Activity, id:String, navigation:String, callback: BannerCallback? = null){
        AdsBanner.loadBannerCollapsibleAds(activity,id,adContainer!!,viewLoading!!,navigation, callback)
    }
}
