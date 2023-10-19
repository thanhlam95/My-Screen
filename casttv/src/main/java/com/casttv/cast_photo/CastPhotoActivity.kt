package com.casttv.cast_photo

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.appcompat.content.res.AppCompatResources
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.casttv.DialogUtil
import com.casttv.IConnectTV
import com.casttv.base.BaseActivity
import com.casttv.base.BaseFragment
import com.casttv.cast_video_audio.CastVideoAudioActivity
import com.casttv.connect_sdk_tv.DevicesScanningActivity
import com.casttv.dialog.DialogConnectToTvStatus
import com.casttv.modle.TypeModel
import com.casttv.service.ForegroundService
import com.casttv.utils.Constants
import com.bumptech.glide.Glide
import com.casttv.AppControl
import com.casttv.R
import com.casttv.cast_photo.adapter.CastPhotoAdapter
import com.casttv.databinding.ActivityCastPhotoBinding
import com.casttv.utils.DialogUtils
import com.connectsdk.device.ConnectableDevice
import com.connectsdk.device.ConnectableDeviceListener
import com.connectsdk.service.DeviceService
import com.connectsdk.service.capability.MediaControl
import com.connectsdk.service.capability.MediaPlayer
import com.connectsdk.service.command.ServiceCommandError
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.reflect.KClass


class CastPhotoActivity : BaseActivity<CastPhotoViewModel, ActivityCastPhotoBinding>(), IConnectTV {
    companion object {
        private const val TYPE_MEDIA = "image"
    }

    lateinit var model: ArrayList<TypeModel>
    private lateinit var listImage: MutableList<TypeModel>
    private lateinit var photoSelect: String
    private lateinit var photoPath: String
    private lateinit var photoName: String
    private lateinit var photoType: String
    private lateinit var app: AppControl
    private var mediaPlayer: MediaPlayer? = null
    private var mediaControl: MediaControl? = null
    private var countClickRotate = 0
    private var checkAllowClickRotate = false
    private var typeModel: TypeModel? = null
    private var photoPosition = 0
    private var isCasted = false
    private lateinit var connectStatusDialog: DialogConnectToTvStatus
    private var isActionCastByUser = false
    private var isDisconnect = false
    private var isConnectedCastTv = false
    lateinit var adapter: CastPhotoAdapter

    private lateinit var connectingDialog: Dialog
    private var runnable: Runnable = Runnable {
        disconnectDevice()
        connectingDialog.dismiss()
        connectStatusDialog.progressConnectStatus(Constants.CONNECT_DEVICE_FALSE)
        connectStatusDialog.show()
    }
    private var handlerTimeOut: Handler? = null

    enum class DataPhotoHolder {
        INSTANCE;

        private var listTypeModel: List<TypeModel>? = null

        companion object {
            fun hasData(): Boolean {
                return INSTANCE.listTypeModel != null
            }

            var data: List<TypeModel>?
                get() {
                    val retList = INSTANCE.listTypeModel
                    INSTANCE.listTypeModel = null
                    return retList
                }
                set(objectList) {
                    INSTANCE.listTypeModel = objectList
                }
        }
    }

