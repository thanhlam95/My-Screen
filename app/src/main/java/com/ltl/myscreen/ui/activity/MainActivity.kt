package com.ltl.myscreen.ui.activity

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApInterstitialAd
import com.ads.control.billing.AppPurchase
import com.ads.control.funtion.PurchaseListener
import com.apero.selectmedia.select.SelectMediaActivity
import com.casttv.IConnectTV
import com.casttv.connect_sdk_tv.DevicesScanningActivity
import com.casttv.dialog.DialogConnectToTvStatus
import com.casttv.service.ForegroundService
import com.casttv.utils.Constants
import com.casttv.utils.Constants.CONNECT_DEVICE_FALSE
import com.casttv.utils.Constants.TIME_OUT_CONNECT_DEVICE
import com.casttv.utils.Constants.connectableDevice
import com.casttv.utils.Constants.mTV
import com.casttv.utils.DialogUtils
import com.connectsdk.device.ConnectableDevice
import com.connectsdk.device.ConnectableDeviceListener
import com.connectsdk.service.DeviceService
import com.connectsdk.service.command.ServiceCommandError
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityMainBinding
import com.ltl.myscreen.ui.activity.docreader.ReadAllDocActivity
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


class MainActivity : BaseActivity<ActivityMainBinding>(R.layout.activity_main), IConnectTV {
    private var isRequestPermissionAndroid11 = false
    private var TAG = "MainActivity"

    val EXTDIR_REQUEST_CODE = 99

