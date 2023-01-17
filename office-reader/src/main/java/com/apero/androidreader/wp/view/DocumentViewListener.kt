package com.apero.androidreader.wp.view

interface DocumentViewListener {
    fun openFileSuccessfully()
    fun openFileFailure()
    fun onSingleTapUp()
    fun onScrolling()
}