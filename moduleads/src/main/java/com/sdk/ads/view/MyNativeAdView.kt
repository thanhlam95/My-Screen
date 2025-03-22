package com.sdk.ads.view

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.RelativeLayout
import androidx.core.view.isVisible
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.sdk.ads.R
import com.sdk.ads.adformat.AdsBanner
import com.sdk.ads.adformat.AdsNative
import com.sdk.ads.callback.BannerCallback
import com.sdk.ads.callback.NativeCallback

class MyNativeAdView : RelativeLayout {
    private val TAG = "MyBannerAdView"
    lateinit var adContainer: FrameLayout
    lateinit var viewLoading: FrameLayout

    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init()
    }


    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        init()
    }


    private fun init() {
        inflate(context, R.layout.layout_native_placeholder, this)
        adContainer = findViewById(R.id.adPlaceholder)
        viewLoading = findViewById(R.id.flLoading)
    }



    fun loadAndShowNative(context: Context,id:String,layoutAd:Int){
        AdsNative.loadNative(context,id, object : NativeCallback() {
            override fun onNativeLoaded(nativeAd: NativeAd) {
                super.onNativeLoaded(nativeAd)
                AdsNative.showAdNative(context,viewLoading,adContainer,nativeAd,layoutAd)
            }

            override fun onAdLoadFail(error: LoadAdError) {
                super.onAdLoadFail(error)
                viewLoading.isVisible = false
            }
        })
    }

    fun show(context: Context,nativeAd: NativeAd,layoutAd:Int){
        AdsNative.showAdNative(context,viewLoading,adContainer,nativeAd,layoutAd)
    }

}
