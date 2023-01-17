package com.apero.androidreader.utils

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.RequiresApi
import com.apero.androidreader.model.FileItemInfo
import java.io.File
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributeView
import java.nio.file.attribute.BasicFileAttributes

object FileUtils {
    private const val TAG = "AperoFileUtils"
    private val TEXT_FILE_EXTENSIONS = listOf("txt")

    private val PDF_FILE_EXTENSIONS = listOf("pdf")

    private val DOC_FILE_EXTENSIONS = listOf("doc", "docx")

    private val EXCEL_FILE_EXTENSIONS = listOf("xls", "xlsx", "xlsm")

    private val POWERPOINT_FILE_EXTENSIONS = listOf("ppt", "pptx")

    fun loadFileFromStorage(context: Context, page: Int, limit: Int): List<FileItemInfo> {
        val uri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Files.getContentUri("external")
        }
        val listOfAllFile = mutableListOf<FileItemInfo>()
        try {
            val projection = arrayOf(MediaStore.Files.FileColumns._ID)
            val whereCondition = "(${MediaStore.Files.FileColumns.DATA} LIKE ? " +
                    "OR ${MediaStore.Files.FileColumns.DATA} LIKE ? " +
                    "OR ${MediaStore.Files.FileColumns.DATA} LIKE ? " +
                    "OR ${MediaStore.Files.FileColumns.DATA} LIKE ? " +
                    "OR ${MediaStore.Files.FileColumns.DATA} LIKE ? " +
                    "OR ${MediaStore.Files.FileColumns.DATA} LIKE ? " +
                    "OR ${MediaStore.Files.FileColumns.DATA} LIKE ? " +
                    "OR ${MediaStore.Files.FileColumns.DATA} LIKE ? " +
                    "OR ${MediaStore.Files.FileColumns.DATA} LIKE ?) " +
                    "AND ${MediaStore.Files.FileColumns.SIZE} > 0"
            val selectionArgs = arrayOf(
                "%.txt",
                "%.pdf",
                "%.doc", "%.docx",
                "%.xls", "%.xlsx", "%.xlsm",
                "%.ppt", "%.pptx"
            )
            createCursor(
                contentResolver = context.contentResolver,
                collection = uri,
                projection = projection,
                whereCondition = whereCondition,
                selectionArgs = selectionArgs,
                orderBy = MediaStore.Files.FileColumns.DISPLAY_NAME,
                orderAscending = true,
                limit = limit,
                offset = page * limit
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val columnIndexId =
                        cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                    val intent = Intent()
                    intent.data = ContentUris.withAppendedId(uri, cursor.getLong(columnIndexId))
                    val file = File(RealPathUtil.getPathFromData(context, intent))
                    val fileItemInfo = FileItemInfo()
                    fileItemInfo.name = file.name
                    fileItemInfo.path = file.path
                    fileItemInfo.createdTime = getTimeFile(file.path, true)
                    fileItemInfo.accessedTime = getTimeFile(file.path, false)
                    listOfAllFile.add(fileItemInfo)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "loadFileFromStorage: ", e)
        }
        return listOfAllFile
    }

    fun getTypeFile(nameFile: String): String {
        val mimeType = nameFile.substring(nameFile.lastIndexOf(".") + 1)
        return if (PDF_FILE_EXTENSIONS.contains(mimeType)) {
            ReaderUtils.FILE_PDF
        } else if (DOC_FILE_EXTENSIONS.contains(mimeType)) {
            ReaderUtils.FILE_DOC
        } else if (EXCEL_FILE_EXTENSIONS.contains(mimeType)) {
            ReaderUtils.FILE_EXCEL
        } else if (POWERPOINT_FILE_EXTENSIONS.contains(mimeType)) {
            ReaderUtils.FILE_PPT
        } else if (TEXT_FILE_EXTENSIONS.contains(mimeType)) {
            ReaderUtils.FILE_TXT
        } else {
            ReaderUtils.FILE_NONE
        }
    }

    fun getExtFileFromMimeType(mimeType: String): String {
        return when (mimeType) {
            "application/pdf" -> ".pdf"
            "application/msword" -> ".doc"
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> ".docx"
            "application/vnd.openxmlformats-officedocument.wordprocessingml.template" -> ".dotx"
            "application/vnd.ms-word.document.macroEnabled.12" -> ".docm"
            "application/vnd.ms-word.template.macroEnabled.12" -> ".dotm"
            "application/vnd.ms-excel" -> ".xls"
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" -> ".xlsx"
            "application/vnd.openxmlformats-officedocument.spreadsheetml.template" -> ".xltx"
            "application/vnd.ms-excel.sheet.macroEnabled.12" -> ".xlsm"
            "application/vnd.ms-excel.template.macroEnabled.12" -> ".xltm"
            "application/vnd.ms-excel.addin.macroEnabled.12" -> ".xlam"
            "application/vnd.ms-excel.sheet.binary.macroEnabled.12" -> ".xlsb"
            "application/vnd.ms-powerpoint" -> ".ppt"
            "application/vnd.openxmlformats-officedocument.presentationml.presentation" -> ".pptx"
            "application/vnd.openxmlformats-officedocument.presentationml.template" -> ".potx"
            "application/vnd.openxmlformats-officedocument.presentationml.slideshow" -> ".ppsx"
            "application/vnd.ms-powerpoint.addin.macroEnabled.12" -> ".ppam"
            "application/vnd.ms-powerpoint.presentation.macroEnabled.12" -> ".pptm"
            "application/vnd.ms-powerpoint.template.macroEnabled.12" -> ".potm"
            "application/vnd.ms-powerpoint.slideshow.macroEnabled.12" -> ".ppsm"
            else -> ""
        }
    }

    private fun createCursor(
        contentResolver: ContentResolver,
        collection: Uri,
        projection: Array<String>,
        whereCondition: String,
        selectionArgs: Array<String>,
        orderBy: String,
        orderAscending: Boolean,
        limit: Int = 20,
        offset: Int = 0
    ): Cursor? = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
            val selection = createSelectionBundle(
                whereCondition,
                selectionArgs,
                orderBy,
                orderAscending,
                limit,
                offset
            )
            contentResolver.query(collection, projection, selection, null)
        }
        else -> {
            val orderDirection = if (orderAscending) "ASC" else "DESC"
            val order = "$orderBy $orderDirection LIMIT $limit OFFSET $offset"
            contentResolver.query(collection, projection, whereCondition, selectionArgs, order)
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    fun createSelectionBundle(
        whereCondition: String,
        selectionArgs: Array<String>,
        orderBy: String,
        orderAscending: Boolean,
        limit: Int = 20,
        offset: Int = 0
    ): Bundle = Bundle().apply {
        // Limit & Offset
        putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
        putInt(ContentResolver.QUERY_ARG_OFFSET, offset)
        // Sort function
        putStringArray(ContentResolver.QUERY_ARG_SORT_COLUMNS, arrayOf(orderBy))
        // Sorting direction
        val orderDirection =
            if (orderAscending) ContentResolver.QUERY_SORT_DIRECTION_ASCENDING else ContentResolver.QUERY_SORT_DIRECTION_DESCENDING
        putInt(ContentResolver.QUERY_ARG_SORT_DIRECTION, orderDirection)
        // Selection
        putString(ContentResolver.QUERY_ARG_SQL_SELECTION, whereCondition)
        putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, selectionArgs)
    }

    private fun getTimeFile(path: String, isCreateTime: Boolean): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pathObj: Path = FileSystems.getDefault().getPath(path)
            val view: BasicFileAttributeView =
                Files.getFileAttributeView(pathObj, BasicFileAttributeView::class.java)
            val attribute: BasicFileAttributes = view.readAttributes()
            if (isCreateTime) {
                attribute.creationTime().toMillis()
            } else {
                attribute.lastAccessTime().toMillis()
            }
        } else {
            File(path).lastModified()
        }
    }
}