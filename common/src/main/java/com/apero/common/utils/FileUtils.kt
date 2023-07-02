package com.apero.common.utils

import android.content.Context
import android.media.MediaMetadataRetriever
import android.util.Log
import okhttp3.ResponseBody
import java.io.*
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream


object FileUtils {
    const val CONFIG_FONT_FILE_NAME = "font.json"
    private const val AUDIO_DOWNLOADED_FOLDER_NAME = "audio_downloaded"
    private const val FONT_DOWNLOADED_FOLDER_NAME = "fonts"
    private const val AUDIO_EXTRACTED_FOLDER_NAME = "audio_extracted"
    private const val FILTER_LUT_FOLDER_NAME = "filter_lut"
    private const val EFFECT_FOLDER_NAME = "effects/overlays"
    private const val THUMBNAIL_PROJECT_FOLDER_NAME = "thumbnail"
    private const val AUDIO_EXTRACTED_FILE_NAME = "Extracted_%s.mp3"
    private const val PATH_TEMPLATE_RESOURCE = "resource"
    private const val DATE_FORMAT = "yyyyMMdd_HHmmss"

    fun checkFileExisted(path: String): Boolean {
        return File(path).exists()
    }

    fun getAudioDownloadedFolder(context: Context): File {
        return File("${context.filesDir}/$AUDIO_DOWNLOADED_FOLDER_NAME")
    }

    fun checkAudioFileDownloaded(context: Context, audioId: String): Boolean {
        return File("${getAudioDownloadedFolder(context)}/${audioId}.mp3").exists()
    }

    fun getFilePathAudioDownloaded(context: Context, audioId: String): String {
        return File("${getAudioDownloadedFolder(context)}/${audioId}.mp3").toString()
    }

    // Folder all data template
    fun getFileTemplateFolder(context: Context): String {
        return "${context.filesDir}/template/"
    }

    // Folder data template after unzip
    fun getFileTemplateFolderZip(context: Context,zipName:String): String {
        return "${context.filesDir}/template/$zipName"
    }

    fun getFontDownloadedFolder(context: Context): File {
        return File("${context.filesDir}/$FONT_DOWNLOADED_FOLDER_NAME")
    }

    fun getAudioExtractedFolder(context: Context): File {
        return File("${context.filesDir}/$AUDIO_EXTRACTED_FOLDER_NAME")
    }

    private fun getFilterLutFolder(context: Context): File {
        val filterLutFolder = File("${context.filesDir}/$FILTER_LUT_FOLDER_NAME")
        if (!filterLutFolder.exists()) filterLutFolder.mkdirs()
        return filterLutFolder
    }

    fun getFilterFile(context: Context, fileSource: String): File {
        return File(getFilterLutFolder(context), fileSource.substringAfterLast("/"))
    }

    fun filterExists(context: Context, fileSource: String): Boolean {
        return getFilterFile(context, fileSource).exists()
    }

    private fun getEffectFolder(context: Context): File {
        val effectFolder = File("${context.filesDir}/$EFFECT_FOLDER_NAME")
        if (!effectFolder.exists()) effectFolder.mkdirs()
        return effectFolder
    }

    fun getEffectFile(context: Context, fileSource: String?): File {
        return File(getEffectFolder(context), fileSource?.substringAfterLast("/") ?: "")
    }

    fun effectExists(context: Context, fileSource: String?): Boolean {
        if (fileSource == null) return false
        return getEffectFile(context, fileSource).exists()
    }

    fun getProjectThumbnailPath(context: Context, projectId: String): String {
        val fileParent = File("${context.filesDir}/$THUMBNAIL_PROJECT_FOLDER_NAME")
        if (!fileParent.exists()) fileParent.mkdir()
        return File(fileParent, "$projectId.png").absolutePath
    }

    fun createNewAudioExtractFile(context: Context): File {
        val file = getAudioExtractedFolder(context)
        if (!file.exists()) file.mkdirs()
        return File(
            file, String.format(
                AUDIO_EXTRACTED_FILE_NAME, SimpleDateFormat(
                    DATE_FORMAT, Locale.US
                ).format(System.currentTimeMillis())
            )
        )
    }

    fun deleteFile(path: String) {
        val file = File(path)
        if (file.exists()) file.delete()
    }

    fun getDurationFile(file: File): Long {
        var time: String? = null
        try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(file.path)
            time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            retriever.release()
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        var durationVideo = 0L
        if (time != null) {
            durationVideo = time.toLong()
        }
        return durationVideo
    }

    fun saveFileFromResponseBody(
        body: ResponseBody, pathFile: String, onComplete: (isSuccess: Boolean) -> Unit
    ) {
        try {
            val fileInputStream = body.byteStream()
            val os = FileOutputStream(pathFile)
            val buffer = ByteArray(1024)
            var read: Int
            while (fileInputStream.read(buffer).also { read = it } != -1) {
                os.write(buffer, 0, read)
            }
            fileInputStream.close()
            // write the output file
            os.flush()
            os.close()
            onComplete(true)
        } catch (e: Exception) {
            onComplete(false)
            e.printStackTrace()
        }
    }


    @Throws(IOException::class)
    fun unzip(zipFile: File?, targetDirectory: File?, deleteFileZip: Boolean): Boolean {
//        if (targetDirectory!=null && targetDirectory.exists()){
//            AppLog.d("Unzip file exists == ${targetDirectory.path}")
//            return true
//        }
        val BUFFER_SIZE = 8192
        var size: Int
        val buffer = ByteArray(BUFFER_SIZE)
        var location = targetDirectory!!.path
        try {
            if (!location.endsWith(File.separator)) {
                location += File.separator
            }
            val f = File(location)
            if (!f.isDirectory) {
                f.mkdirs()
            }
            val zin = ZipInputStream(BufferedInputStream(FileInputStream(zipFile), BUFFER_SIZE))
            try {
                var ze: ZipEntry? = null
                while (zin.nextEntry.also { ze = it } != null) {
                    val path: String = location + ze!!.name
                    val unzipFile = File(path)
                    if (ze!!.isDirectory) {
                        if (!unzipFile.isDirectory) {
                            unzipFile.mkdirs()
                        }
                    } else {
                        // check for and create parent directories if they don't exist
                        val parentDir = unzipFile.parentFile
                        if (null != parentDir) {
                            if (!parentDir.isDirectory) {
                                parentDir.mkdirs()
                            }
                        }

                        // unzip the file
                        val out = FileOutputStream(unzipFile, false)
                        val fout = BufferedOutputStream(out, BUFFER_SIZE)
                        try {
                            while (zin.read(buffer, 0, BUFFER_SIZE).also { size = it } != -1) {
                                fout.write(buffer, 0, size)
                            }
                            zin.closeEntry()
                        } catch (e: java.lang.Exception) {
                            e.printStackTrace()
                            Log.e("Unzip", "unzip file fail")
                            return false
                        } finally {
                            fout.flush()
                            fout.close()
                        }
                    }
                }
            } finally {
                zin.close()
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            Log.e("Unzip", "unzip file fail")
            return false
        }
        if (deleteFileZip) {
            zipFile?.delete()
        }
        return true
    }

    fun readFileJson(file: File): String {
        try {
            val stream = FileInputStream(file)
            var jsonStr: String = ""
            try {
                val fc: FileChannel = stream.getChannel()
                val bb: MappedByteBuffer = fc.map(FileChannel.MapMode.READ_ONLY, 0, fc.size())
                jsonStr = Charset.defaultCharset().decode(bb).toString()
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            } finally {
                stream.close()
            }
            return jsonStr
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }
    }
}