package com.mediasdk.selectmedia.replace

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class TrimTimeline : View {
    constructor(context: Context?) : super(context)
    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs)

    private val paint = Paint()
    private var bitmaps = mutableListOf<Bitmap>()
    var sizeOfThumbnail = 0f
    var widthMeasure = 0
    var heightMeasure = 0

    init {
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (bitmaps.isNotEmpty()) {
            setMeasuredDimension(widthMeasure, heightMeasure)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawThumbnailList(canvas, bitmaps)
    }

    fun setThumbnailData(bitmaps: MutableList<Bitmap>) {
        this.bitmaps = bitmaps
    }

    private fun drawThumbnailList(canvas: Canvas, bitmaps: MutableList<Bitmap>) {
        var thumbCount = 0f
        bitmaps.forEach {
            canvas.drawBitmap(it, sizeOfThumbnail / 2 + thumbCount, 0f, null)
            thumbCount += it.width.toFloat()
        }
        canvas.drawRect(
            sizeOfThumbnail / 2 + thumbCount,
            0f,
            sizeOfThumbnail + thumbCount,
            sizeOfThumbnail,
            Paint()
        )
        thumbCount = 0f
    }
}