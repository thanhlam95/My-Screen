package com.ltl.myscreen.ui.base

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import androidx.annotation.LayoutRes
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.ViewModelProvider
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

     override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
         super.onCreate(savedInstanceState, persistentState)
         setContentView(binding.root)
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