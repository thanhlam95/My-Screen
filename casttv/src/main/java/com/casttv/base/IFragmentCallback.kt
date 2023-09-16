package com.casttv.base

import android.content.Context
import android.os.Bundle

interface IFragmentCallback {
    fun getContext(): Context
    fun showLoading()
    fun hideLoading()
    fun showActivity(act: Class<*>, bundle: Bundle? = null)
}