package com.ltl.myscreen.ui.base

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.annotation.LayoutRes
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.ViewModelProvider
import com.ltl.myscreen.utils.SharePreferenceUtils
import com.ltl.myscreen.utils.Utils
import java.util.*
import javax.inject.Inject

abstract class BaseActivity<DB : ViewDataBinding>(@LayoutRes val layoutRes: Int) :
    AppCompatActivity() {


    val PERMISSIONS_READ =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
    @Inject
    internal lateinit var viewModelProviderFactory: ViewModelProvider.Factory


    val binding by lazy {
        DataBindingUtil.setContentView(this, layoutRes) as DB
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updateLanguageCurrent(SharePreferenceUtils.getLanguageApp(this))
        Log.e("BaseActivity", "onCreate: ${SharePreferenceUtils.getLanguageApp(this)}")
        setContentView(binding.root)

    }


      fun getPermission(): Array<String> {
        return arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE
        )
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    open fun checkPermission(per: Array<String>): Boolean {
        for (s in per) {
            if (checkSelfPermission(s) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }

    private fun updateLanguageCurrent(localeCode: String?) {
        val config = Configuration()
        val locale = Locale(localeCode)
        Locale.setDefault(locale)
        config.locale = locale
        baseContext.resources
            .updateConfiguration(config, baseContext.resources.displayMetrics)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    fun hasPermissions(per: Array<String>): Boolean {
        for (permission in per) {
            if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
         Utils.hideSystemNavigationBar(window)
    }

    override fun onResume() {
        super.onResume()
         Utils.hideSystemNavigationBar(window)
    }
}