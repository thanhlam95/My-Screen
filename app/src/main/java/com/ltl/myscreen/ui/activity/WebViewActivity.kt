package com.ltl.myscreen.ui.activity

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ltl.myscreen.App
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityMainBinding
import com.ltl.myscreen.databinding.ActivityWebViewBinding
import com.ltl.myscreen.ui.base.BaseActivity
import com.ltl.myscreen.utils.FirebaseAnalyticUtils

class WebViewActivity : BaseActivity<ActivityWebViewBinding>(R.layout.activity_web_view) {
    private var webLink = "https://www.youtube.com/"

    companion object {
        fun startYoutube(context: Context) {
            val intent = Intent(context, WebViewActivity::class.java)
            intent.putExtra("key", "youtube")
            context.startActivity(intent)
        }

        fun startGoogle(context: Context) {
            val intent = Intent(context, WebViewActivity::class.java)
            intent.putExtra("key", "google")
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val key = intent.getStringExtra("key")
        if (key == "youtube") {
            webLink = "https://www.youtube.com/"
            binding.tvTitle.text = getString(R.string.youtube)
        } else {
            webLink = "https://www.google.com/"
            binding.tvTitle.text = getString(R.string.google)
        }
        binding.ivBack.setOnClickListener { finish() }
        binding.webView.settings.javaScriptEnabled = true
        binding.webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(webView: WebView, str: String) {

            }

            override fun onLoadResource(webView: WebView, str: String) {


            }
        }

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(webView: WebView, i: Int) {
                super.onProgressChanged(webView, i)

            }
        }
        binding.webView.loadUrl(webLink)

        binding.imgCast.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("click_cast_video_web")
            AperoAd.getInstance().forceShowInterstitial(
                this,
                App.getInstance().getStorageCommon().interstitialAdCastTv,
                object :
                    AperoAdCallback() {
                    override fun onNextAction() {
                        startActivity(Intent(this@WebViewActivity, ConnectActivity::class.java))
                    }
                }, true
            )
        }
    }
}