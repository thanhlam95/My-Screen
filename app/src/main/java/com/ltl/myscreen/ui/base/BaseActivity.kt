package com.ltl.myscreen.ui.base

import android.os.Bundle
import android.os.PersistableBundle
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.ViewModelProvider
import javax.inject.Inject

abstract class BaseActivity<  DB : ViewDataBinding>( @LayoutRes val layoutRes: Int) :AppCompatActivity()
 {

    @Inject
    internal lateinit var viewModelProviderFactory: ViewModelProvider.Factory


    val binding by lazy {
        DataBindingUtil.setContentView(this, layoutRes) as DB
    }

     override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
         super.onCreate(savedInstanceState, persistentState)
         setContentView(binding.root)
     }
}