    private val broadCastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            typeModel = intent?.getParcelableExtra("typeModel")
            when (intent?.getIntExtra("action", -1)) {
                ForegroundService.ACTION_IDLE -> {
                    checkAllowClickRotate = true
                }

                ForegroundService.ACTION_STOP -> {
                    if (isDisconnect) {
                        isDisconnect = false
                        Constants.mTV?.let {
                            if (Constants.mTV?.isConnected!!) {
                                Constants.mTV?.disconnect()
                            }
                            Constants.mTV?.removeListener(deviceListener)
                            Constants.mTV = null
                            Looper.getMainLooper()?.let {
                                Handler(it).post {
                                    val iConnectTV: IConnectTV = AppControl.getOnConnectTV()
                                    iConnectTV.onDisconnect()
                                }
                            }
                        }
                    }
                    // finish()
                }
            }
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocalBroadcastManager.getInstance(this).registerReceiver(
            broadCastReceiver, IntentFilter(
                "send_data_to_activity"
            )
        )
        handlerTimeOut = Handler(Looper.getMainLooper())
    }

    override fun onResume() {
        super.onResume()
//        if (Constants.mTV == null || Constants.mTV?.isConnected != true) {
//            AdInterUtils.loadInterScanning(this)
//        }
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
            connectFailed(Constants.mTV)
            Constants.serviceId = ""
            Looper.getMainLooper()?.let {
                Handler(it).post {
                    val iConnectTV: IConnectTV = AppControl.getOnConnectTV()
                    iConnectTV.onFail()
                }
            }
        }

        override fun onDeviceReady(device: ConnectableDevice) {
            Constants.serviceId = device.serviceId
            Looper.getMainLooper()?.let {
                Handler(it).post {
                    val iConnectTV: IConnectTV = AppControl.getOnConnectTV()
                    iConnectTV.onConnect()
                    lifecycleScope.launch {
                        delay(800)
                        if (isActionCastByUser) {
                            isCasted = true
                            startToService(model[photoPosition])
                        }
                    }
                }
            }
        }

        override fun onDeviceDisconnected(device: ConnectableDevice) {
            connectEnded()
            Constants.serviceId = ""
            Looper.getMainLooper()?.let {
                Handler(it).post {
                    val iConnectTV: IConnectTV = AppControl.getOnConnectTV()
                    iConnectTV.onDisconnect()
                    if (connectingDialog.isShowing) {
                        connectingDialog.dismiss()
                        connectStatusDialog.progressConnectStatus(Constants.CONNECT_DEVICE_FALSE)
                        connectStatusDialog.show()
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

    override fun createViewModel(): Class<CastPhotoViewModel> = CastPhotoViewModel::class.java

    override fun getContentView(): Int = R.layout.activity_cast_photo

    override fun initView() {
        mDataBinding.imgBack.setOnClickListener {
            onBackPressed()
        }
        model = arrayListOf()
        listImage = arrayListOf()

        /* init App */
        app = AppControl()
        AppControl.setOnConnectTV(this)
        setDialogCast()

        if (Constants.mTV != null && Constants.mTV?.isConnected == true) {
            mediaPlayer = Constants.mTV?.getCapability(MediaPlayer::class.java)
            mediaControl = Constants.mTV?.getCapability(MediaControl::class.java)
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv_success)
        } else {
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
        }

        val bundle: Bundle? = intent.getBundleExtra(Constants.INTENT_BUNDLE_PHOTO)
        if (bundle != null) {
            if (DataPhotoHolder.hasData()) {
                listImage = DataPhotoHolder.data as MutableList<TypeModel>
            }
            photoSelect = bundle.getString(Constants.INTENT_BUNDLE_PHOTO_SELECT)!!
            photoPath = bundle.getString(Constants.INTENT_BUNDLE_PHOTO_PATH)!!
            photoName = bundle.getString(Constants.INTENT_BUNDLE_PHOTO_NAME)!!
            photoType = bundle.getString(Constants.INTENT_BUNDLE_PHOTO_DATA_TYPE)!!
            val data = TypeModel()
            data.path = photoPath
            data.name = photoName
            data.dataType = photoType
        }
        if (listImage.size > 0) {
            for (i in 0 until listImage.size) {
                if (photoSelect == listImage[i].path) {
                    model.add(
                        TypeModel(
                            id = listImage[i].id,
                            path = listImage[i].path,
                            image = listImage[i].path,
                            name = listImage[i].name,
                            size = listImage[i].size,
                            duration = listImage[i].duration,
                            dataType = listImage[i].dataType,
                            dateCreated = listImage[i].dateCreated,
                            folderPlaylist = listImage[i].folderPlaylist,
                            isSelect = true,
                            dateModified = 0
                        )
                    )
                } else {
                    model.add(
                        TypeModel(
                            id = listImage[i].id,
                            path = listImage[i].path,
                            image = listImage[i].path,
                            name = listImage[i].name,
                            size = listImage[i].size,
                            duration = listImage[i].duration,
                            dataType = listImage[i].dataType,
                            dateCreated = listImage[i].dateCreated,
                            folderPlaylist = listImage[i].folderPlaylist,
                            isSelect = false,
                            dateModified = 0
                        )
                    )
                }
            }
        }

        initAdapter()
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun bindViewModel() {
        for (i in model.indices) {
            if (model[i].isSelect) {
                photoPosition = i
                val file = File(model[i].path)
                Glide.with(this).load(file).into(mDataBinding.imgPhotoShow)
                mDataBinding.txtFileName.text = file.name
                if (photoPosition == 0) {
                    toggleBtnPrevious(false)
                }
                if (photoPosition >= model.size - 1) {
                    toggleBtnNext(false)
                }
            }
        }

        if (model.size == 1) {
            toggleBtnNext(false)
            toggleBtnPrevious(false)
        }

        mDataBinding.imgNext.setOnClickListener {
            var position = 0
            countClickRotate = 0
            //select position true
            for (i in model.indices) {
                if (model[i].isSelect) {
                    position = i
                }
            }

            if (position == model.size - 1) {
                Toast.makeText(this, getString(R.string.cannot_forward), Toast.LENGTH_SHORT).show()
            } else {
                //delete select
                for (i in model.indices) {
                    model[i].isSelect = false
                }

                model[position + 1].isSelect = true

                //scroll to position select
                val file = File(model[position + 1].path)
                Glide.with(this).load(file)
                    .into(mDataBinding.imgPhotoShow)

                mDataBinding.txtFileName.text = file.nameWithoutExtension

                startToService(model[position + 1])
                photoPosition += 1
                setToggleBtn()
                adapter.setSelectItem(photoPosition)
                toggleBtnPrevious(true)
            }
        }

        mDataBinding.imgPrevious.setOnClickListener {
            var position = 0
            countClickRotate = 0
            //select position true
            for (i in model.indices) {
                if (model[i].isSelect) {
                    position = i
                }
            }
            if (position == 0) {
                Toast.makeText(this, getString(R.string.cannot_back_cast), Toast.LENGTH_SHORT)
                    .show()
            } else {

                //delete select
                for (i in model.indices) {
                    model[i].isSelect = false
                }

                //check true to position select
                model[position - 1].isSelect = true

                //scroll to position select
                val file = File(model[position - 1].path)
                Glide.with(this).load(file)
                    .into(mDataBinding.imgPhotoShow)

                mDataBinding.txtFileName.text = file.nameWithoutExtension

                startToService(model[position - 1])
                photoPosition -= 1
                setToggleBtn()
                adapter.setSelectItem(photoPosition)
                toggleBtnNext(true)
            }
        }

        mDataBinding.imgConnect.setOnClickListener {
            hConnectToggle()
        }

        mDataBinding.txtCastTo.setOnClickListener {
            startCast()
        }

        mDataBinding.imgStartCast.setOnClickListener {
            startCast()
        }
    }


    private fun startToService(data: TypeModel) {
        if (Constants.mTV != null && Constants.mTV?.isConnected == true && isCasted) {
            toggleCasted(true)
            val intentService =
                Intent(this@CastPhotoActivity, ForegroundService::class.java)
            if (ForegroundService.isPlaying) {
                stopService(intentService)
            }
            intentService.putExtra("typeModelToForeGroundService", data)
            intentService.putExtra("typeMediaToForeGroundService", TYPE_MEDIA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Handler(Looper.getMainLooper()).post {
                    startForegroundService(intentService)
                }
            } else {
                startService(intentService)
            }
        }
    }

    private fun hConnectToggle() {
        if (Constants.mTV != null && Constants.mTV?.isConnected == true) {
            DialogUtil.showDialogDisconnectTV(this) {
                sendActionToService()
                isDisconnect = true
            }
        } else {
//            AdInterUtils.showInterScanning(this, false) {
                isActionCastByUser = false
                startActivityForResult(
                    Intent(
                        this,
                        DevicesScanningActivity::class.java
                    ),
                    1999
                )
//            }
        }
    }

    private fun setDialogCast() {
        connectStatusDialog = DialogConnectToTvStatus(this) {
            connectDevice(it)
            handlerTimeOut?.postDelayed(runnable, Constants.TIME_OUT_CONNECT_DEVICE)
        }
        connectingDialog = DialogUtils.createDialogConnecting(this) {
            disconnectDevice()
            connectStatusDialog.dismiss()
            handlerTimeOut?.removeCallbacks(runnable)
        }
    }


    override fun onConnect() {
        if (Constants.mTV != null) {
            isConnectedCastTv = true
            mediaPlayer = Constants.mTV?.getCapability(MediaPlayer::class.java)
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv_success)
            //connectStatusDialog.progressConnectStatus(Constants.CONNECT_DEVICE_SUCCESS)
            connectStatusDialog.dismiss()
            connectingDialog.dismiss()
            handlerTimeOut?.removeCallbacks(runnable)
//            Utils.showCustomToast(
//                this,
//                R.drawable.ic_check_toast,
//                getString(R.string.connect_to_tv_success)
//            )
        }
    }

    override fun onDisconnect() {
        try {
            if (isConnectedCastTv) {
                Toast.makeText(
                    this,
                    getString(R.string.stop_casting_successfully),
                    Toast.LENGTH_SHORT
                ).show()
                isConnectedCastTv = false
            }
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
            mediaPlayer = null
            if (isCasted) {
                sendActionToService()
                isCasted = false
                toggleCasted(false)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        handlerTimeOut?.removeCallbacks(runnable)
    }

    override fun onFail() {
        mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
        mediaPlayer = null
        Toast.makeText(this, getString(R.string.failed), Toast.LENGTH_SHORT).show()
        connectStatusDialog.progressConnectStatus(Constants.CONNECT_DEVICE_FALSE)
        connectStatusDialog.show()
        connectingDialog.dismiss()
    }

    /* Connect Failed */
    fun connectFailed(device: ConnectableDevice?) {
        if (device != null) Log.d("2ndScreenAPP", "Failed to connect to " + device.ipAddress)
        if (Constants.mTV != null) {
            Constants.mTV?.removeListener(deviceListener)
            Constants.mTV?.disconnect()
            Constants.mTV = null
        }
        mediaPlayer = null
    }

    /* Connect Ended */
    fun connectEnded() {
        Constants.mTV?.removeListener(deviceListener)
        Constants.mTV = null
        mediaPlayer = null
    }

    override fun onDestroy() {
        Constants.mTV?.removeListener(deviceListener)
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadCastReceiver)
        if (Constants.mTV != null && Constants.mTV?.isConnected == true && ForegroundService.isPlaying) {
            sendActionToService()
        }
        super.onDestroy()
    }

    override fun onBackPressed() {
        if (Constants.mTV != null && Constants.mTV?.isConnected == true && ForegroundService.isPlaying) {
            sendActionToService()
        }
        finish()
        super.onBackPressed()
    }

    override fun onFragmentResumed(fragment: BaseFragment<*, *>) {
    }

    override fun switchFragment(fragment: KClass<*>, bundle: Bundle?, addToBackStack: Boolean) {
    }

    private fun toggleBtnPrevious(isActive: Boolean) {
        if (isActive) {
            mDataBinding.imgPrevious.setImageDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.ic_bt_round_previous
                )
            )
            mDataBinding.imgPrevious.isEnabled = true
        } else {
            mDataBinding.imgPrevious.setImageDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.ic_bt_round_previous_disable
                )
            )
            mDataBinding.imgPrevious.isEnabled = false
        }
    }

    private fun toggleBtnNext(isActive: Boolean) {
        if (isActive) {
            mDataBinding.imgNext.setImageDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.ic_bt_round_next
                )
            )
            mDataBinding.imgNext.isEnabled = true
        } else {
            mDataBinding.imgNext.setImageDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.ic_bt_round_next_disable
                )
            )
            mDataBinding.imgNext.isEnabled = false
        }
    }

    private fun connectDevice(device: ConnectableDevice?) {
        Log.e("aperoAd", "CastPhotoActivity - connectDevice: ")
        if (Constants.mTV != null) {
            Constants.mTV?.disconnect()
            Constants.mTV = null
        }
        Constants.mTV = device
        Constants.mTV?.addListener(deviceListener)
        Constants.mTV?.connect()
        connectingDialog.show()
        //connectStatusDialog.progressConnectStatus(Constants.CONNECT_DEVICE_CONNECTING)
    }

    private fun toggleCasted(isCast: Boolean) {
        if (isCast) {
            mDataBinding.txtCastTo.setText(R.string.stop_cast)
            mDataBinding.imgStartCast.setImageResource(R.drawable.ic_stop)
        } else {
            mDataBinding.txtCastTo.setText(R.string.start_cast)
            mDataBinding.imgStartCast.setImageResource(R.drawable.ic_play)
        }
    }

    private fun initAdapter() {
        adapter = CastPhotoAdapter(this) {
            val file = File(it.path)
            Glide.with(this).load(file)
                .into(mDataBinding.imgPhotoShow)

            mDataBinding.txtFileName.text = file.name
            startToService(it)
            photoPosition = adapter.listItem.indexOf(it)
            if (photoPosition >= model.size - 1) {
                toggleBtnNext(false)
            }
            //delete select
            for (i in model.indices) {
                model[i].isSelect = false
            }

            //check true to position select
            it.isSelect = true
            startToService(it)
            setToggleBtn()
        }
        adapter.listItem = model
        for (i in model.indices) {
            if (model[i].isSelect) {
                photoPosition = i
            }
        }
        adapter.selectedPos = photoPosition
        mDataBinding.rvImage.adapter = adapter
        setToggleBtn()
    }

    private fun setToggleBtn() {
        if (photoPosition >= model.size - 1) {
            toggleBtnNext(false)
        } else {
            toggleBtnNext(true)
        }
        if (photoPosition <= 0) {
            toggleBtnPrevious(false)
        } else {
            toggleBtnPrevious(true)
        }
        mDataBinding.rvImage.scrollToPosition(photoPosition)
    }

    private fun startCast() {
        if (Constants.mTV != null && Constants.mTV?.isConnected == true) {
            if (!isCasted) {
                isCasted = true
                startToService(model[photoPosition])
            } else {
                sendActionToService()
                isCasted = false
                toggleCasted(false)
            }
        } else {
//            AdInterUtils.showInterScanning(this, false) {
                isActionCastByUser = true
                startActivityForResult(
                    Intent(
                        this,
                        DevicesScanningActivity::class.java
                    ),
                    1999
                )
//            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1999 && resultCode == RESULT_OK) {
            if (CastVideoAudioActivity.DataVideoAudioHolder.hasDevice()) {
                connectStatusDialog.device =
                    CastVideoAudioActivity.DataVideoAudioHolder.dataDevice!!
                connectDevice(CastVideoAudioActivity.DataVideoAudioHolder.dataDevice!!)
                connectingDialog.show()
                handlerTimeOut?.postDelayed(runnable, Constants.TIME_OUT_CONNECT_DEVICE)
                //connectStatusDialog.show()
            }
        }
    }

    private fun disconnectDevice() {
        sendActionToService()
        isDisconnect = true
    }
}
