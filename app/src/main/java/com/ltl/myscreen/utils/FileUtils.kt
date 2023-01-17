package com.ltl.myscreen.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.media.MediaMetadataRetriever.*
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.core.app.ShareCompat
import androidx.core.content.FileProvider
import java.io.File
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.log10
import kotlin.math.min
import kotlin.math.pow

object FileUtils {
    const val MINE_TYPE_VIDEO = "video/*"
    const val MINE_TYPE_IMAGE = "image/*"

    const val FILE_PDF = 1
    const val FILE_DOC = 2
    const val FILE_EXCEL = 3
    const val FILE_PPT = 4

    fun getFolderDir(): File {
        val dir: File = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    .toString() +
                        "/" + Constants.FOLDER_SAVE
            )
        } else {
            File(Environment.getExternalStorageDirectory().toString() + "/" + Constants.FOLDER_SAVE)
        }
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getAppFolderPath(): String {
        return getFolderDir().absolutePath
    }

    fun createVideoThumbnail(context: Context, path: String?): Bitmap? {
        var mediaMetadataRetriever: MediaMetadataRetriever? = null
        var bitmap: Bitmap? = null
        try {
            mediaMetadataRetriever = MediaMetadataRetriever()
            mediaMetadataRetriever.setDataSource(context, Uri.parse(path))
            bitmap = mediaMetadataRetriever.getFrameAtTime(
                1000,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
            )
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            return null
        } finally {
            mediaMetadataRetriever?.release()
        }
        return bitmap
    }

    fun getVideoId(file: File, context: Context): Long {
        var projection = arrayOfNulls<String>(0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            projection = arrayOf(
                MediaStore.Images.Media._ID, MediaStore.Images.Media.BUCKET_ID,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME, MediaStore.Images.Media.DATA
            )
        }
        val cursor: Cursor? = context.contentResolver.query(
            MediaStore.Video.Media.getContentUri("external"),
            projection,
            MediaStore.Images.Media.DATA + "=? ", arrayOf(file.path), null
        )
        if (cursor != null && cursor.moveToNext()) {
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val id = cursor.getInt(idColumn)
            cursor.close()
            return id.toLong()
        }
        return -1
    }

    fun getVideoDuration(context: Context, videoFile: File): Long {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, Uri.fromFile(videoFile))
        val time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
        retriever.release()
        return time?.toLong()?.div(1000) ?: 0
    }

    fun formatDuration(allSeconds: Long): String {
        val allMinutes: Int
        val seconds: Byte
        val minutes: Byte
        val hours: Byte
        return if (allSeconds >= 60) {
            allMinutes = (allSeconds / 60).toInt()
            seconds = (allSeconds % 60).toByte()
            if (allMinutes >= 60) {
                hours = (allMinutes / 60).toByte()
                minutes = (allMinutes % 60).toByte()
                String.format(
                    Locale.US,
                    "%02d:%02d:" + formatSeconds(seconds),
                    hours,
                    minutes,
                    seconds
                )
            } else String.format(
                Locale.US,
                "%02d:" + formatSeconds(seconds),
                allMinutes,
                seconds
            )
        } else String.format(
            Locale.US,
            "00:" + formatSeconds(allSeconds.toByte()),
            allSeconds
        )
    }

    private fun formatSeconds(seconds: Byte): String {
        return if (seconds < 10) "0%d" else "%d"
    }



    fun deletePhoto(path: String, context: Context): Boolean {
        val file = File(path)
       if (file.exists()) {
           return if (file.delete()) {
               MediaScannerConnection.scanFile(
                   context,
                   arrayOf(Environment.getExternalStorageDirectory().toString()),
                   null
               ) { _, _ ->

               }
               true
           } else {
               false
           }
        } else {
            return false
       }
    }


    //Create temporary file of audio and video before merge
    fun createInternalFileDir(context: Context, fileExtension: String): File? {
        val fileParentDirectory: String = context.cacheDir.absolutePath
        val timestamp = SimpleDateFormat("dd-MM-yyyy-hh-mm-ss", Locale.US).format(Date())
        val fileName = "recording$timestamp.$fileExtension"
        return File(fileParentDirectory, fileName)
    }

    fun createExternalFile(fileExtension: String): File {
        val audioCapturesDirectory = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "/ScreenRecorder"
        )
        if (!audioCapturesDirectory.exists()) {
            audioCapturesDirectory.mkdirs()
        }
        val timestamp = SimpleDateFormat("dd-MM-yyyy-hh-mm-ss", Locale.US).format(Date())
        val fileName = "recording$timestamp.$fileExtension"
        return File(audioCapturesDirectory.absolutePath + "/" + fileName)
    }

    fun getResolutionVideo(context: Context, path: String): Pair<Int, Int>? {
        val file = File(path)
        return file.getMediaDimensions(context)
    }

    private fun File.getMediaDimensions(context: Context): Pair<Int, Int>? {
        if (!exists()) return null
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, Uri.parse(absolutePath))

        val width =
            retriever.extractMetadata(METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: return null
        val height =
            retriever.extractMetadata(METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: return null
        retriever.release()
        return Pair(width, height)
    }

    fun getFileSize(size: Long): String {
        if (size <= 0)
            return "0"

        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (log10(size.toDouble()) / log10(1024.0)).toInt()

        return DecimalFormat("#,##0.#").format(
            size / 1024.0.pow(digitGroups.toDouble())
        ) + " " + units[digitGroups]
    }

    fun getBitFrame(context: Context, pathVideo: String, frame: Int): Double {
        val (width, height) = getResolutionVideo(context, pathVideo)!!
        val file = File(pathVideo)
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, Uri.parse(pathVideo))
        val duration = retriever.extractMetadata(METADATA_KEY_DURATION)?.toIntOrNull() ?: 1
        val resolution = getResolutionValue(min(width, height))
        return (file.length() * 8) / (resolution * frame * (duration / 1000)).toDouble()
    }

    fun getFileSizeWithCompress(
        context: Context,
        pathVideo: String,
        resolution: Int,
        frame: Int,
        bitFrame: Double
    ): String {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, Uri.parse(pathVideo))
        val duration = retriever.extractMetadata(METADATA_KEY_DURATION)?.toIntOrNull() ?: 1
        val resolutionValue = getResolutionValue(resolution)
        val fileSize = (resolutionValue * frame * bitFrame * (duration / 1000)) / 8
        return getFileSize(fileSize.toLong())
    }

    fun getResolutionValidate(width: Int, height: Int): Int {
        return if (min(width, height) >= 1440) {
            Constants.RESOLUTION_1440P
        } else if (min(width, height) in 1080..1439) {
            Constants.RESOLUTION_1080P
        } else if (min(width, height) in 720..1079) {
            Constants.RESOLUTION_720P
        } else if (min(width, height) in 540..719) {
            Constants.RESOLUTION_540P
        } else if (min(width, height) in 480..539) {
            Constants.RESOLUTION_480P
        } else if (min(width, height) in 360..479) {
            Constants.RESOLUTION_360P
        } else if (min(width, height) in 240..359) {
            Constants.RESOLUTION_240P
        } else {
            Constants.RESOLUTION_720P
        }
    }

    private fun getResolutionValue(resolution: Int): Int {
        var resolutionValue = 1
        if (resolution >= 1440) {
            resolutionValue = 1440 * 2560
        } else if (resolution in 1080..1439) {
            resolutionValue = 1080 * 1920
        } else if (resolution in 720..1079) {
            resolutionValue = 1280 * 720
        } else if (resolution in 540..719) {
            resolutionValue = 960 * 540
        } else if (resolution in 480..539) {
            resolutionValue = 858 * 480
        } else if (resolution in 360..479) {
            resolutionValue = 280 * 360
        } else if (resolution in 240..359) {
            resolutionValue = 352 * 240
        }
        return resolutionValue
    }


    fun  isDocumentFile(path: String):Boolean{
        return if (path.endsWith(".txt")) {
            true
        } else if (path.endsWith(".ppt") || path.endsWith(".pptx")) {
            true
        } else if (path.endsWith(".xls") || path.endsWith(".xlsx") || path.endsWith(".xlsm")) {
            true
        } else if (path.endsWith(".pdf") ||path.endsWith(".PDF")  ) {
            true
        } else path.endsWith(".doc") || path.endsWith(".docx")

    }

    fun isTxtFile(path:String):Boolean{
        return   (path.endsWith(".txt"))||path.endsWith(".doc") || path.endsWith(".docx")
    }
    fun isPPTFile(path:String):Boolean{
        return (path.endsWith(".ppt") || path.endsWith(".pptx"))
    }
    fun isXLSFile(path:String):Boolean{
        return (path.endsWith(".xls") || path.endsWith(".xlsx") || path.endsWith(".xlsm"))
    }
    fun isPDFFile(path:String):Boolean{
        return (path.endsWith(".pdf") ||path.endsWith(".PDF")  )
    }
}