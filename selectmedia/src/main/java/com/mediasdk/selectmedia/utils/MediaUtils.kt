package com.mediasdk.selectmedia.utils

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.text.TextUtils
import android.text.format.DateUtils
import android.util.Log
import com.apero.common.entities.mergedata.ProjectDataEntity
import com.mediasdk.selectmedia.model.StorageMedia
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlin.math.*

object MediaUtils {
    private const val TAG = "MediaUtils"
    private val THUMBNAIL_SIZE = if (Resources.getSystem().displayMetrics.widthPixels >= 1080) 125 else 100
    private const val THUMBNAIL_FOLDER = "thumbnail"
    private const val THUMBNAIL_TRIM_REPLACE_FOLDER = "thumbnail/replace"
    private const val VIDEO_INCREASED_FRAMES = "video_increased_frame/video30fps"
    private const val VIDEO_INCREASED_FRAMES_NAME = "video_%d.mp4"
    private const val BITMAP_FORMAT_NAME = "bitmap_%d.jpg"
    const val DEFAULT_PHOTO_DURATION_ORIGIN = 300000L
    const val DEFAULT_PHOTO_DURATION_DISPLAY = 3000L
    const val FPS_REQUIRE = 30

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

    fun getListMediaFromIntent(intent: Intent?): MutableList<StorageMedia> {
        val stringExtra = intent?.getStringExtra(MediaConstants.MEDIA_DATA_KEY)
        if (TextUtils.isEmpty(stringExtra)) return mutableListOf()
        return Gson().fromJson(
            stringExtra, object : TypeToken<MutableList<StorageMedia>>() {}.type
        )
    }

    fun getMediaFromIntent(intent: Intent?): StorageMedia? {
        val stringExtra = intent?.getStringExtra(MediaConstants.MEDIA_DATA_KEY)
        if (TextUtils.isEmpty(stringExtra)) return null
        return Gson().fromJson(
            stringExtra,
            object : TypeToken<StorageMedia>() {}.type
        )
    }

    fun getMediaPathFromIntent(intent: Intent?): MutableSet<String> {
        val stringExtra = intent?.getStringExtra(MediaConstants.MEDIA_DATA_KEY)
        if (TextUtils.isEmpty(stringExtra)) return mutableSetOf()
        return Gson().fromJson(
            stringExtra, object : TypeToken<MutableSet<String>>() {}.type
        )
    }

    fun getProjectDataFromIntent(intent: Intent?): ProjectDataEntity? {
        val stringExtra = intent?.getStringExtra(MediaConstants.PROJECT_DATA_KEY)
        Log.e(TAG, "getProjectDataFromIntent: $stringExtra")
        if (TextUtils.isEmpty(stringExtra)) return null
        return Gson().fromJson(
            stringExtra, object : TypeToken<ProjectDataEntity>() {}.type
        )
    }

    fun checkVideoLongerDuration(storageMedia: StorageMedia, duration: Float): Boolean {
        return if (storageMedia.type == MediaType.IMAGE) {
            true
        } else {
            storageMedia.duration >= duration
        }
    }

    fun getFakeThumbnailFromVideo(path: String): MutableList<Bitmap> {
        val mediaMetadataRetriever = MediaMetadataRetriever()
        val listThumbOutput: MutableList<Bitmap> = mutableListOf()

        try {
            mediaMetadataRetriever.setDataSource(path)
            val thumbSize = THUMBNAIL_SIZE.toFloat()
            var totalFrame = 0
            var lastFrameSize = 0f
            val videoDuration = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0

            if (videoDuration > 0) {
                if (videoDuration % 1000 == 0L) {
                    totalFrame = (videoDuration / 1000).toInt()
                } else {
                    totalFrame = (videoDuration / 1000).toInt() + 1
                    lastFrameSize = (videoDuration % 1000).toFloat() / 1000f
                }
            }

            val bitmap = mediaMetadataRetriever.getFrameAtTime(1_000_000L)
            if (bitmap != null) {
                /**
                 * ratio > 0 => horizontal
                 * ratio < 0 => vertical
                 */
                val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
                val bitmapResize = if (ratio > 1f) {
                    resizeBitmap(bitmap, thumbSize * ratio, thumbSize)
                } else {
                    resizeBitmap(bitmap, thumbSize, thumbSize / ratio)
                }

                val bitmapCrop = centerCropBitmap(bitmapResize)
                for (index in 0 until totalFrame) {
                    if (index == totalFrame - 1 && lastFrameSize != 0f) {
                        val bitmapLast = Bitmap.createBitmap(
                            bitmapCrop,
                            0,
                            0,
                            (bitmapCrop.width.toFloat() * lastFrameSize).roundToInt(),
                            bitmapCrop.height
                        )
                        listThumbOutput.add(bitmapLast)
                    } else {
                        listThumbOutput.add(bitmapCrop)
                    }
                }
            }
        } catch (e : java.lang.Exception) {
            e.printStackTrace()
        } finally {
            mediaMetadataRetriever.release()
        }
        return listThumbOutput
    }

