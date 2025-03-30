package com.mediasdk.selectmedia.utils

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.text.TextUtils
import android.util.Size
import com.mediasdk.selectmedia.R
import com.mediasdk.selectmedia.model.MediaFolder
import com.mediasdk.selectmedia.model.StorageMedia
import kotlinx.coroutines.*
import java.io.File


class StorageDataSource private constructor() {
    private var listOfMediaFolder = mutableListOf<MediaFolder>()

    private object Holder {
        val INSTANCE = StorageDataSource()
    }

    companion object {
        @JvmStatic
        fun getInstance(): StorageDataSource {
            return Holder.INSTANCE
        }
    }


    @OptIn(DelicateCoroutinesApi::class)
    fun init(context: Context) {
        GlobalScope.launch(Dispatchers.IO) {
            val listVideo = async {
                queryVideoFromStorage(context)
            }
            val listImage = async(Dispatchers.IO) {
                queryImageFromStorage(context)
            }
            mergeFolderMedia(context, listVideo.await(), listImage.await())
        }
    }

    fun getAllMediaFolder(): MutableList<MediaFolder> {
        return listOfMediaFolder
    }

    fun mergeFolderMedia(
        context: Context,
        listVideo: MutableList<StorageMedia>,
        listImage: MutableList<StorageMedia>
    ) {
        val result = mutableListOf<MediaFolder>()
        val listMedia = mutableListOf<StorageMedia>()
        listMedia.addAll(listVideo)
        listMedia.addAll(listImage)

        val hashMapFolder = HashMap<String, MediaFolder>()
        listMedia.sortWith { media1, media2 -> ((media2.id - media1.id).toInt()) }

        listMedia.forEach { media ->
            if (!hashMapFolder.containsKey(media.bucketId)) {
                val list = mutableListOf<StorageMedia>()
                list.add(media)
                val folder = MediaFolder(id = media.bucketId, name = media.bucketName, list)
                hashMapFolder[media.bucketId] = folder
            } else {
                val folder = hashMapFolder[media.bucketId]
                folder?.medias?.add(media)
            }
        }

        if (listMedia.isNotEmpty()) {
            val recentFolderName = context.getString(R.string.folder_name_recent)
            result.add(0, MediaFolder(recentFolderName, recentFolderName, listMedia))
        }

        val setHashmap: Set<Map.Entry<String, MediaFolder>> = hashMapFolder.entries
        for ((_, folder) in setHashmap) {
            folder.medias.sortWith { media1, media2 -> ((media2.id - media1.id).toInt()) }
            result.add(folder)
        }

        listOfMediaFolder = result
    }

    fun queryVideoFromStorage(context: Context): MutableList<StorageMedia> {
        val allMedias = mutableListOf<StorageMedia>()
        val projection = arrayOf(
            MediaStore.Video.Media.BUCKET_ID,
            MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.SIZE,
        )
        val collection: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }
        try {
            context.contentResolver.query(collection, projection, null, null, null)
                .use { cursor ->
                    if (cursor != null) {
                        val bucketIdColumn =
                            cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_ID)
                        val bucketNameColumn =
                            cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                        val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                        val durationColumn =
                            cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                        val widthColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                        val heightColumn =
                            cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                        val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                        while (cursor.moveToNext()) {
                            val id = cursor.getLong(idColumn)
                            val path = cursor.getString(dataColumn)
                            val duration = cursor.getLong(durationColumn)
                            val width = cursor.getLong(widthColumn)
                            val height = cursor.getLong(heightColumn)
                            val size = cursor.getLong(sizeColumn)
                            val bucketId = cursor.getString(bucketIdColumn)
                            var bucketName = cursor.getString(bucketNameColumn)
                            if (TextUtils.isEmpty(bucketName)) bucketName = "Phone storage"

                            if (duration >= 1000 && isFileExisted(path)) {
                                val video = StorageMedia.Builder()
                                    .id(id)
                                    .path(path)
                                    .duration(duration)
                                    .width(width)
                                    .height(height)
                                    .size(size)
                                    .type(MediaType.VIDEO)
                                    .startTrim(0L)
                                    .endTrim(duration)
                                    .bucketId(bucketId)
                                    .bucketName(bucketName)
                                    .build()
                                allMedias.add(video)
                            }
                        }
                    }
                }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return allMedias
    }

    fun queryImageFromStorage(context: Context): MutableList<StorageMedia> {
        val allMedias = mutableListOf<StorageMedia>()
        val projection = arrayOf(
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATA,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.SIZE,
        )
        val collection: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
        try {
            context.contentResolver.query(collection, projection, null, null, null).use { cursor ->
                if (cursor != null) {
                    val bucketIdColumn =
                        cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
                    val bucketNameColumn =
                        cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                    val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                    val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                    val widthColumn =
                        cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                    val heightColumn =
                        cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                    val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idColumn)
                        val path = cursor.getString(dataColumn)
                        val width = cursor.getLong(widthColumn)
                        val height = cursor.getLong(heightColumn)
                        val size = cursor.getLong(sizeColumn)
                        val bucketId = cursor.getString(bucketIdColumn)
                        var bucketName = cursor.getString(bucketNameColumn)
                        if (TextUtils.isEmpty(bucketName)) bucketName = "Phone storage"

                        /** chỉ đọc vào định dạng .jpg và .png */
                        if (!path.endsWith(".jpg", true) && !path.endsWith(".png", true)) continue
                        if (isFileExisted(path)) {
                            val image = StorageMedia.Builder()
                                .id(id)
                                .path(path)
                                .duration(MediaUtils.DEFAULT_PHOTO_DURATION_ORIGIN)
                                .width(width)
                                .height(height)
                                .size(size)
                                .type(MediaType.IMAGE)
                                .startTrim(0L)
                                .endTrim(MediaUtils.DEFAULT_PHOTO_DURATION_DISPLAY)
                                .bucketId(bucketId)
                                .bucketName(bucketName)
                                .build()
                            allMedias.add(image)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return allMedias
    }


    private fun isFileExisted(filePath: String): Boolean {
        val file = File(filePath)
        return file.exists() && file.length() > 0
    }

    /**
     *
     */
    fun getSizeMediaPath(path: String, type: Int): Size {
        var width = 0
        var height = 0
        if (type == MediaType.VIDEO) {
            val mediaMetadataRetriever = MediaMetadataRetriever()
            mediaMetadataRetriever.setDataSource(path)
            width = mediaMetadataRetriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH
            )?.toInt() ?: 0
            height = mediaMetadataRetriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT
            )?.toInt() ?: 0
            mediaMetadataRetriever.release()
        } else {
            val options = BitmapFactory.Options()
            options.inJustDecodeBounds = true
            BitmapFactory.decodeFile(File(path).absolutePath,options)
            width = options.outWidth
            height = options.outHeight
        }
        return Size(width, height)
    }

}