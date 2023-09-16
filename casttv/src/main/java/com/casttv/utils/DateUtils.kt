package com.casttv.utils

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateUtils {

    private val sdf = SimpleDateFormat("MM/dd/yyyy")
    private val sdfMinute = SimpleDateFormat("mm:ss")
    private val sdfHour = SimpleDateFormat("hh:mm:ss")

    fun longToString(long: Long): String {
        return if (long > 1000 * 60 * 60) {
            sdfHour.format(long)
        } else
            sdfMinute.format(long)
    }

    fun reverseDurationToLong(duration: String): Long {
        return try {
            sdfMinute.parse(duration).time
        }catch (e: Exception){
            sdfHour.parse(duration).time
        }
    }

    fun longToDate(long: Long): Date {
        return Date(long)
    }

    fun dateToLong(date: Date): Long {
        return date.time / 1000
    }

    fun dateToString(date: Date): String {
        return sdf.format(date)
    }

    fun stringToDate(string: String): Date {
        return sdf.parse(string)
            ?: throw NullPointerException("Could not convert date string to Date object.")
    }

    fun createTimestamp(): Date {
        return Date()
    }

    fun convertByteToMB(size: Long): String? {
        val df = DecimalFormat("0.00")
        val sizeKb = 1024.0f
        val sizeMb = sizeKb * sizeKb
        val sizeGb = sizeMb * sizeKb
        val sizeTerra = sizeGb * sizeKb
        return when {
            size < sizeMb -> {
                df.format(java.lang.Double.valueOf((size / sizeKb).toDouble())) + " KB"
            }
            size < sizeGb -> {
                df.format(java.lang.Double.valueOf((size / sizeMb).toDouble())) + " MB"
            }
            size < sizeTerra -> {
                df.format(java.lang.Double.valueOf((size / sizeGb).toDouble())) + " GB"
            }
            else -> ""
        }
    }

    @SuppressLint("DefaultLocale")
    fun getDurationBase(context: Context, uriOfFile: String): String {
        var duration = 0
        try {
            val mp: MediaPlayer = MediaPlayer.create(context, Uri.parse(uriOfFile))
            duration = mp.duration
            mp.release()
        } catch (e: NullPointerException) {
            e.printStackTrace()
        } catch (e1: IllegalStateException) {
            e1.printStackTrace()
        }
        if (TimeUnit.MILLISECONDS.toMinutes(duration.toLong()) < 10 && TimeUnit.MILLISECONDS.toSeconds(
                duration.toLong()
            ) -
            TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration.toLong())) < 10
        ) {
            return java.lang.String.format(
                return String.format(
                    "0%d:0%d",
                    TimeUnit.MILLISECONDS.toMinutes(duration.toLong()),
                    TimeUnit.MILLISECONDS.toSeconds(duration.toLong()) -
                            TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration.toLong()))
                )
            )
        } else if (TimeUnit.MILLISECONDS.toMinutes(duration.toLong()) < 10 && TimeUnit.MILLISECONDS.toSeconds(
                duration.toLong()
            ) -
            TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration.toLong())) > 10
        ) {
            return java.lang.String.format(
                return String.format(
                    "0%d:%d",
                    TimeUnit.MILLISECONDS.toMinutes(duration.toLong()),
                    TimeUnit.MILLISECONDS.toSeconds(duration.toLong()) -
                            TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration.toLong()))
                )
            )
        } else if (TimeUnit.MILLISECONDS.toMinutes(duration.toLong()) > 10 && TimeUnit.MILLISECONDS.toSeconds(
                duration.toLong()
            ) -
            TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration.toLong())) < 10
        ) {
            return java.lang.String.format(
                return String.format(
                    "%d:0%d",
                    TimeUnit.MILLISECONDS.toMinutes(duration.toLong()),
                    TimeUnit.MILLISECONDS.toSeconds(duration.toLong()) -
                            TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration.toLong()))
                )
            )
        } else {
            return java.lang.String.format(
                return String.format(
                    "%d:%d",
                    TimeUnit.MILLISECONDS.toMinutes(duration.toLong()),
                    TimeUnit.MILLISECONDS.toSeconds(duration.toLong()) -
                            TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration.toLong()))
                )
            )
        }
    }

    @SuppressLint("SimpleDateFormat")
    fun convertLongToDate(time: Long): String {
        val date = Date(time)
        val format = SimpleDateFormat("yyyy-MM-dd")
        return format.format(date)
    }
}