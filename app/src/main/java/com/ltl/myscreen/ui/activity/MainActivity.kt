package com.ltl.myscreen.ui.activity

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApInterstitialAd
import com.ads.control.billing.AppPurchase
import com.ads.control.funtion.PurchaseListener
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityMainBinding
import com.ltl.myscreen.ui.base.BaseActivity
import com.ltl.myscreen.utils.FileUtils.FILE_DOC
import com.ltl.myscreen.utils.FileUtils.FILE_EXCEL
import com.ltl.myscreen.utils.FileUtils.FILE_PDF
import com.ltl.myscreen.utils.FileUtils.FILE_PPT
import com.ltl.myscreen.utils.FirebaseAnalyticUtils
import com.ltl.myscreen.utils.SharePreferenceUtils
import com.ltl.myscreen.utils.Util.Companion.reviewApp
import com.rate.control.CallbackListener
import com.rate.control.funtion.RateUtils

class MainActivity : BaseActivity<ActivityMainBinding>(R.layout.activity_main) {
    private var isRequestPermissionAndroid11 = false

    val EXTDIR_REQUEST_CODE = 99
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.ctlScreenCast.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("select_cast_tv")
            AperoAd.getInstance().forceShowInterstitial(
                this,
                App.getInstance().getStorageCommon().interstitialAdCastTv,
                object :
                    AperoAdCallback() {
                    override fun onNextAction() {
                        startActivity(Intent(this@MainActivity, ConnectActivity::class.java))
                    }
                }, true
            )
        }

        binding.imgGoogle.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("select_google")
            AperoAd.getInstance().forceShowInterstitial(
                this,
                App.getInstance().getStorageCommon().interstitialAdCastTv,
                object :
                    AperoAdCallback() {
                    override fun onNextAction() {
                        if (hasPermissions(PERMISSIONS_READ)) {
                            WebViewActivity.startGoogle(this@MainActivity)
                        } else {
                            requestPermissions(
                                PERMISSIONS_READ,
                                EXTDIR_REQUEST_CODE
                            )
                        }
                    }
                }, true
            )
        }
        binding.imgYoutube.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("select_youtube")
            AperoAd.getInstance().forceShowInterstitial(
                this,
                App.getInstance().getStorageCommon().interstitialAdCastTv,
                object :
                    AperoAdCallback() {
                    override fun onNextAction() {
                        if (hasPermissions(PERMISSIONS_READ)) {
                            WebViewActivity.startYoutube(this@MainActivity)
                        } else {
                            requestPermissions(
                                PERMISSIONS_READ,
                                EXTDIR_REQUEST_CODE
                            )
                        }
                    }
                }, true
            )
        }
        binding.ctlVideoPlayer.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("select_video")
            AperoAd.getInstance().forceShowInterstitial(
                this,
                App.getInstance().getStorageCommon().interstitialAdCastTv,
                object :
                    AperoAdCallback() {
                    override fun onNextAction() {
                        if (hasPermissions(PERMISSIONS_READ)) {
                            startActivity(Intent(this@MainActivity, ListVideoActivity::class.java))
                        } else {
                            requestPermissions(
                                PERMISSIONS_READ,
                                EXTDIR_REQUEST_CODE
                            )
                        }
                    }
                }, true
            )
        }

        binding.imgPDF.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("view_pdf")
            selectFileOffice(FILE_PDF)
        }
        binding.imgDoc.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("view_doc")
            selectFileOffice(FILE_DOC)
        }
        binding.imgExcel.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("view_excel")
            selectFileOffice(FILE_EXCEL)
        }
        binding.imgPPT.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("view_ppt")
            selectFileOffice(FILE_PPT)
        }

        loadAds()

        AppPurchase.getInstance().setPurchaseListener(object : PurchaseListener {
            override fun onProductPurchased(p0: String?, p1: String?) {
                finish()
                startActivity(Intent(this@MainActivity, MainActivity::class.java))
            }

            override fun displayErrorMessage(p0: String?) {

            }

            override fun onUserCancelBilling() {

            }

        })
    }

    private fun selectFileOffice(type: Int) {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            if (Environment.isExternalStorageManager()) {
                openFileOffice(type)
            } else {
                requestPermissionAndroid11()
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!checkPermission(getPermission())) {
                requestPermissions(getPermission(), 2)
            } else {
                openFileOffice(type)

            }
        } else {
            openFileOffice(type)

        }

    }

    private fun openFileOffice(type: Int) {

/*        when(type){
            FILE_PDF ->             startActivity(Intent(this, FileOfficeActivity::class.java))
            FILE_DOC ->             startActivity(Intent(this, FileOfficeActivity::class.java))
            FILE_EXCEL ->             startActivity(Intent(this, FileOfficeActivity::class.java))
            FILE_PPT ->             startActivity(Intent(this, FileOfficeActivity::class.java))
        }*/
        FileOfficeActivity.start(this, type)
    }


    @RequiresApi(api = Build.VERSION_CODES.R)
    private fun requestPermissionAndroid11() {
        if (!Environment.isExternalStorageManager()) {
            val builder = AlertDialog.Builder(this)
            builder.setTitle(getString(R.string.title_request_permission))
            builder.setMessage(getString(R.string.request_permission_all_file))
            builder.setPositiveButton(getString(R.string.ok)) { dialog, which ->
                isRequestPermissionAndroid11 = true
                val intent = Intent()
                intent.action = Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION
                val uri = Uri.fromParts("package", packageName, null)
                intent.data = uri
                startActivity(intent)
            }
            builder.setNegativeButton(getString(R.string.cancel)) { dialog, which -> }
            builder.create().show()
        }
    }

    override fun onBackPressed() {

        if (!SharePreferenceUtils.isNumberExitShowRate(this)) {
            RateUtils.showCustomRateDialog(this, object : CallbackListener {
                override fun onMaybeLater() {
                    finish()
                }

                override fun onRating(rating: Float, feedback: String?) {
                    if (rating >= 4.0f) {
                        SharePreferenceUtils.forceRated(this@MainActivity)
                        reviewApp(this@MainActivity, true)
                    } else {
                        SharePreferenceUtils.forceRated(this@MainActivity)
                        Toast.makeText(this@MainActivity, "Thank you", Toast.LENGTH_SHORT).show()
                        super@MainActivity.onBackPressed()
                    }
                }
            })
        } else {
            super.onBackPressed()
        }
    }

    private fun loadAds() {
        if (AppPurchase.getInstance().isPurchased) {
            binding.includeNative.flShimemr.shimmerContainerNative.stopShimmer()
            binding.includeNative.flShimemr.shimmerContainerNative.visibility =
                View.GONE
            binding.includeNative.frAds.visibility = View.GONE
            return
        }
        App.getInstance().getStorageCommon().nativeMain?.observe(this) {
            if (!AppPurchase.getInstance().isPurchased(this)) {
                if (it != null) {
                    if (it.isLoadFail) {
                        binding.includeNative.flShimemr.shimmerContainerNative.stopShimmer()
                        binding.includeNative.flShimemr.shimmerContainerNative.visibility =
                            View.GONE
                        binding.includeNative.frAds.visibility = View.GONE
                    } else {
                        AperoAd.getInstance()
                            .populateNativeAdView(
                                this,
                                it,
                                binding.includeNative.frAds,
                                binding.includeNative.flShimemr.shimmerContainerNative
                            )

                    }
                }

            }
        }

        loadInterCastTv()
    }

    private fun loadInterCastTv() {
        if (App.getInstance().getStorageCommon().interstitialAdCastTv == null || App.getInstance()
                .getStorageCommon().interstitialAdCastTv.isNotReady
        ) {
            AperoAd.getInstance().getInterstitialAds(this, BuildConfig.ads_inter_cast_tv, object :
                AperoAdCallback() {
                override fun onInterstitialLoad(interstitialAd: ApInterstitialAd?) {
                    super.onInterstitialLoad(interstitialAd)
                    App.getInstance().getStorageCommon().interstitialAdCastTv = interstitialAd
                }
            })

        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String?>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == EXTDIR_REQUEST_CODE) {
            if (hasPermissions(PERMISSIONS_READ)) {
                startActivity(Intent(this, ListVideoActivity::class.java))
            }
        }
    }
}