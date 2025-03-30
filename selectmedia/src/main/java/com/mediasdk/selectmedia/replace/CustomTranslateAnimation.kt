package com.mediasdk.selectmedia.replace

import android.util.Log
import android.view.View
import android.view.animation.Transformation
import android.view.animation.TranslateAnimation
import android.widget.ImageView
import android.widget.VideoView

class CustomTranslateAnimation(
    fromXDelta: Float,
    toXDelta: Float,
    fromYDelta: Float,
    toYDelta: Float
) : TranslateAnimation(fromXDelta, toXDelta, fromYDelta, toYDelta) {
    private val TAG = CustomTranslateAnimation::class.simpleName
    private var mElapsedAtPause: Long = 0
    private lateinit var mVideoView: VideoView
    private lateinit var mSeekThumb: View
    private lateinit var mIvPlay: ImageView
    var isPlaying = false
    var startTrim: Float = 0f

    override fun getTransformation(currentTime: Long, outTransformation: Transformation?): Boolean {
        Log.d(TAG, "getTransformation: $startTime")
        if (!isPlaying) {
            if (mElapsedAtPause == 0L) mElapsedAtPause = currentTime - startTime
            startTime = currentTime - mElapsedAtPause
        }
        return super.getTransformation(currentTime, outTransformation)
    }

    fun setView(videoView: VideoView, seekThumb: View, ivPlay: ImageView) {
        this.mVideoView = videoView
        this.mSeekThumb = seekThumb
        this.mIvPlay = ivPlay
    }

    fun pause() {
        mElapsedAtPause = 0
        isPlaying = false
        mVideoView.pause()
        mIvPlay.visibility = View.VISIBLE
    }

    fun play() {
        isPlaying = true
        mIvPlay.visibility = View.GONE
        mVideoView.start()
    }

    fun startAnim() {
        startTime = -1L
        isPlaying = true
        mIvPlay.visibility = View.GONE
        mSeekThumb.startAnimation(this)
        mVideoView.start()
        mVideoView.seekTo(startTrim.toInt())
    }

    fun resetAnim() {
        isPlaying = true
        mIvPlay.visibility = View.GONE
        startTime = -1L
        mVideoView.start()
        mVideoView.seekTo(startTrim.toInt())
    }

}