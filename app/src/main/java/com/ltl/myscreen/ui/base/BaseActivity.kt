package com.ltl.myscreen.ui.base

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.preference.PreferenceManager
import android.util.Log
import android.view.View
import androidx.annotation.LayoutRes
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.ViewModelProvider
import com.ltl.myscreen.utils.SharePreferenceUtils
import java.util.*
import javax.inject.Inject

abstract class BaseActivity<  DB : ViewDataBinding>( @LayoutRes val layoutRes: Int) :AppCompatActivity()
 {



         val PERMISSIONS_READ  = arrayOf(
             Manifest.permission.READ_EXTERNAL_STORAGE
         )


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



      private fun updateLanguageCurrent(localeCode: String?) {
         val config = Configuration()
         val locale = Locale(localeCode)
         Locale.setDefault(locale)
         config.locale = locale
         baseContext.resources
             .updateConfiguration(config, baseContext.resources.displayMetrics)
     }

     @RequiresApi(Build.VERSION_CODES.M)
      fun   hasPermissions(per: Array<String>): Boolean {
         for (permission in per) {
             if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                 return false
             }
         }
         return true
     }

 }