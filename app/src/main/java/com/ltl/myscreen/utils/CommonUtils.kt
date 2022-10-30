package com.ltl.myscreen.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.SearchManager
import android.content.*
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Environment
import android.provider.ContactsContract
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.ltl.myscreen.R
import java.io.*
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Matcher
import java.util.regex.Pattern

class CommonUtils private constructor() {
    val policyUrl =
        "https://firebasestorage.googleapis.com/v0/b/screen-recorder-6d384.appspot.com/o/Privacy_Policy.html?alt=media&token=33834785-d2fd-4bba-a835-b8765606ea13"

    fun shareApp(context: Context) {
        val sharingIntent = Intent(Intent.ACTION_SEND)
        sharingIntent.type = "text/plain"
        val shareBody = "https://play.google.com/store/apps/details?id=" + context.packageName
        sharingIntent.putExtra(Intent.EXTRA_SUBJECT, SUBJECT)
        sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody)
        context.startActivity(Intent.createChooser(sharingIntent, "Share to"))
    }

    fun openUrl(context: Context, url: String?) {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
            )
        )
    }

    fun support(context: Context) {
        val mailIntent = Intent(Intent.ACTION_VIEW)
        val data = Uri.parse("mailto:?SUBJECT=$SUBJECT&body=&to=$EMAIL")
        mailIntent.data = data
        context.startActivity(Intent.createChooser(mailIntent, "Send mail..."))
    }

    fun rateApp(context: Context) {
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + context.packageName)
                )
            )
        } catch (anfe: ActivityNotFoundException) {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + context.packageName)
                )
            )
        }
    }

    fun showPolicy(context: Context) {
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW, Uri.parse(
                        policyUrl
                    )
                )
            )
        } catch (ignored: Exception) {
        }
    }

    fun moreApp(context: Context) {
        try {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://search?q=pub:$PUBLISH_NAME")
                )
            )
        } catch (anfe: ActivityNotFoundException) {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("http://play.google.com/store/apps/developer?id=$PUBLISH_NAME")
                )
            )
        }
    }

    fun log(text: String?) {
        Log.d(TAG, text!!)
    }

    fun readFileFromAssets(context: Context, fileName: String?): String {
        var data = ""
        try {
            val fin = context.assets.open(fileName!!)
            val buff = ByteArray(1024)
            var len = fin.read(buff)
            while (len > 0) {
                data += String(buff, 0, len)
                len = fin.read(buff)
            }
            fin.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return data
    }

    fun getFileFromAssets(context: Context, name: String?): InputStream? {
        try {
            return context.assets.open(name!!)
        } catch (e: IOException) {
        }
        return null
    }

    fun saveFileToSystemStorage(context: Context, file: File?, nameFile: String) {
        val savePath = Environment.getDataDirectory().toString() + "/data/" + context.packageName
        var fin: FileInputStream? = null
        try {
            fin = FileInputStream(file)
        } catch (e: FileNotFoundException) {
        }
        saveFile(fin, savePath, nameFile)
    }

    fun saveFile(fin: InputStream?, savePath: String, nameFile: String) {
        val file = File(savePath)
        if (!file.exists()) {
            file.mkdirs()
        }
        var fout: FileOutputStream? = null
        try {
            fout = FileOutputStream(File("$savePath/$nameFile"))
            var lenght = 0
            val buff = ByteArray(1024)
            lenght = fin!!.read(buff)
            while (lenght > 0) {
                fout.write(buff, 0, lenght)
                lenght = fin.read(buff)
            }
            fin.close()
            fout.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun saveFileToStorage(context: Context, file: File?, folder: String?, nameFile: String) {
        val savePath = context.getExternalFilesDir(null)!!.path
        var fin: FileInputStream? = null
        try {
            fin = FileInputStream(file)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
        saveFile(fin, savePath, nameFile)
    }

    fun savePref(context: Context, key: String?, value: String?) {
        val pref = context.getSharedPreferences(FILE_SETTING, Context.MODE_PRIVATE)
        pref.edit().putString(key, value).apply()
    }

    @SuppressLint("WrongConstant")
    fun savePref(context: Context, key: String?, value: String?, isOverride: Boolean) {

       val pref = if (!isOverride) {
            context.getSharedPreferences(
                FILE_SETTING,
                Context.MODE_PRIVATE
            )
        } else {
            context.getSharedPreferences(
                FILE_SETTING,
                Context.MODE_APPEND
            )
        }
        pref.edit().putString(key, value).apply()
    }

    fun getValuePref(context: Context, key: String?): String? {
        return context.getSharedPreferences(FILE_SETTING, Context.MODE_PRIVATE)
            .getString(key, "")
    }

    fun getValuePref(context: Context, key: String?, defaultValue: String?): String? {
        return context.getSharedPreferences(FILE_SETTING, Context.MODE_PRIVATE)
            .getString(key, defaultValue)
    }

    fun clearPref(context: Context) {
        val pref = context.getSharedPreferences(FILE_SETTING, Context.MODE_PRIVATE)
        pref.edit().clear().apply()
    }

    @JvmOverloads
    fun formatTime(duration: Long, isHour: Boolean = true): String {
        var formatter = SimpleDateFormat("HH:mm:ss")
        if (!isHour) {
            formatter = SimpleDateFormat("mm:ss")
        }
        val date = Date(duration)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        return formatter.format(date)
    }

    fun formatDate(duration: Long): String {
        val date = Date(duration)
        val formatter = SimpleDateFormat("yyyy-MM-dd --- HH:mm")
        //        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(date)
    }

    fun copyToClipboard(context: Context, text: String?) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("text/plain", text)
        clipboard.setPrimaryClip(clip)
    }

    fun shareText(context: Context, content: String?) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
        intent.putExtra(Intent.EXTRA_TEXT, content)
        context.startActivity(Intent.createChooser(intent, "share"))
    }

    fun addContact(context: Activity, scannedResult: String) {
        try {
            val data = scannedResult.split("\n").toTypedArray()
            val name = data[2].replace("N:", "")
            val phone = data[3].replace("TEL:", "")
            val email = data[4].replace("EMAIL:", "")
            val add = data[5].replace("ADS:", "")
            val intent = Intent(Intent.ACTION_INSERT)
            intent.type = ContactsContract.Contacts.CONTENT_TYPE
            intent.putExtra(ContactsContract.Intents.Insert.NAME, name)
            intent.putExtra(ContactsContract.Intents.Insert.PHONE, phone)
            intent.putExtra(ContactsContract.Intents.Insert.DATA, add)
            intent.putExtra(ContactsContract.Intents.Insert.EMAIL, email)
            val PICK_CONTACT = 100
            context.startActivityForResult(intent, PICK_CONTACT)
        } catch (e: Exception) {
            Toast.makeText(context, "Unknown error", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendSms(context: Context, scannedResult: String) {
        var scannedResult = scannedResult
        try {
            var number = ""
            var message = ""
            scannedResult = scannedResult.replace("SMSTO:", "")
            scannedResult = scannedResult.replace("smsto:", "")
            //scannedResult = "rrrrr";
            number = scannedResult
            if (scannedResult.contains(":")) {
                val str = scannedResult.split(":").toTypedArray()
                number = str[0]
                if (str.size > 1) {
                    for (i in 1 until str.size) {
                        message = if (message == "") {
                            str[i]
                        } else {
                            message + ":" + str[i]
                        }
                    }
                }
                //scannedResult = number + "\n" + message;
            }
            val intent = Intent(
                Intent.ACTION_VIEW, Uri.parse(
                    "sms:$number"
                )
            )
            intent.putExtra("sms_body", message)
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Unknown error", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendNewSms(context: Context, scannedResult: String) {
        try {
            val number = scannedResult.substring(
                scannedResult.indexOf("TEL:") + 4,
                scannedResult.indexOf("\nEMAIL")
            )
            val intent = Intent(
                Intent.ACTION_VIEW, Uri.parse(
                    "sms:$number"
                )
            )
            intent.putExtra("sms_body", "")
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Unknown error", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(activity: Context, scannedResult: String) {
        var scannedResult = scannedResult
        if (scannedResult.contains("EMAIL:") || scannedResult.contains("email:")) {
            val email = scannedResult.substring(
                scannedResult.indexOf("EMAIL:"),
                scannedResult.indexOf("\nADR:")
            ).replace("EMAIL:", "")
            val mailIntent = Intent(Intent.ACTION_VIEW)
            val data = Uri.parse("mailto:?SUBJECT=&body=&to=$email")
            mailIntent.data = data
            activity.startActivity(Intent.createChooser(mailIntent, "Send mail..."))
        } else {
            try {
                var email = ""
                var sub = ""
                var body = ""
                var m = Pattern.compile("to:(.*)", Pattern.CASE_INSENSITIVE).matcher(scannedResult)
                while (m.find()) {
                    email = m.group(1)
                    email = email.substring(0, email.indexOf(";"))
                    Log.d("EMAIL", email)
                }
                m = Pattern.compile("sub:(.*)", Pattern.CASE_INSENSITIVE).matcher(scannedResult)
                while (m.find()) {
                    sub = m.group(1)
                    sub = sub.substring(0, sub.indexOf(";"))
                }
                scannedResult = scannedResult.replace("\n", " ")
                m = Pattern.compile("body:(.*)", Pattern.CASE_INSENSITIVE).matcher(scannedResult)
                while (m.find()) {
                    body = m.group(1)
                    body = body.substring(0, body.indexOf(";"))
                }
                val mailIntent = Intent(Intent.ACTION_VIEW)
                val data = Uri.parse("mailto:?SUBJECT=$sub&body=$body&to=$email")
                mailIntent.data = data
                activity.startActivity(Intent.createChooser(mailIntent, "Send mail..."))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(
                    activity.applicationContext,
                    "There are no email clients installed.",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(activity.applicationContext, "Unknown error", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    fun call(activity: Context, scannedResult: String) {
        val m: Matcher
        var tel = scannedResult
        if (scannedResult.contains("BEGIN:VCARD") || scannedResult.contains("begin:vcard")) {
            m = Pattern.compile("TEL.*:(.*)", Pattern.CASE_INSENSITIVE).matcher(scannedResult)
            while (m.find()) {
                tel = m.group(1)
            }
        } else {
            m = Pattern.compile("TEL:(.*)", Pattern.CASE_INSENSITIVE).matcher(scannedResult)
            while (m.find()) {
                tel = m.group(1)
                if (scannedResult.contains("MECARD") || scannedResult.contains("mecard")) {
                    tel = tel.substring(0, tel.indexOf(";"))
                }
            }
        }
        if (ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            activity.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", tel, null)))
        }
    }

    fun searchInWeb(activity: Activity, text: String?) {
        try {
            val intent = Intent(Intent.ACTION_WEB_SEARCH)
            intent.putExtra(SearchManager.QUERY, text)
            activity.startActivity(intent)
        } catch (e: Exception) {
            try {
                val escapedQuery = URLEncoder.encode(text, "UTF-8")
                val uri = Uri.parse("http://www.google.com/#q=$escapedQuery")
                val intent1 = Intent(Intent.ACTION_VIEW, uri)
                activity.startActivity(intent1)
            } catch (e1: Exception) {
                Toast.makeText(activity.applicationContext, "No browsers found", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }
//
//    fun shareFile(context: Context, file: File) {
//        val fileUri = FileProvider.getUriForFile(
//            context, context.packageName +
//                    ".provider",
//            file
//        )
//        val intent = Intent()
//            .setAction(Intent.ACTION_SEND)
//            .setType("*/*")
//            .setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
//            .putExtra(Intent.EXTRA_STREAM, fileUri)
//        context.startActivity(
//            Intent.createChooser(
//                intent,
//                context.getString(R.string.share_file)
//            )
//        )
//    }
//
//    fun shareFileWithApp(context: Context, file: File, appShare: String) {
//
//        var packageShare = "com.google.android.apps.docs"
//
//        when (appShare) {
//            Constants.BLUETOOTH -> {
//                packageShare = "com.android.bluetooth"
//            }
//            Constants.EMAIL_SHARE -> {
//                packageShare = "com.android.email"
//            }
//            Constants.GMAIL -> {
//                packageShare = "com.google.android.gm"
//            }
//            Constants.GOOGLE_DRIVE -> {
//                packageShare = "com.google.android.apps.docs"
//            }
//        }
//        val fileUri = FileProvider.getUriForFile(
//            context, context.packageName +
//                    ".provider",
//            file
//        )
//        val intent = Intent()
//            .setAction(Intent.ACTION_SEND)
//            .setType("*/*")
//            .setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
//            .putExtra(Intent.EXTRA_STREAM, fileUri)
//        intent.`package` = packageShare
//        context.startActivity(
//            Intent.createChooser(
//                intent,
//                context.getString(R.string.share_file)
//            )
//        )
//    }


    fun formatDate(lastModified: Date?): String {
        val formatter = SimpleDateFormat("yyyy/MM/dd     HH:mm")
        //        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(lastModified)
    }

    fun getDurationVideo(context: Context?, videoFile: File?): Long {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, Uri.fromFile(videoFile))
        val time = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
        retriever.release()
        return time!!.toLong() / 1000
    }



    fun durationFormat(allSeconds: Long): String {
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
                    "%d:%d:" + formatSeconds(seconds),
                    hours,
                    minutes,
                    seconds
                )
            } else String.format(
                Locale.US,
                "%d:" + formatSeconds(seconds),
                allMinutes,
                seconds
            )
        } else String.format(
            Locale.US,
            "0:" + formatSeconds(allSeconds.toByte()),
            allSeconds
        )
    }

    fun formatSeconds(seconds: Byte): String {
        return if (seconds < 10) "0%d" else "%d"
    }

    fun getSizeFile(file: File): String {
        val length = file.length() / 1024.0
        return if (length >= 1024) {
            roundDouble(length / 1024).toString() + " MB"
        } else roundDouble(length).toString() + " KB"
    }

    private fun roundDouble(value: Double): Double {
        return (value * 100.0).toInt() / 100.0
    }

    companion object {
        var instance: CommonUtils? = null
            get() {
                if (field == null) {
                    field = CommonUtils()
                }
                return field
            }
            private set
        private const val FILE_SETTING = "setting.pref"
        private val TAG = CommonUtils::class.java.name
        const val KEY_LOAD_ANIM_END = "KEY_LOAD_ANIM"
        private const val EMAIL = "trustedapp.help@gmail.com"
        private const val SUBJECT = "FeedBack"
        private const val PUBLISH_NAME = "TrustedApp"
    }
}