package com.mediasdk.selectmedia.replace

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mediasdk.selectmedia.model.StorageMedia
import com.mediasdk.selectmedia.utils.MediaUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class TrimReplaceViewModel : ViewModel() {
    private val TAG = "TrimReplaceViewModel"
    val bitmapList = MutableLiveData<MutableList<Bitmap>>()
    var storageVideo: StorageMedia? = null
    private var timePerThumbnail: Float = 0f
    private var widthOfThumbnail: Float = 0f

    fun getThumbnailData(
        storageVideo: StorageMedia, timePerThumbnail: Float, widthOfThumbnail: Float
    ) {
        this.timePerThumbnail = timePerThumbnail
        this.widthOfThumbnail = widthOfThumbnail
        viewModelScope.launch(Dispatchers.IO) {
            getFakeThumbnailForVideo(storageVideo, timePerThumbnail, widthOfThumbnail)
        }
    }

    private fun getFakeThumbnailForVideo(
        storageVideo: StorageMedia, timePerThumbnail: Float, widthOfThumbnail: Float
    ) {
        val listThumbOutput = mutableListOf<Bitmap>()
        val mediaMetadataRetriever = MediaMetadataRetriever()
        mediaMetadataRetriever.setDataSource(storageVideo.path)
        val bitmap = mediaMetadataRetriever.getFrameAtTime(1_000_000L)
        if (bitmap != null) {
            var totalFrame = (storageVideo.duration / timePerThumbnail).toInt()
            var lastFrameSize = 0f

            if (storageVideo.duration - totalFrame * timePerThumbnail > 0.01) {
                lastFrameSize =
                    (storageVideo.duration - totalFrame * timePerThumbnail) / timePerThumbnail
                totalFrame += 1
            }
            val bitmapCrop = cropBitmap(bitmap, widthOfThumbnail)
            for (index in 0 until totalFrame) {
                if (index == totalFrame - 1 && (bitmapCrop.width.toFloat() * lastFrameSize) > 1.0f) {
                    Log.e(TAG, "getFakeThumbnailForVideo: $totalFrame $lastFrameSize")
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
        mediaMetadataRetriever.release()
        Log.d(TAG, "getFakeThumbnailForVideo: ${listThumbOutput.size}")
        bitmapList.postValue(listThumbOutput)
    }

    private fun cropBitmap(bitmap: Bitmap, widthOfThumbnail: Float): Bitmap {
        val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
        val bitmapResize = if (ratio > 1f) {
            MediaUtils.resizeBitmap(bitmap, widthOfThumbnail * ratio, widthOfThumbnail)
        } else {
            MediaUtils.resizeBitmap(bitmap, widthOfThumbnail, widthOfThumbnail / ratio)
        }
        return MediaUtils.centerCropBitmap(bitmapResize)
    }

    private fun getThumbnailForVideo(
        storageVideo: StorageMedia, timePerThumbnail: Float, widthOfThumbnail: Float
    ) {
        val listThumbOutput = mutableListOf<Bitmap>()
        val mediaMetadataRetriever = MediaMetadataRetriever()
        mediaMetadataRetriever.setDataSource(storageVideo.path)

        var totalFrame = (storageVideo.duration / timePerThumbnail).toInt()
        var lastFrameSize = 0f

        if (storageVideo.duration - totalFrame * timePerThumbnail > 0.01) {
            lastFrameSize =
                (storageVideo.duration - totalFrame * timePerThumbnail) / timePerThumbnail
            totalFrame += 1
        }
        listThumbOutput.addAll(bitmapList.value?.toMutableList() ?: mutableListOf())
        for (index in 0 until totalFrame) {
            val bitmap =
                mediaMetadataRetriever.getFrameAtTime((timePerThumbnail * index * 1_000L).toLong())
            if (bitmap != null) {
                val bitmapCrop = cropBitmap(bitmap, widthOfThumbnail)
                if (index == totalFrame - 1 && (bitmapCrop.width.toFloat() * lastFrameSize) > 1.0f) {
                    Log.e(TAG, "getThumbnailForVideo: $totalFrame $lastFrameSize")
                    val bitmapLast = Bitmap.createBitmap(
                        bitmapCrop,
                        0,
                        0,
                        (bitmapCrop.width.toFloat() * lastFrameSize).roundToInt(),
                        bitmapCrop.height
                    )
                    listThumbOutput[index] = bitmapLast
                } else {
                    listThumbOutput[index] = bitmapCrop
                }
            }
            bitmapList.postValue(listThumbOutput)
        }
        mediaMetadataRetriever.release()
        Log.d(TAG, "getThumbnailForVideo: ${listThumbOutput.size}")
    }

    fun startLazyLoadThumbnail() {
        viewModelScope.launch(Dispatchers.IO) {
            getThumbnailForVideo(storageVideo!!, timePerThumbnail, widthOfThumbnail)
        }
    }
}