    fun getListThumbnailFromImage(imagePath: String, context: Context): MutableList<Bitmap> {
        val listThumbOutput: MutableList<Bitmap> = mutableListOf()
        val totalFrame = DEFAULT_PHOTO_DURATION_ORIGIN/1000

        val bitmap = try {
            Glide.with(context)
                .asBitmap()
                .load(imagePath)
                .override(200)
                .submit()
                .get()
        } catch (e: java.lang.Exception) {
            getBitmapFromLocalPath(imagePath) ?: Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        }

        if (bitmap != null) {
            val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
            val bitmapResize = if (ratio > 1f) {
                resizeBitmap(bitmap, THUMBNAIL_SIZE.toFloat() * ratio, THUMBNAIL_SIZE.toFloat())
            } else {
                resizeBitmap(bitmap, THUMBNAIL_SIZE.toFloat(), THUMBNAIL_SIZE.toFloat() / ratio)
            }
            val bitmapCrop = centerCropBitmap(bitmapResize)

            for (i in 0 until totalFrame) {
                listThumbOutput.add(bitmapCrop)
            }
        }
        return listThumbOutput
    }

    fun resizeBitmap(bitmap: Bitmap, newWidth: Float, newHeight: Float): Bitmap {
        val bitmapOrigin = bitmap.copy(bitmap.config, false)
        return if (newWidth > 0f && newHeight > 0f) {
            val width = bitmapOrigin.width.toFloat()
            val height = bitmapOrigin.height.toFloat()
            val scaleWidth = newWidth / width
            val scaleHeight = newHeight / height
            val matrix = Matrix()
            matrix.postScale(scaleWidth, scaleHeight)
            Bitmap.createBitmap(bitmapOrigin, 0, 0, width.toInt(), height.toInt(), matrix, true)
        } else {
            bitmap
        }
    }

    fun centerCropBitmap(bitmapOrigin: Bitmap): Bitmap {
        val bitmapOutput: Bitmap
        if (bitmapOrigin.width >= bitmapOrigin.height) {
            bitmapOutput = Bitmap.createBitmap(
                bitmapOrigin,
                bitmapOrigin.width / 2 - bitmapOrigin.height / 2,
                0,
                bitmapOrigin.height,
                bitmapOrigin.height
            )

        } else {
            bitmapOutput = Bitmap.createBitmap(
                bitmapOrigin,
                0,
                bitmapOrigin.height / 2 - bitmapOrigin.width / 2,
                bitmapOrigin.width,
                bitmapOrigin.width
            )
        }
        return bitmapOutput
    }

    private fun getBitmapFromLocalPath(filePath: String): Bitmap? {
        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeFile(filePath, options)
        val scaleByHeight: Boolean =
            abs(options.outHeight - 100) >= abs(options.outWidth - 100)
        if (options.outHeight * options.outWidth * 2 >= 16384) {
            val sampleSize: Double =
                if (scaleByHeight) options.outHeight / 100.0 else options.outWidth / 100.0
            options.inSampleSize = 2.0.pow(
                floor(
                    ln(sampleSize) / ln(2.0)
                )
            ).toInt()
        }
        options.inJustDecodeBounds = false
        options.inTempStorage = ByteArray(512)
        return BitmapFactory.decodeFile(filePath, options)
    }

    public fun rotationVideoFromMetaData(path: String): Float {
        var rotation = 0f
        try {
            val mediaMetadataRetriever = MediaMetadataRetriever()
            mediaMetadataRetriever.setDataSource(path)
            mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                ?.let {
                    rotation = it.toFloat()
                }
        } catch (e: Exception) {
            rotation = 0f
        }
        return rotation
    }

    public fun rotationImageFromMetaData(path: String): Float {
        val rotation = try {
            val exif = ExifInterface(path)
            when (exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (e: Exception) {
            0f
        }
        return rotation
    }
}