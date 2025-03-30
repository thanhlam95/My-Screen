package com.mediasdk.selectmedia.utils

import android.content.res.Resources

object TrimUtils {
    var FRAME_PER_WIDTH_SCREEN = 8

    /** chiều ngang hiển thị tối đa FRAME_PER_WIDTH_SCREEN frame **/
    fun calculateWidthOfThumbnail(): Float {
        val widthScreen = Resources.getSystem().displayMetrics.widthPixels
        return 1f * widthScreen / FRAME_PER_WIDTH_SCREEN
    }

    /** khung trim thời gian ứng với (FRAME_PER_WIDTH_SCREEN - 1) frame
     * => thời gian trim ứng với (FRAME_PER_WIDTH_SCREEN - 1) / FRAME_PER_WIDTH_SCREEN màn hình
    => tính ra mỗi frame là requiredDuration / (FRAME_PER_WIDTH_SCREEN - 1)**/
    fun calculateTimeOfThumbnail(requiredDuration: Float): Float {
        return 1f * requiredDuration / (FRAME_PER_WIDTH_SCREEN - 1)
    }

    /** Khung frame bằng (FRAME_PER_WIDTH_SCREEN - 1) / FRAME_PER_WIDTH_SCREEN
     *  chiều ngang màn hình, tương ứng với khoảng thời gian được trim **/
    fun calculateWidthOfTrimFrame(requiredDuration: Float, duration: Long): Float {
        val widthScreen = Resources.getSystem().displayMetrics.widthPixels
        val widthOfTrimFrame =
            1f * widthScreen * (FRAME_PER_WIDTH_SCREEN - 1) / FRAME_PER_WIDTH_SCREEN
        return widthOfTrimFrame / requiredDuration * duration
    }
}