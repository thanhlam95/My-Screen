package com.apero.androidreader

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import com.apero.androidreader.utils.ReaderUtils
import com.apero.androidreader.wp.view.DocumentView
import com.apero.androidreader.wp.view.DocumentViewListener
import com.apero.mupdf.mupdfdemo.*
import com.github.barteksc.pdfviewer.PDFView
import com.github.barteksc.pdfviewer.scroll.ScrollHandle
import java.io.File

class OfficeReaderView : LinearLayout {
    private lateinit var filePath: String

    constructor(context: Context) : super(context) {
        initView(null)
    }

    constructor(context: Context, filePath: String) : super(context) {
        this.filePath = filePath
        initView(null)
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs, 0) {
        initView(attrs)
    }

    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        initView(attrs)
    }

    var toolbarResId: Int = -1
        set(value) {
            field = value
            initToolbar()
        }
    var adsViewTopResId: Int = -1
        set(value) {
            field = value
            initAdsTop()
        }
    var adsViewBotResId: Int = -1
        set(value) {
            field = value
            initAdsBottom()
        }
    var officeReaderResId: Int = -1
        set(value) {
            field = value
            initOfficeReader()
        }
    private var toolBar: View? = null
    private var officeView: View? = null
    private var adsViewBot: View? = null
    private var adsViewTop: View? = null
    var isHorizontalScrolling = false
    var officeViewListener: OfficeReaderListener? = null
    var scrollHandle: ScrollHandle? = null
    private var muPdfCore: MuPDFCore? = null

    private fun initView(attrs: AttributeSet?) {
        this.orientation = VERTICAL
        setupAttributeSet(attrs)
    }

    private fun setupAttributeSet(attrs: AttributeSet?) {
        val typeArray = context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.OfficeReaderView,
            0,
            0
        )
        toolbarResId =
            typeArray.getResourceId(R.styleable.OfficeReaderView_toolbar, -1)
        adsViewTopResId =
            typeArray.getResourceId(R.styleable.OfficeReaderView_adsViewTop, -1)
        officeReaderResId =
            typeArray.getResourceId(R.styleable.OfficeReaderView_officeView, -1)
        adsViewBotResId =
            typeArray.getResourceId(R.styleable.OfficeReaderView_adsViewBottom, -1)
        // TypedArray objects are shared and must be recycled.
        typeArray.recycle()
    }

    private fun initToolbar() {
        if (toolbarResId > 0) {
            toolBar = LayoutInflater.from(context).inflate(toolbarResId, null)
            val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            toolBar?.layoutParams = params
            addView(toolBar)
        }
    }

    private fun initOfficeReader() {
        if (officeReaderResId > 0) {
            officeView = LayoutInflater.from(context).inflate(officeReaderResId, null)
            val params = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
            officeView?.layoutParams = params
            addView(officeView)
        }
    }

    private fun initAdsBottom() {
        if (adsViewBotResId > 0) {
            adsViewBot = LayoutInflater.from(context).inflate(adsViewBotResId, null)
            val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            adsViewBot?.layoutParams = params
            this.addView(adsViewBot)
        }
    }

    private fun initAdsTop() {
        if (adsViewTopResId > 0) {
            adsViewTop = LayoutInflater.from(context).inflate(adsViewTopResId, null)
            val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            adsViewTop?.layoutParams = params
            this.addView(adsViewTop)
        }
    }

    fun setupReaderView(): Boolean {
        return when (ReaderUtils.getFileFormat(filePath)) {
            ReaderUtils.FILE_PDF -> {
                officeReaderResId =
                    if (ReaderManager.getInstance().readerConfiguration.typePdfReader
                        == ReaderConfiguration.PDF_WITH_MU
                    ) {
                        R.layout.partial_mu_pdf_view
                    } else {
                        R.layout.partial_reader_view
                    }
                true
            }
            ReaderUtils.FILE_NONE -> false
            else -> {
                officeReaderResId = R.layout.partial_office_reader
                true
            }
        }
    }

    fun openFile(password: String? = null) {
        val file = File(filePath)
        if (file.exists() && file.length() > 0) {
            when (officeView) {
                is PDFView -> {
                    renderPDFReaderView(file, password)
                }
                is MuPDFReaderView -> {
                    renderMuPDFReaderView(file, password)
                }
                else -> {
                    renderOfficeReaderView(file)
                }
            }
        } else {
            officeViewListener?.onLoadError(Throwable("File not found!"))
        }
    }

    private fun renderPDFReaderView(file: File, password: String? = null) {
        (officeView as PDFView).fromFile(file)
            .password(password)
            .enableSwipe(true)
            .swipeHorizontal(isHorizontalScrolling)
            .enableDoubletap(true)
            .defaultPage(0)
            .spacing(6)
            .autoSpacing(false)
            .onPageChange { page, pageCount ->
                officeViewListener?.onPageChange(page, pageCount)
            }
            .onError { thrown ->
                officeViewListener?.onLoadError(thrown)
            }
            .onLoad { pageNum ->
                officeViewListener?.onLoadComplete(pageNum)
            }
            .onTap {
                //called on single tap, return true if handled, false to toggle scroll handle visibility
                officeViewListener?.onHit(it)
                true
            }
            .scrollHandle(scrollHandle)
            .load()
    }

    private fun renderMuPDFReaderView(file: File, password: String? = null) {
        createMuPdfCore(file.path)
        if (muPdfCore == null) {
            officeViewListener?.onLoadError(Throwable("Load file error!"))
            return
        }
        val mupdfViewer = officeView as MuPDFReaderView
        if (muPdfCore!!.needsPassword()) {
            val pass = muPdfCore!!.authenticatePassword(password)
            if (!pass) {
                officeViewListener?.onLoadError(Throwable("Wrong password!"))
                return
            }
        }
        mupdfViewer.adapter = MuPDFPageAdapter(context, muPdfCore)
        officeViewListener?.onLoadComplete(muPdfCore!!.countPages())
        mupdfViewer.setHorizontalScrolling(isHorizontalScrolling)
        setMuPdfViewEvent(muPdfCore!!.countPages())
    }

    private fun renderOfficeReaderView(file: File) {
        val allDocView = officeView as DocumentView
        allDocView.setListener(object : DocumentViewListener {
            override fun openFileSuccessfully() {
                officeViewListener?.onLoadComplete(0)
            }

            override fun openFileFailure() {
                officeViewListener?.onLoadError(Throwable("Unknown error"))
            }

            override fun onSingleTapUp() {
                officeViewListener?.onHit(null)
            }

            override fun onScrolling() {
                officeViewListener?.onDocMotion()
            }
        })
        allDocView.onOpenFile(file.path)
    }

    private fun createMuPdfCore(path: String) {
        try {
            muPdfCore = MuPDFCore(context, path)
            //New: delete old directory data
            OutlineActivityData.set(null)
        } catch (e: Exception) {
            officeViewListener?.onLoadError(e)
        }
    }

    private fun setMuPdfViewEvent(totalPageNumber: Int) {
        (officeView as MuPDFReaderView).setListener(object : MuPDFReaderViewListener {
            override fun onMoveToChild(page: Int) {
                officeViewListener?.onPageChange(page, totalPageNumber)
            }

            override fun onTapMainDocArea() {
                officeViewListener?.onTapMainDocArea()
            }

            override fun onDocMotion() {
                officeViewListener?.onDocMotion()
            }

            override fun onHit(hit: Hit?) {
                officeViewListener?.onHit(hit)
            }

            override fun onSelectText(eventX: MotionEvent?, eventY: MotionEvent?) {
                officeViewListener?.onTextSelect(eventX, eventY)
            }

        })
    }

    fun getToolBarViewRoot(): View? {
        return toolBar?.rootView
    }

    fun getAdsTopViewRoot(): View? {
        return adsViewTop?.rootView
    }

    fun getAdsBotViewRoot(): View? {
        return adsViewBot?.rootView
    }

    fun disposeView() {
        if (officeView is MuPDFReaderView) {
            muPdfCore?.onDestroy()
        } else if (officeView is DocumentView) {
            (officeView as DocumentView).dispose()
        }
    }
}