package com.apero.androidreader

import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.annotation.NonNull
import androidx.annotation.Nullable
import androidx.appcompat.app.AppCompatActivity
import com.apero.androidreader.databinding.ActivityAperoReaderBinding
import com.apero.mupdf.mupdfdemo.Hit


abstract class AperoReaderActivity : AppCompatActivity(), OfficeReaderListener {
    private val TAG = "AperoReaderActivity"

    private lateinit var binding: ActivityAperoReaderBinding
    private var filePath = ""
    private var officeReaderView: OfficeReaderView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAperoReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)
        filePath = setupFilePath()
        if (filePath.trim { it <= ' ' }.isEmpty()) {
            Toast.makeText(this, R.string.text_msg_pdf_uri_null, Toast.LENGTH_SHORT).show()
        } else {
            val toolBar = setUpToolbar()
            val toolbarParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            toolBar.layoutParams = toolbarParams
            binding.toolbarLayout.addView(toolBar)
            val bannerLayout = setUpBannerAds()
            if (bannerLayout != null) {
                val bannerLayoutParam = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                bannerLayout.layoutParams = bannerLayoutParam
                binding.bannerLayout.addView(bannerLayout)
            }
        }
    }

    fun getFilePath(): String {
        return filePath
    }

    abstract fun setupFilePath(): String

    abstract fun setUpToolbar(): View

    abstract fun setUpBannerAds(): View?

    fun setUpReader() {
        officeReaderView = OfficeReaderView(this, filePath)
        if (officeReaderView!!.setupReaderView()) {
            officeReaderView!!.officeViewListener = this
            binding.readerLayout.addView(officeReaderView)
            officeReaderView!!.openFile(null)
        } else {
            Toast.makeText(this, getString(R.string.not_support_file), Toast.LENGTH_SHORT).show()
        }
    }

    fun getOfficeReader() : OfficeReaderView? {
        return officeReaderView
    }

    override fun onLoadComplete(totalPageNumber: Int) {
        Log.e(TAG, "onLoadComplete: $totalPageNumber")
    }

    override fun onLoadError(@NonNull throwable: Throwable) {
        Log.e(TAG, "onLoadError: " + throwable.message)
    }

    override fun onPageChange(page: Int, pageCount: Int) {}

    override fun onTapMainDocArea() {}

    override fun onDocMotion() {}

    override fun onHit(@Nullable hit: Hit?) {}

    override fun onHit(motionEvent: MotionEvent) {}

    override fun onTextSelect(@Nullable eventX: MotionEvent?, @Nullable eventY: MotionEvent?) {}
}