package com.apero.androidreader

import android.view.MotionEvent
import com.apero.mupdf.mupdfdemo.Hit

interface OfficeReaderListener {
    fun onLoadComplete(totalPageNumber: Int)

    fun onLoadError(throwable: Throwable)

    fun onPageChange(page: Int, pageCount: Int)

    fun onTapMainDocArea()

    fun onDocMotion()

    fun onHit(hit: Hit?)

    fun onHit(motionEvent: MotionEvent)

    fun onTextSelect(eventX: MotionEvent?, eventY: MotionEvent?)
}