package com.casttv.cast_video_audio

import android.app.Dialog
import android.content.*
import android.net.*
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.casttv.AppControl
import com.casttv.DialogUtil
import com.casttv.ExtendedTimeBar
import com.casttv.IConnectTV
import com.casttv.R
import com.casttv.base.BaseActivity
import com.casttv.base.BaseFragment
import com.casttv.connect_sdk_tv.DevicesScanningActivity
import com.casttv.databinding.ActivityCastVideoAudioBinding
import com.casttv.dialog.DialogConnectToTvStatus
import com.casttv.listener.IPlayingTV
import com.casttv.modle.TypeModel
import com.casttv.service.ForegroundService
import com.casttv.utils.Constant
import com.casttv.utils.Constants
import com.casttv.utils.DialogUtils
import com.casttv.utils.toVisible
import com.connectsdk.device.ConnectableDevice
import com.connectsdk.device.ConnectableDeviceListener
import com.connectsdk.service.DeviceService
import com.connectsdk.service.capability.MediaControl
import com.connectsdk.service.capability.MediaPlayer
import com.connectsdk.service.capability.VolumeControl
import com.connectsdk.service.capability.VolumeControl.VolumeListener
import com.connectsdk.service.command.ServiceCommandError
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.extractor.DefaultExtractorsFactory
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.util.Util
import com.google.firebase.analytics.FirebaseAnalytics
import kotlin.reflect.KClass


