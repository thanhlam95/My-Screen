package com.ltl.myscreen.ui.listener


interface CompressionListener {
    fun onStart()
    fun onSuccess()
    fun onFailure()
    fun onProgress(percent: Float)
    fun onCancelled()
}

interface CompressionProgressListener {
    fun onProgressChanged(percent: Float)
    fun onProgressCancelled()
}