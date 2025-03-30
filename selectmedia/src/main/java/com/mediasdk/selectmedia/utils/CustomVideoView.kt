package com.mediasdk.selectmedia.utils

import android.content.Context
import android.util.AttributeSet
import android.widget.VideoView

class CustomVideoView(context: Context?, attrs: AttributeSet?) : VideoView(context, attrs) {
    private var mVideoWidth = 0
    private var mVideoHeight = 0

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        var width = getDefaultSize(mVideoWidth, widthMeasureSpec)
        var height = getDefaultSize(mVideoHeight, heightMeasureSpec)
        if (mVideoWidth > 0 && mVideoHeight > 0) {
            val ratio = 1f * width / height
            if (1f * mVideoWidth / mVideoHeight > ratio) {
                height = width * mVideoHeight / mVideoWidth
            } else {
                width = height * mVideoWidth / mVideoHeight
            }
        }
        setMeasuredDimension(width, height)
    }

    fun setVideoSize(width: Int, height: Int) {
        mVideoWidth = width
        mVideoHeight = height
    }
}