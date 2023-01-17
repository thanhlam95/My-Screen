package com.ltl.myscreen.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import android.util.DisplayMetrics
import android.view.View
import android.view.Window
import android.widget.*
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

object Utils {

    private const val BASE_URL_STORE = "https://play.google.com/store/apps/details?id="
    val PERMISSIONS = arrayOf(
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.CAMERA
    )

    fun isAndroid26(): Boolean {
        return Build.VERSION.SDK_INT >= 26
    }

    fun formatDateToHumanReadable(l: Long): String  {
        return SimpleDateFormat("MMM dd yyyy", Locale.getDefault()).format(
            Date(
                l
            )
        )
    }

    fun convertDpToPixel(dp: Float, context: Context): Int {
        val resources = context.resources
        val metrics = resources.displayMetrics
        return (dp * (metrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)).toInt()
    }

    fun convertPixelsToDp(px: Float, context: Context): Int {
        return (px / (context.resources.displayMetrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)).toInt()
    }

    fun openURL(context: Activity, url: String?) {
        try {
            context.applicationContext.startActivity(
                Intent("android.intent.action.VIEW", Uri.parse(url)).setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showDialogResult(mContext: Context, path: String?) {
        /*     val intent = Intent(mContext, DialogResultActivity::class.java)
             intent.putExtra(Constants.PATH, path)
             intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
             mContext.startActivity(intent)
             if (isAppOnForeground(mContext)) {
                 intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                 mContext.startActivity(intent)
             } else {
                 intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                 try {
                     val pendingIntentFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                         PendingIntent.FLAG_MUTABLE
                     } else {
                         PendingIntent.FLAG_UPDATE_CURRENT
                     }
                     PendingIntent.getActivity(
                         mContext,
                         (Math.random() * 9999.0).toInt(), intent, pendingIntentFlag
                     ).send()
                 } catch (e: PendingIntent.CanceledException) {
                     e.printStackTrace()
                     intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                     mContext.startActivity(intent)
                 }
             }
                      }*/

    }

    @SuppressLint("WrongConstant")
    fun showDialogRate(mContext: Context) {
        /*val intent = Intent(mContext, RateActivity::class.java)
        if (isAppOnForeground(mContext)) {
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            mContext.startActivity(intent)
        } else {
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
            try {
                if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){
                    PendingIntent.getActivity(
                        mContext,
                        (Math.random() * 9999.0).toInt(), intent, PendingIntent.FLAG_MUTABLE
                    ).send()
                }else{
                    PendingIntent.getActivity(
                        mContext,
                        (Math.random() * 9999.0).toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT
                    ).send()
                }


            } catch (e: PendingIntent.CanceledException) {
                e.printStackTrace()
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                mContext.startActivity(intent)
            }*/
    }


    fun toCalendar(timestamp: Long): Calendar {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar[Calendar.HOUR_OF_DAY] = 0
        calendar[Calendar.MINUTE] = 0
        calendar[Calendar.SECOND] = 0
        calendar[Calendar.MILLISECOND] = 0
        return calendar
    }

    fun getScreenWidth(context: Context): Int {
        val size = Point()
        (context as Activity).windowManager.defaultDisplay.getSize(size)
        return size.x
    }

    fun getScreenHeight(context: Context): Int {
        val size = Point()
        (context as Activity).windowManager.defaultDisplay.getSize(size)
        return size.y
    }

    fun isInLandscapeMode(context: Context): Boolean {
        var isLandscape = false
        if (context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            isLandscape = true
        }
        return isLandscape
    }

/*    fun createDir() {
        val appDir: File = File(App.getInstance().getAppFolderPath())
        if (appDir.exists() && appDir.isDirectory) {
            return
        }
        appDir.mkdirs()
    }

    fun createDirEdited() {
        val appDir: File = File(
           FileUtils.getAppFolderPath().toString() + File.separator + Const.FOLDER_EDITED
        )
        if (appDir.exists() && appDir.isDirectory) {
            return
        }
        appDir.mkdirs()
    }*/

    fun isServiceRunning(serviceClass: Class<*>, context: Context): Boolean {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }

    fun generateSectionTitle(date: Date): String? {
        val sDate = toCalendar(Date().time)
        val eDate = toCalendar(date.time)
        val millis1 = sDate.timeInMillis
        val millis2 = eDate.timeInMillis
        val dayDiff = abs((millis2 - millis1) / (24 * 60 * 60 * 1000)).toInt()
        val yearDiff = sDate[Calendar.YEAR] - eDate[Calendar.YEAR]
        return if (yearDiff == 0) {
            when (dayDiff) {
                0 -> "Today"
                1 -> "Yesterday"
                else -> {
                    val format = SimpleDateFormat("EEEE, dd MMM", Locale.getDefault())
                    format.format(date)
                }
            }
        } else {
            val format = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
            format.format(date)
        }
    }

    fun getValue(values: Array<String?>, keys: Array<String>, key: String?): String? {
        for (i in keys.indices) {
            if (keys[i].equals(key, ignoreCase = true)) {
                return values[i]
            }
        }
        return values[0]
    }

    fun getPosition(keys: Array<String>, key: String?): Int {
        for (i in keys.indices) {
            if (keys[i].equals(key, ignoreCase = true)) {
                return i
            }
        }
        return 0
    }

    fun isAndroid23(): Boolean {
        return Build.VERSION.SDK_INT >= 23
    }

    fun getBitmapVideo(context: Context, file: File): Bitmap? {
        val resolver = context.applicationContext.contentResolver
        val projection = arrayOf(
            MediaStore.Images.Media._ID, MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME, MediaStore.Images.Media.DATA
        )
        val cursor = resolver.query(
            MediaStore.Video.Media.getContentUri("external"),
            projection,
            MediaStore.Images.Media.DATA + "=? ", arrayOf(file.path), null
        )
        if (cursor != null && cursor.moveToNext()) {
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val id = cursor.getInt(idColumn)
            val thumbNail = MediaStore.Video.Thumbnails.getThumbnail(
                resolver, id.toLong(),
                MediaStore.Video.Thumbnails.MINI_KIND, null
            )
            cursor.close()
            return thumbNail
        }
        return null
    }

    fun getHeightStatusBar(context: Context): Int {
        var statusBarHeight = 0
        val resourceId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        if (resourceId > 0) {
            statusBarHeight = context.resources.getDimensionPixelSize(resourceId)
        }
        return statusBarHeight
    }

    fun getHeightNavigationBar(context: Context): Int {
        var navigationBarHeight = 0
        val resourceId =
            context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
        if (resourceId > 0) {
            navigationBarHeight = context.resources.getDimensionPixelSize(resourceId)
        }
        return navigationBarHeight
    }

    fun getCacheFile(context: Context): File? {
        val file = File(context.cacheDir, System.currentTimeMillis().toString() + ".JPEG")
        if (file.exists()) {
            file.delete()
        }
        return file
    }

    fun cropBitmapTransparency(sourceBitmap: Bitmap): Bitmap? {
        var minX = sourceBitmap.width
        var minY = sourceBitmap.height
        var maxX = -1
        var maxY = -1
        for (y in 0 until sourceBitmap.height) {
            for (x in 0 until sourceBitmap.width) {
                val alpha = sourceBitmap.getPixel(x, y) shr 24 and 255
                if (alpha > 0) // pixel is not 100% transparent
                {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        return if (maxX < minX || maxY < minY) null else Bitmap.createBitmap(
            sourceBitmap,
            minX,
            minY,
            maxX - minX + 1,
            maxY - minY + 1
        ) // Bitmap is entirely transparent

        // crop bitmap to non-transparent area and return:
    }

    fun isAppOnForeground(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val appProcesses = activityManager.runningAppProcesses ?: return false
        val packageName = context.packageName
        for (appProcess in appProcesses) {
            if (appProcess.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND && appProcess.processName == packageName) {
                return true
            }
        }
        return false
    }

    @SuppressLint("WrongConstant")
    fun startActivityAllStage(mContext: Context, mIntent: Intent?) {
        if (mContext is Activity) {
            mContext.startActivity(mIntent)
        } else {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.getActivity(
                        mContext,
                        (Math.random() * 9999.0).toInt(), mIntent, PendingIntent.FLAG_MUTABLE
                    ).send()
                } else {
                    PendingIntent.getActivity(
                        mContext,
                        (Math.random() * 9999.0).toInt(), mIntent, PendingIntent.FLAG_UPDATE_CURRENT
                    ).send()
                }
            } catch (e: PendingIntent.CanceledException) {
                e.printStackTrace()
                mContext.startActivity(mIntent)
            }
        }
    }

    fun formatTime(duration: Long, isHour: Boolean): String? {
        var formatter = SimpleDateFormat("HH:mm:ss")
        if (!isHour) {
            formatter = SimpleDateFormat("mm:ss")
        }
        val date = Date(duration)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(date)
    }

    fun getDate(milliSeconds: Long?, dateFormat: String?): String? {
        if (milliSeconds == null) {
            return ""
        }
        val formatter = SimpleDateFormat(dateFormat, Locale.getDefault())

        val calendar = Calendar.getInstance()
        calendar.timeInMillis = milliSeconds * 1000
        return formatter.format(calendar.timeInMillis)
    }

    fun shareApp(context: Context) {
        val sharingIntent = Intent(Intent.ACTION_SEND)
        sharingIntent.type = "text/plain"
        val shareBody = BASE_URL_STORE + context.packageName
        sharingIntent.putExtra(Intent.EXTRA_SUBJECT, Constants.SHARE)
        sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody)
        context.startActivity(Intent.createChooser(sharingIntent, "Share to"))
    }

    fun sendFeedBack(context: Context) {
        val mailIntent = Intent(Intent.ACTION_VIEW)
        val data =
            Uri.parse("mailto:?SUBJECT=" + Constants.SUBJECT + "&body=" + "" + "&to=" + Constants.EMAIL)
        mailIntent.data = data
        context.startActivity(Intent.createChooser(mailIntent, "Send mail..."))
    }

    fun getUsageMemoryAndCurrentMemory(): Array<Float> {
        val externalStatFs = StatFs(Environment.getExternalStorageDirectory().absolutePath)
        val gigabyte = Constants.KILOBYTE * Constants.KILOBYTE * Constants.KILOBYTE
        val externalTotal: Float =
            (externalStatFs.blockCountLong * externalStatFs.blockSizeLong * 1f) / (gigabyte)
        val externalFree: Float =
            (externalStatFs.availableBlocksLong * externalStatFs.blockSizeLong * 1f) / (gigabyte)
        return arrayOf(externalTotal - externalFree, externalTotal)
    }

    fun getRoundedCroppedBitmap(bitmap: Bitmap): Bitmap? {
        val w = bitmap.width
        val h = bitmap.height
        val radius = Math.min(h / 2, w / 2)
        val output = Bitmap.createBitmap(w + 8, h + 8, Bitmap.Config.ARGB_8888)
        val paint = Paint()
        paint.isAntiAlias = true
        val canvas = Canvas(output)
        canvas.drawARGB(0, 0, 0, 0)
        paint.style = Paint.Style.FILL
        canvas.drawCircle(w / 2f + 4, h / 2f + 4, radius.toFloat(), paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(bitmap, 4f, 4f, paint)
        return output
    }



    //taken volume from the UI control, perhaps in range from 0.0 to 2.0
    fun convertVolumeToGain(volume: Int): Float {
        return (volume / 100f * 2f)
    }

    fun checkPermission(context: Context): Boolean {
        for (s in PERMISSIONS) {
            if (context.checkSelfPermission(s) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }
    fun hideSystemNavigationBar(window: Window) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                run {
                    val windowInsetController =
                        ViewCompat.getWindowInsetsController(window.decorView)
                    if (windowInsetController != null) {
                        windowInsetController.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        windowInsetController.hide(WindowInsetsCompat.Type.navigationBars())
                        if (window.decorView.rootWindowInsets != null) {
                            window.decorView.rootWindowInsets.getInsetsIgnoringVisibility(
                                WindowInsetsCompat.Type.navigationBars()
                            )
                        }
                        window.setDecorFitsSystemWindows(true)
                    }
                }
            } else {
                window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        )
            }

    }

}