package com.apero.common

import android.text.format.DateUtils
import java.text.DecimalFormat
import android.graphics.Color
import android.graphics.drawable.Drawable
import com.facebook.shimmer.Shimmer
import com.facebook.shimmer.ShimmerDrawable
import java.text.SimpleDateFormat
import java.util.*

fun getCurrentDateTime(): Date {
    return Calendar.getInstance().time
}

fun Date.toFormat(format: String, locale: Locale = Locale.getDefault()): String {
    val formatter = SimpleDateFormat(format, locale)
    return formatter.format(this)
}

fun dateDiffer(date: String): String {
    val oldDate = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.ENGLISH).parse(date)
    val diff = (Calendar.getInstance().time.time - (oldDate?.time ?: 0))

    val seconds = (diff / 1000) + 1
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    val week = days / 7

    var dateRest = "$seconds s"
    if (seconds > 60) dateRest = "$minutes m"
    if (minutes > 60) dateRest = "$hours h"
    if (hours > 24) dateRest = "$days d"
    if (days > 7) dateRest = "$week d"

    return dateRest
}

fun formatDuration(time: Long): String {
    var result = ""
    if (time > DateUtils.HOUR_IN_MILLIS) {
        val hour = (time / DateUtils.HOUR_IN_MILLIS).toInt()
        result = if (hour < 10) "0$hour:" else "$hour:"
    }
    // đổi ra tổng số phút rồi chia dư cho 1 giờ
    val minute = (time / DateUtils.MINUTE_IN_MILLIS).toInt() % 60
    result += if (minute < 10) "0$minute:" else "$minute:"
    // đổi ra tổng số giây rồi chia dư cho 1 phút
    val second = (time / DateUtils.SECOND_IN_MILLIS).toInt() % 60
    if (second < 10) result += "0$second" else result += second
    return result
}

fun formatSize(inputByte: Long): String {
    return when {
        inputByte < 1024f ->  // nhỏ hơn 1 KB
            "$inputByte B"
        inputByte < 1024f * 1024f ->  // nhỏ hơn 1 MB
            DecimalFormat("##.# KB").format(inputByte / 1024f)
        inputByte < 1024f * 1024f * 1024f ->  // nhỏ hơn 1 GB
            DecimalFormat("##.# MB").format(inputByte / (1024f * 1024f))
        else -> // các case khác là GB
            DecimalFormat("##.# GB").format(inputByte / (1024f * 1024f * 1024f))
    }
}

fun convertHexColorToIntColor(color: String): Int {
    if (color.isEmpty())
        return Color.RED // tạm thời: xử lý lỗi template trả về color null
    return Color.parseColor(color)
}

fun convertIntColorToHexColor(color: Int): String {
    return String.format("#%06X", 0xFFFFFF and color)
}

fun getShimmerDrawable(): Drawable {
    val shimmer = Shimmer.ColorHighlightBuilder()
        .setDuration(1000)
        .setBaseAlpha(1f)
        .setHighlightAlpha(1f)
        .setBaseColor(Color.GRAY)
        .setDirection(Shimmer.Direction.LEFT_TO_RIGHT)
        .setAutoStart(true)
        .build()

    val shimmerDrawable = ShimmerDrawable().apply {
        setShimmer(shimmer)
    }

    return shimmerDrawable
}
