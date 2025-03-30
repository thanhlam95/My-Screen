package com.mediasdk.selectmedia.select

import android.content.Context
import android.media.MediaMetadataRetriever
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apero.common.utils.FileUtils
import com.mediasdk.selectmedia.model.MediaFolder
import com.mediasdk.selectmedia.model.StorageMedia
import com.mediasdk.selectmedia.utils.MediaType
import com.mediasdk.selectmedia.utils.MediaUtils
import com.mediasdk.selectmedia.utils.StorageDataSource
 import com.bumptech.glide.Glide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class SelectMediaViewModel : ViewModel() {
    val mediaFolders = MutableLiveData<MutableList<MediaFolder>>()
    val selectedFolder = MutableLiveData<MediaFolder>()
    var listMedia = MutableLiveData<MutableList<StorageMedia>>()
    private var totalMedia = 0

    fun loadMediaFolder(context: Context) {
        val listFolder = StorageDataSource.getInstance().getAllMediaFolder()
        if (listFolder.isEmpty()) {
            reloadMediaFolder(context)
        } else {
            totalMedia = listFolder[0].medias.size
            mediaFolders.value = listFolder
        }
    }

    internal fun reloadMediaFolder(context: Context) {
        viewModelScope.launch((Dispatchers.IO)) {
            val listVideo = async {
                StorageDataSource.getInstance().queryVideoFromStorage(context)
            }
            val listImage = async {
                StorageDataSource.getInstance().queryImageFromStorage(context)
            }
            updateMediaFolder(context, listVideo.await(), listImage.await())
        }
    }

    private fun updateMediaFolder(
        context: Context,
        listVideo: MutableList<StorageMedia>,
        listImage: MutableList<StorageMedia>
    ) {
        if (totalMedia == 0 || totalMedia != listVideo.size + listImage.size) {
            totalMedia = listVideo.size + listImage.size
            StorageDataSource.getInstance()
                .mergeFolderMedia(context, listVideo, listImage)
            mediaFolders.postValue(StorageDataSource.getInstance().getAllMediaFolder())
        }
    }
/*
    fun updateListMedia(context: Context, listMedia: MutableList<StorageMedia>) {
        val mediaMetadataRetriever = MediaMetadataRetriever()
        listMedia.forEach {
            *//** đặt lại width height cho các video không đọc được dữ liệu *//*
            if (it.width == 0L || it.height == 0L) {
                if (it.type == MediaType.VIDEO) {
                    mediaMetadataRetriever.setDataSource(it.path)
                    it.width = mediaMetadataRetriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
                    )?.toLong() ?: 1L
                    it.height = mediaMetadataRetriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
                    )?.toLong() ?: 1L
                } else {
                    try {
                        Glide.with(context).asBitmap().load(it.path).submit().get()?.let { bitmap ->
                            it.width = bitmap.width.toLong()
                            it.height = bitmap.width.toLong()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            *//** xử lý rotation *//*
            val rotation = if (it.type == MediaType.VIDEO) {
                MediaUtils.rotationVideoFromMetaData(it.path)
            } else {
                MediaUtils.rotationImageFromMetaData(it.path)
            }
            it.rotation = rotation

            *//** đổi width height khi rotation là 90 hoặc 270 độ *//*
            if (rotation == 90f || rotation == 270f) {
                val height = it.height
                it.height = it.width
                it.width = height
            }

            *//** tính toán fps cho video *//*
            if (it.type == MediaType.VIDEO) {
                var fps = 30f
                val totalFrame =
                    mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT)
                if (totalFrame == null) {
                    try {
                        val result =
                            FFprobe.execute("-v error -select_streams v -of default=noprint_wrappers=1:nokey=1 -show_entries stream=r_frame_rate ${it.path}")
                        if (result == 0) {
                            val output = Config.getLastCommandOutput()
                            if (!output.isNullOrEmpty()) {
                                val data = output.split("/")
                                fps = data[0].toFloat() / data[1].toFloat()
                            }
                        }
                    } catch (e: Exception) {
                        fps = 30f
                    }
                } else {
                    fps = totalFrame.toFloat() / (it.duration.toFloat() / 1000)
                }
                it.fps = fps
            }
        }
        mediaMetadataRetriever.release()
        this.listMedia.postValue(listMedia)
    }

    fun extractAudioFromVideo(context: Context, videoPath: String, onComplete: (String?) -> Unit) {
        val audioPath = FileUtils.createNewAudioExtractFile(context).path
        val cmd = arrayOf("-i", videoPath, "-q:a", "-0", "-map", "a", audioPath)
        FFmpegAsyncUtils().setCallback(object : FFmpegExecuteCallback {
            override fun onFFmpegStart() {
            }

            override fun onFFmpegSucceed(executeOutput: String?) {
                onComplete(audioPath)
            }

            override fun onFFmpegFailed(executeOutput: String?) {
                onComplete(null)
            }

            override fun onFFmpegProgress(progress: Int?) {
            }

            override fun onFFmpegCancel() {
            }
        }).execute(cmd)
    }*/
}