package com.ltl.myscreen.ui.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.ads.control.ads.AperoAd
import com.github.barteksc.pdfviewer.util.FitPolicy
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityPdfViewBinding
import com.ltl.myscreen.ui.base.BaseActivity
import java.io.File

class PdfViewActivity : BaseActivity<ActivityPdfViewBinding>(R.layout.activity_pdf_view) {

    companion object {
        const val PATH_PDF = "path_pdf"
        const val URI_PDF = "uri_pdf"
        fun start(context: Context, path: String) {
            val intent = Intent(context, PdfViewActivity::class.java)
            intent.putExtra(PATH_PDF, path)
            context.startActivity(intent)
        }

        fun start(context: Context, uri: Uri) {
            val intent = Intent(context, PdfViewActivity::class.java)
            intent.putExtra(URI_PDF, uri)
            context.startActivity(intent)
        }
    }

    private var pathPdf: String? = ""
    private var uriPdf: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.include.ivBack.setOnClickListener { finish() }
        binding.include.tvTitle.text = getString(R.string.list_video)

        uriPdf = intent.getParcelableExtra<Uri>(URI_PDF)
        if (uriPdf == null)
            pathPdf = intent.getStringExtra(PATH_PDF)
        if (uriPdf != null) {
            binding.pdfView.fromUri(uriPdf)
                .pages(0, 2, 1, 3, 3, 3) // all pages are displayed by default
                .enableSwipe(true) // allows to block changing pages using swipe
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .defaultPage(0)

                .enableAnnotationRendering(false) // render annotations (such as comments, colors or forms)
                .password(null)
                .scrollHandle(null)
                .enableAntialiasing(true) // improve rendering a little bit on low-res screens
                // spacing between pages in dp. To define spacing color, set view background
                .spacing(0)
                .autoSpacing(false) // add dynamic spacing to fit each page on its own on the screen
                .pageFitPolicy(FitPolicy.WIDTH) // mode to fit pages in the view
                .fitEachPage(false) // fit each page to the view, else smaller pages are scaled relative to largest page.
                .pageSnap(false) // snap pages to screen boundaries
                .pageFling(false) // make a fling change only a single page like ViewPager
                .nightMode(false) // toggle night mode
                .load();
        } else {
            binding.pdfView.fromFile(File(pathPdf))
                .pages(0, 2, 1, 3, 3, 3) // all pages are displayed by default
                .enableSwipe(true) // allows to block changing pages using swipe
                .swipeHorizontal(false)
                .enableDoubletap(true)
                .defaultPage(0)

                .enableAnnotationRendering(false) // render annotations (such as comments, colors or forms)
                .password(null)
                .scrollHandle(null)
                .enableAntialiasing(true) // improve rendering a little bit on low-res screens
                // spacing between pages in dp. To define spacing color, set view background
                .spacing(0)
                .autoSpacing(false) // add dynamic spacing to fit each page on its own on the screen
                .pageFitPolicy(FitPolicy.WIDTH) // mode to fit pages in the view
                .fitEachPage(false) // fit each page to the view, else smaller pages are scaled relative to largest page.
                .pageSnap(false) // snap pages to screen boundaries
                .pageFling(false) // make a fling change only a single page like ViewPager
                .nightMode(false) // toggle night mode
                .load();
        }
        AperoAd.getInstance().loadBanner(this, BuildConfig.ad_banner_id)

    }
}