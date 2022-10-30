package com.ltl.myscreen.ui.viewmodel

import android.content.Context
import android.database.MergeCursor
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltl.myscreen.model.Video
import com.ltl.myscreen.utils.Constant.KILOBYTE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.*
import kotlin.collections.ArrayList


class VideoViewModel : ViewModel() {
    val TAG = "VideoViewModel"
    val listVideoLiveData = MutableLiveData<ArrayList<Video>>()

    fun queryAllSavedRecordVideo(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            /*         val selection = MediaStore.Video.Media.DATA
                     val projection = arrayOf(
                         MediaStore.Video.Media._ID,
                         MediaStore.Video.Media.DATA,
                         MediaStore.Video.Media.DISPLAY_NAME,
                         MediaStore.Video.Media.DATE_MODIFIED,
                         MediaStore.Video.Media.DURATION,
                         MediaStore.Video.Media.SIZE,
                     )
                     val queryUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                         MediaStore.Video.Media.EXTERNAL_CONTENT_URI
         //                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
                     } else {
                         MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                     }
                     context.contentResolver.query(
                         queryUri,
                         projection,
                         selection,
                         null,
                         MediaStore.Video.Media.DATE_MODIFIED + " DESC"
                     ).use { videoCursor ->
                         if (videoCursor != null) {
                             val listVideo = ArrayList<Video>()
                             val idColumn = videoCursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                             val displayNameColumn =
                                 videoCursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                             val dataColumn = videoCursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                             val durationColumn =
                                 videoCursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                             while (videoCursor.moveToNext()) {
                                 val path = videoCursor.getString(dataColumn)
                                 val file = File(path)
                                 val video = Video(
                                     videoCursor.getLong(idColumn),
                                     videoCursor.getString(displayNameColumn),
                                     path = path,
                                     file = file,
                                     duration = videoCursor.getLong(durationColumn)/ 1000,
                                     lastModified = file.lastModified()/1000,
                                     originalSize = file.length()* 1f / (1000 * KILOBYTE)
                                 )
                                 if (video.lastModified!! > 0 && video.originalSize > 0) {
                                     listVideo.add(video)
                                 }
                                 Log.d(TAG, "Get saved video by MediaStore: $video")
                             }
                             listVideoLiveData.postValue(listVideo)
                             Log.d(TAG, "Saved video list size: ${listVideo.size}")
                         }
                     }*/
            val files: ArrayList<Video> = ArrayList()
//            val columns = arrayOf(
//                MediaStore.Images.Media.DATA,
//                MediaStore.Images.Media.DATE_ADDED,
//                MediaStore.Images.Media.BUCKET_ID,
//                MediaStore.Images.Media.BUCKET_DISPLAY_NAME
//            )
            val columns = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DATE_MODIFIED,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE,
            )
            val videoCursor = MergeCursor(
                arrayOf(
                    context.contentResolver.query(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        columns,
                        null,
                        null,
                        null
                    ),
                    context.contentResolver.query(
                        MediaStore.Video.Media.INTERNAL_CONTENT_URI,
                        columns,
                        null,
                        null,
                        null
                    )
                )
            )
            videoCursor.moveToFirst()
            files.clear()
            val listVideo = ArrayList<Video>()
            val idColumn = videoCursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val displayNameColumn =
                videoCursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val dataColumn = videoCursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            val durationColumn =
                videoCursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            while (!videoCursor.isAfterLast) {
                /*       var path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA))
                       val lastPoint = path.lastIndexOf(".")
                       path = path.substring(0, lastPoint) + path.substring(lastPoint)
                           .lowercase(Locale.getDefault())
                       Log.d(TAG, "Saved video list size: $path")
                       files.add(File(path))
                       cursor.moveToNext()*/
                val path = videoCursor.getString(dataColumn)
                val file = File(path)
                val video = Video(
                    videoCursor.getLong(idColumn),
                    videoCursor.getString(displayNameColumn),
                    path = path,
                    file = file,
                    duration = videoCursor.getLong(durationColumn) / 1000,
                    lastModified = file.lastModified() / 1000,
                    originalSize = file.length() * 1f / (1000 * KILOBYTE)
                )
                if (video.lastModified!! > 0 && video.originalSize > 0) {
                    files.add(video)
                }
                videoCursor.moveToNext()
                Log.d(TAG, "Get saved video by MediaStore: $video")
            }
            listVideoLiveData.postValue(files)
            Log.d(TAG, "Saved video list size: ${files.size}")
        }

    }
}