package com.casttv.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


object Utils {


    fun openLink(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun <T> CoroutineScope.executeAsync(
        onPreExecute: suspend () -> Unit,
        doInBackground: suspend () -> T,
        onPostExecute: (T) -> Unit
    ) = launch {
        onPreExecute()
        val result = withContext(Dispatchers.IO) {
            doInBackground()
        }
        onPostExecute(result)
    }

    fun hideSystemNavigationDependRemote(window: Window?, context: Context?) {
        if (window == null || context == null) {
            return
        }
//        if (getBooleanFromSharedPreferences(context, PreferenceHelper.HIDE_NAVIGATION, true)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val windowInsetController =
                    ViewCompat.getWindowInsetsController(window.decorView)
                if (windowInsetController != null) {
                    windowInsetController.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    windowInsetController.hide(WindowInsetsCompat.Type.navigationBars())
                    window.setDecorFitsSystemWindows(true)
                }
//            } else {
//                window.decorView.systemUiVisibility = (
//                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
//                                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
//                        )
//            }
        }
    }
/*
    fun getBooleanFromSharedPreferences(
        context: Context?,
        key: String,
        defaultValue: Boolean
    ): Boolean {
        if (context == null) {
            return defaultValue
        }
        val sharedPreferences =
            context.getSharedPreferences(Constants.SHARE_PREFERENCE_NAME, Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean(key, defaultValue)
    }

    fun getStringFromSharedPreferences(
        context: Context?,
        key: String,
        defaultValue: String
    ): String? {
        if (context == null) {
            return defaultValue
        }
        val sharedPreferences =
            context.getSharedPreferences(Constants.SHARE_PREFERENCE_NAME, Context.MODE_PRIVATE)
        return sharedPreferences.getString(key, defaultValue)
    }

*/


}