    private val OPEN_DIRECTORY_REQUEST_CODE = 909
    private final val REQUEST_CODE_FILE_OFFICE = 2
    private final val REQUEST_CODE_FILE_MEDIA = 1
    var mimeTypes = arrayOf(
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",  // .doc & .docx
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",  // .ppt & .pptx
        "application/vnd.ms-excel",
        "text/plain",
        "application/vnd.ms-word.document.macroenabled.12",
        "application/vnd.ms-excel.addin.macroenabled.12",
        "application/vnd.ms-excel.template.macroenabled.12",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",  // .xls & .xlsx
        "application/pdf",
        "application/msword",
    )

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
//            AperoAd.getInstance().showInterstitialAdByTimes(
//                this,
//                App.getInstance().getStorageCommon().interstitialAdCastTv,
//                object :
//                    AperoAdCallback() {
//                    override fun onNextAction() {
            if (hasPermissions(PERMISSIONS_READ)) {
                WebViewActivity.startGoogle(this@MainActivity)
            } else {
                requestPermissions(
                    PERMISSIONS_READ,
                    EXTDIR_REQUEST_CODE
                )
            }
//                    }
//                }, true
//            )
        }
        binding.imgYoutube.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("select_youtube")

            if (hasPermissions(PERMISSIONS_READ)) {
                WebViewActivity.startYoutube(this@MainActivity)
            } else {
                requestPermissions(
                    PERMISSIONS_READ,
                    EXTDIR_REQUEST_CODE
                )
            }

        }
        binding.ctlVideoPlayer.setOnClickListener {
            handleConnectToggle()
/*            FirebaseAnalyticUtils.logTrackingEventName("select_video")
            if (hasPermissions(PERMISSIONS_READ)) {
                startActivity(Intent(this@MainActivity, ListVideoActivity::class.java))
            } else {
                requestPermissions(
                    PERMISSIONS_READ,
                    EXTDIR_REQUEST_CODE
                )
            }*/

            /*            AperoAd.getInstance().forceShowInterstitial(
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
                        )*/
        }

        binding.imgPDF.setOnClickListener{
            FirebaseAnalyticUtils.logTrackingEventName("view_pdf")
            selectFileOffice(FILE_PDF)
        }
        binding.imgDoc.setOnClickListener{
            FirebaseAnalyticUtils.logTrackingEventName("view_doc")
            selectFileOffice(FILE_DOC)
        }
        binding.imgExcel.setOnClickListener{
            FirebaseAnalyticUtils.logTrackingEventName("view_excel")
            selectFileOffice(FILE_EXCEL)
        }
        binding.imgPPT.setOnClickListener{
            FirebaseAnalyticUtils.logTrackingEventName("view_ppt")
            selectFileOffice(FILE_PPT)
        }

        loadAds()

        AppPurchase.getInstance().setPurchaseListener(
            object : PurchaseListener {
                override fun onProductPurchased(p0: String?, p1: String?) {
                    finish()
                    startActivity(Intent(this@MainActivity, MainActivity::class.java))
                }

                override fun displayErrorMessage(p0: String?) {

                }

                override fun onUserCancelBilling() {

                }

            })

        setDialogCast()
    }


    private fun setDialogCast() {
        connectStatusDialog = DialogConnectToTvStatus(this) {
            connectDevice(it)
            handlerTimeOut?.postDelayed(
                runnable,
                TIME_OUT_CONNECT_DEVICE
            )
        }
        connectingDialog = DialogUtils.createDialogConnecting(this) {
            disconnectDevice()
            connectStatusDialog.dismiss()
            handlerTimeOut?.removeCallbacks(runnable)
        }
    }
    private lateinit var connectStatusDialog: DialogConnectToTvStatus
    private var isConnectedCastTv = false
    private lateinit var connectingDialog: Dialog
    private var isDisconnect = false


    private var handlerTimeOut: Handler? = null
    private var runnable: Runnable = Runnable {
        disconnectDevice()
        connectingDialog.dismiss()
        if (isConnectedCastTv) {
            connectStatusDialog.dismiss()
        } else {
            connectStatusDialog.progressConnectStatus(CONNECT_DEVICE_FALSE)
            connectStatusDialog.show()
        }
    }
    private var resultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val isConnectDevice = result.data?.getBooleanExtra(
                    Constants.ACTION_CONNECT_DEVICES,
                    true
                )
                if (isConnectDevice == true) {
                    Constants.connectableDevice?.let {
                        connectStatusDialog.device = it
                        if (isConnectedCastTv) {
                            connectingDialog.dismiss()
                        } else {
                            connectingDialog.show()
                        }
                        connectDevice(it)
                        handlerTimeOut?.postDelayed(
                            runnable,
                            TIME_OUT_CONNECT_DEVICE
                        )
                    }
                } else {
                    disconnectDevice()
                }
            }
        }


    private fun disconnectDevice() {
        sendActionToService()
        isDisconnect = true
    }
    private fun connectDevice(device: ConnectableDevice?) {
        if (mTV != null) {
            mTV = null
        }
        mTV = device
        mTV?.addListener(deviceListener)
        mTV?.connect()
        if (isConnectedCastTv) {
            connectingDialog.dismiss()
        } else {
            connectingDialog.show()
        }
    }
    private fun sendActionToService() {
        val intentService = Intent(this, ForegroundService::class.java)
        intentService.putExtra("action_service", ForegroundService.ACTION_STOP)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Handler(Looper.getMainLooper()).post {
                startForegroundService(intentService)
            }
        } else {
            startService(intentService)
        }
    }


    private val deviceListener: ConnectableDeviceListener = object : ConnectableDeviceListener {
        override fun onPairingRequired(
            device: ConnectableDevice,
            service: DeviceService,
            pairingType: DeviceService.PairingType
        ) {
            when (pairingType) {
                DeviceService.PairingType.FIRST_SCREEN -> {
                }

                DeviceService.PairingType.PIN_CODE -> {
                }

                DeviceService.PairingType.NONE -> {
                }

                else -> {
                }
            }
        }

        override fun onConnectionFailed(device: ConnectableDevice, error: ServiceCommandError) {
            connectFailed(mTV)
            Constants.serviceId = ""
            Looper.getMainLooper()?.let {
                Handler(it).post {
                    val iConnectTV: IConnectTV = this@MainActivity
                    iConnectTV.onFail()
                }
            }
        }

        override fun onDeviceReady(device: ConnectableDevice) {
            Constants.serviceId = device.serviceId
            Looper.getMainLooper()?.let {
                Handler(it).post {
                    val iConnectTV: IConnectTV = this@MainActivity
                    iConnectTV.onConnect()
                }
            }
        }

        override fun onDeviceDisconnected(device: ConnectableDevice) {
            connectEnded()
            Constants.serviceId = ""
            Looper.getMainLooper()?.let {
                Handler(it).post {
                    val iConnectTV: IConnectTV = this@MainActivity
                    iConnectTV.onDisconnect()
                    if (connectingDialog.isShowing) {
                        connectingDialog.dismiss()
                    }
                    if (connectingDialog.isShowing) {
                        connectingDialog.dismiss()
                    }
                }
            }
        }

        override fun onCapabilityUpdated(
            device: ConnectableDevice,
            added: List<String>,
            removed: List<String>
        ) {
        }
    }

    override fun onConnect() {
/*        if (mTV != null) {
            isConnectedCastTv = true
            binding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv_success)
            connectStatusDialog.progressConnectStatus(CONNECT_DEVICE_SUCCESS)
            connectStatusDialog.dismiss()
            connectingDialog.dismiss()
            handlerTimeOut?.removeCallbacks(runnable)
            Utils.showCustomToast(
                myContext,
                R.drawable.ic_check_toast,
                getString(R.string.connect_to_tv_success)
            )
        }*/
    }

    override fun onDisconnect() {
/*        try {
            if (isConnectedCastTv) {
                Toast.makeText(
                    myContext,
                    getString(R.string.disconnect_tv),
                    Toast.LENGTH_SHORT
                ).show()
                isConnectedCastTv = false
            }
            mTV = null
            connectableDevice = null
            binding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        handlerTimeOut?.removeCallbacks(runnable)*/
    }

    override fun onFail() {
/*        binding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
        Toast.makeText(myContext, getString(R.string.failed), Toast.LENGTH_SHORT).show()
        connectStatusDialog.progressConnectStatus(CONNECT_DEVICE_FALSE)
        if (isConnectedCastTv) {
            connectStatusDialog.dismiss()
        } else {
            connectStatusDialog.progressConnectStatus(CONNECT_DEVICE_FALSE)
            connectStatusDialog.show()
        }
        connectingDialog.dismiss()*/
    }
    fun connectFailed(device: ConnectableDevice?) {
        if (device != null) Log.d("2ndScreenAPP", "Failed to connect to " + device.ipAddress)
        if (mTV != null) {
            mTV?.removeListener(deviceListener)
            mTV?.disconnect()
            mTV = null
        }
    }

    fun connectEnded() {
        mTV?.removeListener(deviceListener)
        mTV = null
    }
    private fun handleConnectToggle() {
//        if (networkConnectivity.isConnected()) {
//            AdInterUtils.showInterScanning(myContext) {
                resultLauncher.launch(
                    Intent(
                        this,
                        DevicesScanningActivity::class.java
                    )
                )
//            }
//        } else {
//            DialogUtils.showNoInternetDialog(
//                myActivity,
//                onRetryClick = {
//                    handleConnectToggle()
//                },
//                onCancelClick = {}
//            )
//        }
    }
    private fun selectFileOffice(type: Int) {

        /*
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                    if (Environment.isExternalStorageManager()) {
                        openFileOffice(type)
                    } else {
                        requestPermissionAndroid11()
                    }
                } else
                 */
        if (!checkPermission(getPermission())) {
            requestPermissions(getPermission(), REQUEST_CODE_FILE_OFFICE)
        } else {
            openFileOffice(type)
        }

    }


    private fun openFileOffice(typeFile: Int) {

        /*        when(type){
                    FILE_PDF ->             startActivity(Intent(this, FileOfficeActivity::class.java))
                    FILE_DOC ->             startActivity(Intent(this, FileOfficeActivity::class.java))
                    FILE_EXCEL ->             startActivity(Intent(this, FileOfficeActivity::class.java))
                    FILE_PPT ->             startActivity(Intent(this, FileOfficeActivity::class.java))
                }
                FileOfficeActivity.start(this, type)

                */
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);

            // mimeTypes = mimeTypes
        }

        startActivityForResult(intent, OPEN_DIRECTORY_REQUEST_CODE)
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
                    Log.e(TAG, "onInterstitialLoad: ads_native_cast_tv")

                    App.getInstance().getStorageCommon().interstitialAdCastTv = interstitialAd
                }

                override fun onAdFailedToLoad(adError: ApAdError?) {
                    super.onAdFailedToLoad(adError)
                    Log.e(TAG, "onAdFailedToLoad: ads_native_cast_tv")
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Log.e(">>>>>>", "check")
        if (requestCode == OPEN_DIRECTORY_REQUEST_CODE
            && resultCode == Activity.RESULT_OK
        ) {
            // The result data contains a URI for the document or directory that
            // the user selected.
            data?.data?.also { uri ->
                openFile2(uri)
            }
        }

    }

    fun openFile2(pickerInitialUri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(pickerInitialUri, "application/*")
        intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
        startActivity(intent)
    }

    private fun openFile(uri: Uri) {
        Log.d(TAG, "openFile: $uri")

        if (uri.path!!.endsWith(".pdf")) {
            PdfViewActivity.start(this, uri)
            return
        }
        val i = Intent(this, ReadAllDocActivity::class.java)
//        i.putExtra(MainConstant.INTENT_FILED_FILE_URI, uri)
        i.data = uri
        i.action = Intent.ACTION_VIEW
        startActivity(i)
    }

}