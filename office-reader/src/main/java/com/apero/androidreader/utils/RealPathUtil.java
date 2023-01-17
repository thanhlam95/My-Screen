package com.apero.androidreader.utils;

import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class RealPathUtil {


    /**
     * Get a file path from a Uri. This will get the the path for Storage Access
     * Framework Documents, as well as the _data field for the MediaStore and
     * other file-based ContentProviders.
     *
     * @param context The context.
     * @param uri     The Uri to query.
     * @author paulburke
     */
    public static String getRealPath(final Context context, final Intent intent) {
        Uri uri = intent.getData();
        // DocumentProvider
        // ExternalStorageProvider
        if (isExternalStorageDocument(uri)) {
            final String docId = DocumentsContract.getDocumentId(uri);
            final String[] split = docId.split(":");
            final String type = split[0];
            if ("primary".equalsIgnoreCase(type)) {
                return Environment.getExternalStorageDirectory() + "/" + split[1];
            }
        } else if (Utils.isGoogleGmailUri(uri) || Utils.isWhatAppUri(uri)) {
            return Utils.getPathFromGmailOrWhatsApp(context, intent);
        } else if (Utils.isOutlookUri(uri)) {
            return Utils.getPathFromOutlook(context, uri);
        } else if (Utils.isTelegramUri(uri)) {
            final String nameFile = getNameFile(context, uri, null, null);
            String path = Environment.getExternalStorageDirectory() + "/Telegram/Telegram Documents/" + nameFile;
            File file = new File(path);
            if (file.exists())
                return path;
            return null;
        } else if (isDownloadsDocument(uri)) { // DownloadsProvider
            String fileName = getNameFile(context, uri, null, null);
            if (fileName != null) {
                return Environment.getExternalStorageDirectory().toString() + "/Download/" + fileName;
            }
            final String id = DocumentsContract.getDocumentId(uri);
            final Uri contentUri = ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), Long.parseLong(id));
            return getDataColumn(context, contentUri, null, null);
        } else if (isMediaDocument(uri)) { // MediaProvider
            final String docId = DocumentsContract.getDocumentId(uri);
            final String[] split = docId.split(":");
            final String type = split[0];
            Uri contentUri = null;
            if ("image".equals(type)) {
                contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            } else if ("video".equals(type)) {
                contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
            } else if ("audio".equals(type)) {
                contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            }
            final String selection = "_id=?";
            final String[] selectionArgs = new String[]{
                    split[1]
            };
            return getDataColumn(context, contentUri, selection, selectionArgs);
        } else if (isGoogleDriveUri(uri)) {
            return getDriveFilePath(uri, context);
        }
        return null;
    }

    /**
     * Get the value of the data column for this Uri. This is useful for
     * MediaStore Uris, and other file-based ContentProviders.
     *
     * @param context       The context.
     * @param uri           The Uri to query.
     * @param selection     (Optional) Filter used in the query.
     * @param selectionArgs (Optional) Selection arguments used in the query.
     * @return The value of the _data column, which is typically a file path.
     */
    public static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {
        Cursor cursor = null;
        final String column = "_data";
        final String[] projection = {column};
        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            if (cursor != null && cursor.moveToFirst()) {
                final int index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(index);
            }
        } finally {
            if (cursor != null)
                cursor.close();
        }
        return null;
    }

    public static String getNameFile(Context context, Uri uri, String selection, String[] selectionArgs) {
        Cursor cursor = null;
        final String column = MediaStore.Images.Media.DISPLAY_NAME;
        try {
            cursor = context.getContentResolver().query(uri, null, selection, selectionArgs, null);
            if (cursor != null && cursor.moveToFirst()) {
                final int index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(index);
            }
        } catch (Exception e) {
            Log.e("getNameFile", "error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null)
                cursor.close();
        }
        return null;
    }

    private static String getDriveFilePath(Uri uri, Context context) {
        Cursor returnCursor = context.getContentResolver().query(uri, null, null, null, null);
        /*
         * Get the column indexes of the data in the Cursor,
         *     * move to the first row in the Cursor, get the data,
         *     * and display it.
         * */
        int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
        int sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE);
        returnCursor.moveToFirst();

        String name = (returnCursor.getString(nameIndex));
        String size = (Long.toString(returnCursor.getLong(sizeIndex)));
        File file = new File(context.getCacheDir(), name);
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            FileOutputStream outputStream = new FileOutputStream(file);
            int read = 0;
            int maxBufferSize = 1024 * 1024;
            int bytesAvailable = inputStream.available();

            //int bufferSize = 1024;
            int bufferSize = Math.min(bytesAvailable, maxBufferSize);

            final byte[] buffers = new byte[bufferSize];
            while ((read = inputStream.read(buffers)) != -1) {
                outputStream.write(buffers, 0, read);
            }
            Log.e("File Size", "Size " + file.length());
            inputStream.close();
            outputStream.close();
            Log.e("File Path", "Path " + file.getPath());
        } catch (Exception e) {
            Log.e("Exception", e.getMessage());
        }
        returnCursor.close();
        return file.getPath();
    }


    private static boolean isGoogleDriveUri(Uri uri) {
        return "com.google.android.apps.docs.storage".equals(uri.getAuthority()) || "com.google.android.apps.docs.storage.legacy".equals(uri.getAuthority());
    }

    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is ExternalStorageProvider.
     */
    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is DownloadsProvider.
     */
    public static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    /**
     * @param uri The Uri to check.
     * @return Whether the Uri authority is MediaProvider.
     */
    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    public static String getPathFromData(Context context, Intent intent) {
        Uri data = intent.getData();
        String pathFile;
        try {
            Log.e("getPathFromData", "data:" + data.toString());
            pathFile = RealPathUtil.getRealPath(context, intent);
            if (pathFile == null)
                pathFile = Utils.getPathFromUri(context, intent);
            if (pathFile == null) {
                pathFile = data.toString();
                int index = pathFile.indexOf(":");
                if (index > 0) {
                    pathFile = pathFile.substring(index + 3);
                }
                pathFile = Uri.decode(pathFile);
            }
            if (!TextUtils.isEmpty(pathFile) && pathFile.contains("/raw:")) {
                pathFile = pathFile.substring(pathFile.indexOf("/raw:") + 5);
            }

            Log.e("getPathFromData", "pathFile:" + pathFile);

        } catch (Exception e) {
            Log.e("getPathFromData", e.getMessage());
            pathFile = String.valueOf(Uri.decode(data.getPath())).replace("/root", "").replace("external/", "storage/emulated/0/")
                    .replace("external_files/", "storage/emulated/0/");
            if (pathFile.contains("SkypeDownload")) {
                int lastIndex = pathFile.lastIndexOf("_");
                pathFile = pathFile.substring(0, lastIndex) + ".pdf";
                pathFile = pathFile.replace("SkypeDownload/", "storage/emulated/0/Download/");
            } else if (pathFile.contains("Telegram")) {
                pathFile = pathFile.replace("device_storage", "storage/emulated/0");
            } else if (pathFile.contains("org.telegram.messenger") || pathFile.contains("media")) {
                pathFile = pathFile.replace("media", "storage/emulated/0");
            }
            Log.e("getPathFromData", "Exception:" + pathFile);
        }
        return pathFile;
    }
}