class CastVideoAudioActivity :
    BaseActivity<CastVideoAudioViewModel, ActivityCastVideoAudioBinding>(),
    IConnectTV, IPlayingTV {
    private var connectivityManager: ConnectivityManager? = null
    private var typeMedia = Constant.TYPE_VIDEO
    private var simpleExoPlayer: ExoPlayer? = null
    private var playPosition = 0
    private lateinit var listVideoOrAudio: MutableList<TypeModel>
    private lateinit var listVideo: ArrayList<TypeModel>
    private lateinit var videoSelect: String
    private lateinit var editor: SharedPreferences
    private var timeForwardRewind = 10000
    private lateinit var app: AppControl
    private lateinit var pathSelect: String
    private lateinit var mimeType: String
    private var mediaPlayer: MediaPlayer? = null
    private var mediaControl: MediaControl? = null
    private var volumeControl: VolumeControl? = null
    private var transferScreen: String = ""
    var typeModel: TypeModel? = null
    private var currentPositionExo = 0L
    private var typeModelCastLocal = TypeModel()
    private var typeModelCastWeb = TypeModel()
    private var isCasted = false
    private var isReplayCastVideo = false
    private var isActionCastByUser = false
    private var isDisconnect = false
    private lateinit var connectStatusDialog: DialogConnectToTvStatus
    private var timeShowDialogHelp = 0
    private var isConnectedCastTv = false
    private var isLoadingCastTv = false

    private lateinit var connectingDialog: Dialog
    private var runnable: Runnable = Runnable {
        disconnectDevice()
        connectingDialog.dismiss()
        connectStatusDialog.progressConnectStatus(Constants.CONNECT_DEVICE_FALSE)
        connectStatusDialog.show()
    }
    private var handlerTimeOut: Handler? = null

    companion object {
        private const val TYPE_MEDIA = "video/audio"
        private const val TAG = "CastVideoAudioActivity"
    }

    private val networkChangeCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onLost(network: Network) {
            runOnUiThread {
                isCasted = false
                mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
                toggleCasted(false)
                if (ForegroundService.isPlaying) {
                    val intentService =
                        Intent(this@CastVideoAudioActivity, ForegroundService::class.java)
                    stopService(intentService)
                }
            }
            super.onLost(network)
        }
    }

    enum class DataVideoAudioHolder {
        INSTANCE;

        private var listTypeModel: List<TypeModel>? = null
        private var device: ConnectableDevice? = null

        companion object {
            fun hasDevice(): Boolean {
                return INSTANCE.device != null
            }

            var dataDevice: ConnectableDevice?
                get() {
                    return INSTANCE.device
                }
                set(objectList) {
                    INSTANCE.device = objectList
                }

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
            when (intent?.getIntExtra("action", 0)) {
                ForegroundService.ACTION_PLAY -> {
                    simpleExoPlayer?.playWhenReady = true
                    simpleExoPlayer?.seekTo(currentPositionExo)
                }

                ForegroundService.ACTION_PAUSE -> {
                    simpleExoPlayer?.playWhenReady = false
                }

                ForegroundService.ACTION_STOP -> {
                    isCasted = false
                    simpleExoPlayer?.playWhenReady = false
                    disableTimeBar(false)
                    toggleCasted(isCasted)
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
                }

                ForegroundService.ACTION_START -> {
                    try {
                        listVideoOrAudio[playPosition].path.let {
                            if (simpleExoPlayer?.currentMediaItem?.playbackProperties?.uri?.equals(
                                    Uri.parse(it)
                                ) == false
                            ) {
                                setUpExoPlayer(it)
                            }
                            isLoadingCastTv = false
                            simpleExoPlayer?.playWhenReady = true
                            if (simpleExoPlayer?.playbackState == Player.STATE_ENDED) {
                                simpleExoPlayer?.seekTo(0L)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                ForegroundService.ACTION_PREPARE -> {
                    if (timeShowDialogHelp <= 3) {
                        timeShowDialogHelp++
                    }
                }

                ForegroundService.ACTION_NEXT_BACK -> {
                    simpleExoPlayer?.release()
                    simpleExoPlayer?.playWhenReady = true
                    typeModel?.path?.let { setUpExoPlayer(it) }
                }
            }
        }
    }

    private fun sendActionToService(action: Int) {
        val intentService = Intent(this, ForegroundService::class.java)
        if (Constants.isMyServiceRunning(
                this@CastVideoAudioActivity,
                ForegroundService::class.java
            )
        ) {
            stopService(intentService)
        }
        intentService.putExtra("action_service", action)
        startService(intentService)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Constants.MODE_PLAY_LIST = 1
        LocalBroadcastManager.getInstance(this).registerReceiver(
            broadCastReceiver, IntentFilter(
                "send_data_to_activity"
            )
        )
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            connectivityManager?.registerDefaultNetworkCallback(networkChangeCallback)
        } else {
            val request: NetworkRequest = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
            connectivityManager?.registerNetworkCallback(request, networkChangeCallback)
        }
        handlerTimeOut = Handler(Looper.getMainLooper())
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
            FirebaseAnalytics.getInstance(this@CastVideoAudioActivity)
                .logEvent("User_Connect_Success", Bundle())
            Looper.getMainLooper()?.let {
                Handler(it).post {
                    val iConnectTV: IConnectTV = AppControl.getOnConnectTV()
                    iConnectTV.onConnect()
                }
            }
        }

        override fun onDeviceDisconnected(device: ConnectableDevice) {
            Log.d(TAG, "onDeviceReady: ${device.friendlyName}")
            Constants.serviceId = ""
            connectEnded()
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

    override fun createViewModel(): Class<CastVideoAudioViewModel> =
        CastVideoAudioViewModel::class.java

    override fun getContentView(): Int = R.layout.activity_cast_video_audio
    override fun initView() {
        /* init App */
        val bundle: Bundle? = intent.getBundleExtra(Constants.INTENT_BUNDLE_VIDEO)
        typeMedia = bundle?.getString(Constants.BUNDLE_TYPE)
            ?: Constant.TYPE_VIDEO
        val path = bundle?.getString(Constants.INTENT_BUNDLE_VIDEO_PATH)
        app = AppControl()
        mDataBinding.ctlViewAudio.isVisible = typeMedia == Constant.TYPE_AUDIO
        AppControl.setOnConnectTV(this)
        setDialogCast()
        if (Constants.mTV != null && Constants.mTV?.isConnected == true) {
            mediaPlayer = Constants.mTV?.getCapability(MediaPlayer::class.java)
            mediaControl = Constants.mTV?.getCapability(MediaControl::class.java)
            volumeControl = Constants.mTV?.getCapability(VolumeControl::class.java)
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv_success)
        } else {
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
        }
        simpleExoPlayer = SimpleExoPlayer.Builder(mDataBinding.playerView.context)
            .setSeekBackIncrementMs(timeForwardRewind.toLong())
            .setSeekForwardIncrementMs(timeForwardRewind.toLong()).build()
        mDataBinding.playerView.player = simpleExoPlayer
        mDataBinding.playerView.keepScreenOn = true
        path?.let {
            setUpExoPlayer(it)
        }
        editor = getSharedPreferences("MY_PRE", MODE_PRIVATE)
        timeForwardRewind = editor.getInt("timeForwardRewind", 15000)
        listVideoOrAudio = mutableListOf()
        listVideo = arrayListOf()
        if (bundle != null) {
            transferScreen = bundle.getString(Constants.INTENT_BUNDLE_ACTIVITY)!!
            //check cast web
            if (transferScreen == Constants.CAST_WEB) {
                if (DataVideoAudioHolder.hasData()) {
                    listVideo = DataVideoAudioHolder.data as ArrayList<TypeModel>
                }
                pathSelect = bundle.getString(Constants.INTENT_BUNDLE_VIDEO_PATH)!!
                videoSelect = bundle.getString(Constants.INTENT_BUNDLE_VIDEO_PATH)!!
                for (typeModel: TypeModel in listVideo) {
                    if (typeModel.path == pathSelect) {
                        typeModelCastWeb = typeModel
                    }
                }
                //cast to tv
                //castToTVWeb(typeModelCastWeb)
            } else {
                //check cast local
                if (DataVideoAudioHolder.hasData()) {
                    listVideo = DataVideoAudioHolder.data as ArrayList<TypeModel>
                }
                videoSelect = bundle.getString(Constants.INTENT_BUNDLE_VIDEO_SELECT)!!
                pathSelect = bundle.getString(Constants.INTENT_BUNDLE_VIDEO_PATH)!!
                mimeType = bundle.getString(Constants.INTENT_BUNDLE_MIME)!!
                for (typeModel: TypeModel in listVideo) {
                    if (typeModel.path == pathSelect) {
                        typeModelCastLocal = typeModel
                    }
                }
                //startToService(typeModelCastLocal, "video/audio")
            }
        } else {
            //get video from Play On Phone activity
            typeModelCastLocal = intent.getParcelableExtra("typeModelPlayOnPhone")!!
            listVideoOrAudio.add(typeModelCastLocal)
            //startToService(typeModelCastLocal, "video/audio")
        }
        //check cast web
        try {
            if (transferScreen == Constants.CAST_WEB) {
                if (listVideo.size > 0) {
                    for (i in listVideo.indices) {
                        if (videoSelect == listVideo[i].path) {
                            listVideoOrAudio.add(
                                TypeModel(
                                    id = 0,
                                    path = listVideo[i].path,
                                    image = listVideo[i].image,
                                    name = listVideo[i].name,
                                    size = listVideo[i].size,
                                    duration = listVideo[i].duration,
                                    dataType = listVideo[i].dataType,
                                    dateCreated = listVideo[i].dateCreated,
                                    folderPlaylist = "",
                                    isSelect = true,
                                    dateModified = 0
                                )
                            )
                        } else {
                            listVideoOrAudio.add(
                                TypeModel(
                                    id = 0,
                                    path = listVideo[i].path,
                                    image = listVideo[i].image,
                                    name = listVideo[i].name,
                                    size = listVideo[i].size,
                                    duration = listVideo[i].duration,
                                    dataType = listVideo[i].dataType,
                                    dateCreated = listVideo[i].dateCreated,
                                    folderPlaylist = "",
                                    isSelect = false,
                                    dateModified = 0
                                )
                            )
                        }
                    }
                }
            } else {
                //check cast local
                if (listVideo.size > 0) {
                    for (i in listVideo.indices) {
                        if (videoSelect == listVideo[i].path) {
                            listVideoOrAudio.add(
                                TypeModel(
                                    id = 0,
                                    path = listVideo[i].path,
                                    image = listVideo[i].image,
                                    name = listVideo[i].name,
                                    size = listVideo[i].size,
                                    duration = listVideo[i].duration,
                                    dataType = listVideo[i].dataType,
                                    dateCreated = listVideo[i].dateCreated,
                                    folderPlaylist = "",
                                    isSelect = true,
                                    dateModified = 0
                                )
                            )
                        } else {
                            listVideoOrAudio.add(
                                TypeModel(
                                    id = 0,
                                    path = listVideo[i].path,
                                    image = listVideo[i].image,
                                    name = listVideo[i].name,
                                    size = listVideo[i].size,
                                    duration = listVideo[i].duration,
                                    dataType = listVideo[i].dataType,
                                    dateCreated = listVideo[i].dateCreated,
                                    folderPlaylist = "",
                                    isSelect = false,
                                    dateModified = 0
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        setPlayerControlStatus()
    }

    override fun onStop() {
        super.onStop()
        if (simpleExoPlayer?.isPlaying == true) {
            simpleExoPlayer?.pause()
        }
    }

    override fun bindViewModel() {
        for (i in listVideoOrAudio.indices) {
            if (listVideoOrAudio[i].isSelect) {
                mDataBinding.txtTitle.text = listVideoOrAudio[i].name
                //set item select default
                playPosition = i
                if (playPosition == 0) {
                    toggleBtnPrevious(false)
                }
                if (playPosition >= listVideoOrAudio.size - 1) {
                    toggleBtnNext(false)
                }
            }
        }

        if (listVideoOrAudio.size == 1) {
            toggleBtnNext(false)
            toggleBtnPrevious(false)
        }

        mDataBinding.btnCast.setOnClickListener {
            startCastTV()
        }
        //check tv have set volume
        Constants.mTV?.let {
            if (it.hasCapability(VolumeControl.Volume_Get)) {
                volumeControl?.getVolume(getVolumeListener)
            }
            if (it.hasCapability(VolumeControl.Volume_Subscribe)) {
                volumeControl?.subscribeVolume(getVolumeListener)
            }
        } ?: kotlin.run {
        }
        mDataBinding.imgBack.setOnClickListener {
            onBackPressed()
        }

        mDataBinding.playerControlVideo.findViewById<ImageView>(com.google.android.exoplayer2.R.id.exo_play).setOnClickListener {
            if (isLoadingCastTv) return@setOnClickListener
            handleClickPlayButton()
        }

        mDataBinding.imgConnect.setOnClickListener {
            hConnectToggle()
        }
        mDataBinding.playerControlVideo.findViewById<ImageView>(com.google.android.exoplayer2.R.id.exo_pause).setOnClickListener {
            mDataBinding.playerControlVideo.toVisible()
            handleClickPauseButton()
        }

        mDataBinding.imgNext.setOnClickListener {
            if (playPosition >= listVideoOrAudio.size - 1)
                return@setOnClickListener
            simpleExoPlayer?.stop()
            toggleBtnPrevious(true)
            playPosition++
            nextOrBackVideoAudio(playPosition)
            if (playPosition >= listVideoOrAudio.size - 1) {
                toggleBtnNext(false)
                return@setOnClickListener
            }
        }

        mDataBinding.imgPrevious.setOnClickListener {
            if (playPosition <= 0)
                return@setOnClickListener
            simpleExoPlayer?.stop()
            toggleBtnNext(true)
            playPosition--
            nextOrBackVideoAudio(playPosition)
            if (this.playPosition <= 0) {
                toggleBtnPrevious(false)
                return@setOnClickListener
            }
        }
        mDataBinding.imgStartCast.setOnClickListener {
            startCastTV()
        }
        /*mDataBinding.playerControl.exo_progress.addListener(object : TimeBar.OnScrubListener {
            override fun onScrubStart(timeBar: TimeBar, position: Long) {}

            override fun onScrubMove(timeBar: TimeBar, position: Long) {}

            override fun onScrubStop(timeBar: TimeBar, position: Long, canceled: Boolean) {
                currentPositionExo = simpleExoPlayer?.currentPosition ?: 0
            }
        })*/
    }

    private fun handleClickPauseButton() {
        currentPositionExo = simpleExoPlayer?.currentPosition ?: 0
        if (isCasted) {
            sendActionToService(ForegroundService.ACTION_PAUSE)
        } else {
            simpleExoPlayer?.playWhenReady = false
        }
    }

    private fun handleClickPlayButton() {
        currentPositionExo = simpleExoPlayer?.currentPosition ?: 0
        if (isReplayCastVideo) {
            if (isCasted) {
                isReplayCastVideo = false
                reStartToService(listVideoOrAudio[playPosition])
            } else {
                if (simpleExoPlayer?.playWhenReady == false) {
                    simpleExoPlayer?.seekTo(currentPositionExo)
                    simpleExoPlayer?.playWhenReady = true
                }
            }
        } else {
            if (isCasted) {
                sendActionToService(ForegroundService.ACTION_PLAY)
            } else {
                if (simpleExoPlayer?.playWhenReady == false) {
                    simpleExoPlayer?.seekTo(currentPositionExo)
                    simpleExoPlayer?.playWhenReady = true
                }
            }
        }
    }

    override fun onBackPressed() {
        Constants.MODE_PLAY_LIST = 1

        if (Constants.mTV != null && Constants.mTV?.isConnected == true && ForegroundService.isPlaying) {
            sendActionToService(ForegroundService.ACTION_STOP)
        }
        finish()
    }

    private fun nextOrBackVideoAudio(position: Int) {
        //list have 1 element
        disableTimeBar(false)
        if (listVideoOrAudio.size == 1) {
            //cast to tv
            if (transferScreen == Constants.CAST_WEB) {
                typeModelCastWeb = listVideoOrAudio[0]
                reStartToService(typeModelCastWeb)
            } else {
                typeModelCastLocal = listVideoOrAudio[0]
                reStartToService(typeModelCastLocal)
            }
            setUpExoPlayer(listVideoOrAudio[0].path)
        } else {
            //cast to tv
            if (transferScreen == Constants.CAST_WEB) {
                typeModelCastWeb = listVideoOrAudio[position]
                reStartToService(typeModelCastWeb)
            } else {
                typeModelCastLocal = listVideoOrAudio[position]
                reStartToService(typeModelCastLocal)
            }
            setUpExoPlayer(listVideoOrAudio[position].path)
        }
        mDataBinding.txtTitle.text = listVideoOrAudio[position].name.substringBeforeLast(".")
    }

    private fun hConnectToggle() {
        if (Constants.mTV != null && Constants.mTV?.isConnected == true) {
            if (Constants.mTV != null && Constants.mTV?.isConnected == true && ForegroundService.isPlaying) {
                sendActionToService(ForegroundService.ACTION_PAUSE)
                mDataBinding.playerControlVideo.toVisible()
            }
            pausePlayer()
            DialogUtil.showDialogDisconnectTV(this) {
                sendActionToService(ForegroundService.ACTION_STOP)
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

    /* Show Dialog Connect TV */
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
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv_success)
            mediaPlayer = Constants.mTV?.getCapability(MediaPlayer::class.java)
            if (Constants.mTV?.isConnected == false) {
                Toast.makeText(this, getString(R.string.connected), Toast.LENGTH_SHORT).show()
            }
            connectStatusDialog.dismiss()
            connectingDialog.dismiss()
            handlerTimeOut?.removeCallbacks(runnable)
            Toast.makeText(
                this,
                getString(R.string.connect_to_tv_success), Toast.LENGTH_SHORT
            ).show()
            if (isActionCastByUser) {
                isCasted = true
                if (listVideoOrAudio.size > playPosition) {
                    startToService(listVideoOrAudio[playPosition])
                }
            }
        }
    }

    override fun onDisconnect() {
        disableTimeBar(false)
        try {
            if (isConnectedCastTv) {
                Toast.makeText(this, R.string.stop_casting_successfully, Toast.LENGTH_SHORT).show()
                isConnectedCastTv = false
            }
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
            mediaPlayer = null
            if (isCasted) {
                sendActionToService(ForegroundService.ACTION_STOP)
                isCasted = false
                toggleCasted(false)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        toggleCasted(false)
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

    override fun onDestroy() {
        Constants.mTV?.removeListener(deviceListener)
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadCastReceiver)
        Constants.MODE_PLAY_LIST = 1
        if (Constants.mTV != null && Constants.mTV?.isConnected == true && ForegroundService.isPlaying) {
            sendActionToService(ForegroundService.ACTION_STOP)
        }
        if (simpleExoPlayer != null) {
            simpleExoPlayer!!.stop()
            simpleExoPlayer!!.release()
            simpleExoPlayer = null
        }
        connectivityManager?.unregisterNetworkCallback(networkChangeCallback)
        super.onDestroy()
    }

    /* Connect Failed */
    fun connectFailed(device: ConnectableDevice?) {
        if (device != null) Log.d("2ndScreenAPP", "Failed to connect to " + device.ipAddress)
        if (Constants.mTV != null) {
            Constants.mTV?.removeListener(deviceListener)
            Constants.mTV?.disconnect()
            Constants.mTV = null
        }
    }

    /* Connect Ended */
    fun connectEnded() {
        Constants.mTV?.removeListener(deviceListener)
        Constants.mTV = null
    }

    private fun pausePlayer() {
        simpleExoPlayer?.playWhenReady = false
        simpleExoPlayer?.playbackState
    }

    override fun onFragmentResumed(fragment: BaseFragment<*, *>) {
    }

    override fun switchFragment(fragment: KClass<*>, bundle: Bundle?, addToBackStack: Boolean) {
    }

    private fun setUpExoPlayer(path: String) {
        val userAgent =
            Util.getUserAgent(mDataBinding.playerView.context, getString(R.string.app_name))
        val mediaItem = MediaItem.fromUri(Uri.parse(path))
        val mediaSource: MediaSource = ProgressiveMediaSource.Factory(
            DefaultDataSourceFactory(mDataBinding.playerView.context, userAgent),
            DefaultExtractorsFactory()
        ).createMediaSource(mediaItem)
        simpleExoPlayer?.setMediaSource(mediaSource)
        simpleExoPlayer?.prepare()
        mDataBinding.playerView.player = simpleExoPlayer
        mDataBinding.playerControl.player = simpleExoPlayer
        mDataBinding.playerControlVideo.player = simpleExoPlayer
        simpleExoPlayer?.playWhenReady = false
        simpleExoPlayer?.addListener(object : Player.Listener {
            @Deprecated("Deprecated in Java")
            override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
                if (!playWhenReady && playbackState == Player.STATE_READY) {
                    mDataBinding.playerControlVideo.toVisible()
                } else if (playbackState == Player.STATE_ENDED) {
                    simpleExoPlayer?.playWhenReady = false
                    simpleExoPlayer?.seekTo(0L)
                    currentPositionExo = 0L
                    mDataBinding.playerControlVideo.toVisible()
                    if (isCasted) {
                        isReplayCastVideo = true
                    }
                }
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            }

            @Deprecated("Deprecated in Java")
            override fun onPositionDiscontinuity(reason: Int) {
            }

            @Deprecated("Deprecated in Java")
            override fun onSeekProcessed() {
            }
        })
    }

    private fun startToService(data: TypeModel) {
        if (Constants.mTV != null && Constants.mTV?.isConnected == true && isCasted) {
            disableTimeBar(true)
            toggleCasted(true)
            val intentService =
                Intent(this@CastVideoAudioActivity, ForegroundService::class.java)
            intentService.putExtra("typeModelToForeGroundService", data)
            intentService.putExtra("typeMediaToForeGroundService", TYPE_MEDIA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intentService)
            } else {
                startService(intentService)
            }
        }
    }

    private fun reStartToService(data: TypeModel) {
        if (Constants.mTV != null && Constants.mTV?.isConnected == true && isCasted) {
            disableTimeBar(true)
            toggleCasted(true)
            val intentService =
                Intent(this@CastVideoAudioActivity, ForegroundService::class.java)
            intentService.putExtra("typeModelToForeGroundService", data)
            intentService.putExtra("typeMediaToForeGroundService", TYPE_MEDIA)
            if (ForegroundService.isPlaying) {
                stopService(intentService)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intentService)
            } else {
                startService(intentService)
            }
        }
    }

    //get volume default
    private var getVolumeListener: VolumeListener = object : VolumeListener {
        override fun onError(error: ServiceCommandError) {
        }

        override fun onSuccess(`object`: Float) {
        }
    }

    override fun onResume() {
        super.onResume()
        if (Constants.mTV == null || Constants.mTV?.isConnected != true) {
//            AdInterUtils.loadInterScanning(this)
        }
        if (Constants.mTV != null && Constants.mTV?.isConnected == true) {
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv_success)
        } else {
            mDataBinding.imgConnect.setImageResource(R.drawable.ic_cast_to_tv)
        }
    }

    override fun onPlaying() {
    }

    override fun onError() {
    }


    private fun toggleBtnPrevious(isActive: Boolean) {
        if (isActive) {
            mDataBinding.imgPrevious.isEnabled = true
            mDataBinding.imgPrevious.setImageDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.ic_bt_previous
                )
            )
        } else {
            mDataBinding.imgPrevious.isEnabled = true
            mDataBinding.imgPrevious.setImageDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.ic_bt_previous_disable
                )
            )
        }
    }

    private fun toggleBtnNext(isActive: Boolean) {
        if (isActive) {
            mDataBinding.imgNext.isEnabled = true
            mDataBinding.imgNext.setImageDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.ic_bt_next
                )
            )
        } else {
            mDataBinding.imgNext.isEnabled = false
            mDataBinding.imgNext.setImageDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.ic_bt_next_disable
                )
            )
        }
    }

    private fun connectDevice(device: ConnectableDevice?) {
        if (Constants.mTV != null) {
            Constants.mTV?.disconnect()
            Constants.mTV = null
        }
        Constants.mTV = device
        Constants.mTV?.addListener(deviceListener)
        Constants.mTV?.connect()
        connectingDialog.show()
    }

    private fun toggleCasted(isCast: Boolean) {
        runOnUiThread {
            if (isCast) {
                mDataBinding.btnCast.setText(R.string.stop_cast)
                mDataBinding.imgStartCast.setImageResource(R.drawable.ic_stop)
                isLoadingCastTv = false
            } else {
                mDataBinding.btnCast.setText(R.string.preview_cast)
                mDataBinding.imgStartCast.setImageResource(R.drawable.ic_play)
            }
        }
    }

    private fun disableTimeBar(isDisable: Boolean) {
        isLoadingCastTv = isDisable
        mDataBinding.playerControl
            .findViewById<ExtendedTimeBar>(com.google.android.exoplayer2.R.id.exo_progress)
            .setForceDisabled(isDisable)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1999 && resultCode == RESULT_OK) {
            if (DataVideoAudioHolder.hasDevice()) {
                connectStatusDialog.device = DataVideoAudioHolder.dataDevice!!
                connectDevice(DataVideoAudioHolder.dataDevice!!)
                connectingDialog.show()
                handlerTimeOut?.postDelayed(runnable, Constants.TIME_OUT_CONNECT_DEVICE)
                //connectStatusDialog.show()
            }
        }
    }

    private fun startCastTV() {
        if (Constants.mTV != null && Constants.mTV?.isConnected == true) {
            if (!isCasted) {
                isCasted = true
                startToService(listVideoOrAudio[playPosition])
            } else {
                simpleExoPlayer?.pause()
                currentPositionExo = simpleExoPlayer?.currentPosition ?: 0
                sendActionToService(ForegroundService.ACTION_STOP)
                isCasted = false
                toggleCasted(false)
            }
        } else {
//            AdInterUtils.showInterScanning(this, false) {
//                isActionCastByUser = true
                //dialogCastToTv.show()
                startActivityForResult(
                    Intent(
                        this,
                        DevicesScanningActivity::class.java
                    ),
                    1999
                )
                timeShowDialogHelp = 0
//            }
        }
    }

    override fun onPause() {
        super.onPause()
        handleClickPauseButton()
    }

    private fun disconnectDevice() {
        sendActionToService(ForegroundService.ACTION_STOP)
        isDisconnect = true
    }

    private fun setPlayerControlStatus() {
        if (this.playPosition <= 0) {
            toggleBtnPrevious(false)
        }
        if (playPosition >= listVideoOrAudio.size - 1) {
            toggleBtnNext(false)
        }
    }
}
