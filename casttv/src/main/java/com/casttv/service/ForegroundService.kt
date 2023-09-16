package com.casttv.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.apero.remotecontroller.App.Companion.getOnPlayingTV
import com.apero.remotecontroller.App.Companion.setOnPlayingTV
import com.apero.remotecontroller.R
import com.casttv.IConnectTV
import com.casttv.broadcast_receiver.PlayMediaNotiReceiver
import com.casttv.elonen.WebServer
import com.casttv.listener.IPlayingTV
import com.casttv.modle.TypeModel
import com.casttv.utils.Constants
import com.apero.remotecontroller.utils.Constant
import com.connectsdk.core.MediaInfo
import com.connectsdk.service.capability.MediaControl
import com.connectsdk.service.capability.MediaPlayer
import com.connectsdk.service.capability.PlaylistControl
import com.connectsdk.service.capability.VolumeControl
import com.connectsdk.service.capability.listeners.ResponseListener
import com.connectsdk.service.command.ServiceCommandError
import com.connectsdk.service.sessions.LaunchSession
import java.io.File
import java.io.IOException
import java.net.FileNameMap
import java.net.ServerSocket
import java.net.URLConnection
import java.util.*


class ForegroundService : Service(), IConnectTV, IPlayingTV,
    MediaControl.PlayStateListener {

    companion object {
        val ACTION_PREPARE = 0
        val ACTION_PLAY = 1
        val ACTION_PAUSE = 2
        val ACTION_STOP = 3
        val ACTION_START = 4
        val ACTION_PLAYING = 5
        val ACTION_ERROR = 6
        val ACTION_IDLE = 7
        val ACTION_NEXT_BACK = 8
        var isPlaying = false
        private var mTypeModel: TypeModel? = null
    }

    private var mListTypeModel: ArrayList<TypeModel>? = null

    //cast
    private var server: WebServer? = null
    private var launchSession: LaunchSession? = null
    private var ranStart = 8000
    private var ranEnd = 999
    private var mediaPlayer: MediaPlayer? = null
    private var mediaControl: MediaControl? = null
    private var volumeControl: VolumeControl? = null
    private var mPlaylistControl: PlaylistControl? = null
    private var currentPos = 0L

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        mListTypeModel = arrayListOf()
        setOnPlayingTV(this)
        Constants.mTV?.connect()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (server != null)
            server?.stop()
        if (mediaPlayer != null) {
            mediaPlayer = null
        }
        if (mediaControl != null) {
            mediaControl = null
        }
        if (volumeControl != null) {
            volumeControl = null
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            sendNotification()
            mediaPlayer = Constants.mTV?.getCapability(MediaPlayer::class.java)
            mediaControl = Constants.mTV?.getCapability(MediaControl::class.java)
            volumeControl = Constants.mTV?.getCapability(VolumeControl::class.java)
            if (mediaPlayer != null) {
                if (launchSession != null) {
                    launchSession?.close(null)
                }
                launchSession = null
            }
            mListTypeModel = intent?.getParcelableArrayListExtra("listTypeModelToForeGroundService")
            val typeModel = intent?.getParcelableExtra<TypeModel>("typeModelToForeGroundService")
            val typeMedia = intent?.getStringExtra("typeMediaToForeGroundService")
            if (typeModel != null) {
                mTypeModel = typeModel
                when (typeMedia) {
                    "video/audio" -> {
                        castToTVLocal(typeModel)
                    }
                    else -> {
                        castPhoto(typeModel)
                    }
                }
                isPlaying = true
            }
            val action = intent?.getIntExtra("action_service", 0)
            action?.let { handleAction(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return START_NOT_STICKY
    }

    private fun handleAction(action: Int) {
        when (action) {
            ACTION_PLAY -> {
                val responseListener = object : ResponseListener<Any?> {
                    override fun onError(error: ServiceCommandError) {
                    }

                    override fun onSuccess(`object`: Any?) {

                    }
                }
                mediaControl?.play(responseListener)
                isPlaying = true
                sendDataToActivity(ACTION_PLAY)
            }
            ACTION_PAUSE -> {
                val responseListener = object : ResponseListener<Any?> {
                    override fun onError(error: ServiceCommandError) {
                    }

                    override fun onSuccess(`object`: Any?) {
                    }
                }
                mediaControl?.pause(responseListener)
                isPlaying = false
                sendDataToActivity(ACTION_PAUSE)
            }
            ACTION_STOP -> {
                stopMediaControl(mediaControl)
                isPlaying = false
                sendDataToActivity(ACTION_STOP)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    stopService()
                } else {
                    stopSelf()
                }
                /*if (Constants.mTV != null) {
                    Constants.mTV?.disconnect()
                    Constants.mTV = null
                }*/
            }
            ACTION_START -> {
                sendDataToActivity(ACTION_START)
            }
        }
    }

    private fun stopMediaControl(mediaControl: MediaControl?) {
        if (Constants.mTV != null) {
            mediaControl?.stop(object : ResponseListener<Any?> {
                override fun onError(error: ServiceCommandError?) {
                }

                override fun onSuccess(`object`: Any?) {
                }
            })
        }
    }

    private fun sendNotification() {

        val remoteViews = RemoteViews(packageName, R.layout.custom_notification)
        remoteViews.setTextViewText(R.id.tv_name, getString(R.string.app_name))
        remoteViews.setTextViewText(R.id.tv_detail, "${getString(R.string.casting_to_tv)}...")

        val notification = NotificationCompat.Builder(this, Constants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_play_arrow)
            .setSound(null)
            //.setContentIntent(pendingIntent)
            .setCustomContentView(remoteViews)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForeground(Constant.NOTIFICATION_ID, notification)
        } else {
            stopSelf()
        }
    }

    @SuppressLint("WrongConstant")
    private fun getPendingIntent(action: Int): PendingIntent {
        val intentReceiver = Intent(this, PlayMediaNotiReceiver::class.java)
        intentReceiver.putExtra("play_media_receiver", action)
        return PendingIntent.getBroadcast(
            applicationContext,
            action,
            intentReceiver,
            PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun castPhoto(data: TypeModel) {
        try {
            var mime = ""
            if (data.dataType.contains("jpg") || data.dataType.contains("jpeg")) {
                mime = "image/jpeg"
            } else if (data.dataType.contains("png")) {
                mime = "image/png"
            } else if (data.dataType.contains("gif")) {
                mime = "image/gif"
            }
            if (mime == "") {
                val url: String = File(data.path).absolutePath
                val fileNameMap: FileNameMap = URLConnection.getFileNameMap()
                val mimeType: String = fileNameMap.getContentTypeFor("file://$url")
                mime = mimeType.lowercase()
            }
            val port = nextFreePort(ranStart, ranEnd)
            if (server != null) {
                server?.stop()
                launchSession = null
            }
            server = WebServer(
                data.path,
                "image/${data.dataType}",
                port
            )
            server?.start()
            if (launchSession != null && Constants.mTV?.getServiceByName(Constants.mTV?.serviceId) != null) {
                launchSession?.close(null)
            } else {
                try {
                    showImage(
                        path = Constants.getPathLocal(this@ForegroundService, port),
                        mimeType = mime,
                        title = data.name,
                        description = "",
                    )
                } catch (ioe: IOException) {
                    Log.w("Httpd", "The server could not start.")
                }
            }
        } catch (e: Exception) {
        }
    }

    // Cast to tv
    private fun castToTVLocal(data: TypeModel) {
        try {
            var mime = ""
            when {
                data.dataType.contains("mp3") -> {
                    mime = "audio/mpeg"
                }
                data.dataType.contains("m3u") -> {
                    mime = "audio/mpeg-url"
                }
                data.dataType.contains("mp4") -> {
                    mime = "video/mp4"
                }
                data.dataType.contains("ogv") -> {
                    mime = "video/ogg"
                }
                data.dataType.contains("flv") -> {
                    mime = "video/x-flv"
                }
                data.dataType.contains("mov") -> {
                    mime = "video/quicktime"
                }
                else -> {
                    mime = getTypeFile(data.path)
                }
            }
            if (!data.path.contains("http")) {
                val port = nextFreePort(ranStart, ranEnd)
                if (server != null) {
                    server?.stop()
                    launchSession = null
                }
                server = WebServer(data.path, mime, port)
                server?.start()
                if (launchSession != null && Constants.mTV?.getServiceByName(Constants.mTV?.serviceId) != null) {
                    launchSession?.close(null)
                } else {
                    try {
                        playVideoOrAudio(
                            path = Constants.getPathLocal(this@ForegroundService, port),
                            mimeType = mime,
                            title = data.name,
                            description = ""
                        )
                    } catch (ioe: IOException) {
                        Log.w("Httpd", "The server could not start.")
                    }

                }
            } else {
                if (launchSession != null && Constants.mTV?.getServiceByName(Constants.mTV?.serviceId) != null) {
                    launchSession?.close(null)
                } else {
                    try {
                        playVideoOrAudioWeb(
                            path = data.path,
                            mimeType = mime,
                            title = data.name,
                            description = ""
                        )
                    } catch (ioe: IOException) {
                        Log.w("Httpd", "The server could not start.")
                    }

                }
            }
        } catch (e: Exception) {
        }
    }

    private fun getTypeFile(pathFile: String): String {
        val url: String = File(pathFile).absolutePath
        val fileNameMap: FileNameMap = URLConnection.getFileNameMap()
        var mime: String = fileNameMap.getContentTypeFor("file://$url")
        if (mime.contains(Constant.PREFIX_IMAGE_MINE_TYPE, true)) {
            mime = mime.removePrefix(Constant.PREFIX_IMAGE_MINE_TYPE)
        }
        return mime.lowercase()
    }

    //cast video
    private fun playVideoOrAudio(
        path: String? = null,
        mimeType: String? = null,
        title: String? = null,
        description: String? = null,
        icon: String? = null,
    ) {
        try {
            val mediaInfo: MediaInfo =
                MediaInfo.Builder(path.toString(), mimeType.toString()).setTitle(title.toString())
                    .setDescription(description.toString()).build()
            mediaPlayer?.playMedia(
                mediaInfo,
                true,
                object : MediaPlayer.LaunchListener {
                    override fun onSuccess(ob: MediaPlayer.MediaLaunchObject) {
                        ob.mediaControl.subscribePlayState(this@ForegroundService)
                        launchSession = ob.launchSession
                        mediaControl = ob.mediaControl
                        mPlaylistControl = ob.playlistControl
                    }

                    override fun onError(error: ServiceCommandError) {
                        if (launchSession != null) {
                            launchSession?.close(null)
                        }
                        mTypeModel?.let { castToTVLocal(it) }
                    }
                })
        } catch (e: Exception) {
        }

    }

    private fun playVideoOrAudioWeb(
        path: String? = null,
        mimeType: String? = null,
        title: String? = null,
        description: String? = null,
        icon: String? = null,
    ) {
        try {
            val mediaInfo: MediaInfo =
                MediaInfo.Builder(path.toString(), mimeType.toString()).setTitle(title.toString())
                    .setDescription(description.toString()).build()
            mediaPlayer?.playMedia(
                mediaInfo,
                true,
                object : MediaPlayer.LaunchListener {
                    override fun onSuccess(ob: MediaPlayer.MediaLaunchObject) {
                        ob.mediaControl.subscribePlayState(this@ForegroundService)
                        launchSession = ob.launchSession
                        mediaControl = ob.mediaControl
                    }

                    override fun onError(error: ServiceCommandError) {
                        if (launchSession != null) {
                            launchSession?.close(null)
                        }
                        mTypeModel?.let { castToTVLocal(it) }
                    }
                })
        } catch (e: Exception) {
        }
    }

    private fun showImage(
        path: String,
        mimeType: String,
        title: String,
        description: String,
        icon: String? = ""
    ) {
        try {
            val build =
                MediaInfo.Builder(path, mimeType).setTitle(title).setDescription(description)
                    .build()
            mediaPlayer?.displayImage(
                build,
                object : MediaPlayer.LaunchListener {
                    override fun onSuccess(ob: MediaPlayer.MediaLaunchObject) {
                        ob.mediaControl.subscribePlayState(this@ForegroundService)
                        launchSession = ob.launchSession

                    }

                    override fun onError(error: ServiceCommandError) {
                        if (launchSession != null) {
                            launchSession?.close(null)
                        }
                        mTypeModel?.let { castPhoto(it) }
                    }
                })
        } catch (e: Exception) {
            Log.e("TAG", "showImage: ", e)
        }
    }


    override fun onError(error: ServiceCommandError?) {
    }

    override fun onSuccess(status: MediaControl.PlayStateStatus?) {
        when (status) {
            MediaControl.PlayStateStatus.Unknown -> {
                sendDataToActivity(ACTION_PREPARE)
                return
            }
            MediaControl.PlayStateStatus.Idle -> {
                sendDataToActivity(ACTION_STOP)
                sendDataToActivity(ACTION_IDLE)
                return
            }
            MediaControl.PlayStateStatus.Playing -> {
                Looper.getMainLooper()?.let {
                    Handler(it).post {
                        val iPlayingTV = getOnPlayingTV()
                        iPlayingTV.onPlaying()
                    }
                }
                return
            }
            MediaControl.PlayStateStatus.Paused -> {
                return
            }
            MediaControl.PlayStateStatus.Buffering -> {
                return
            }
            MediaControl.PlayStateStatus.Finished -> {
                return
            }
            else -> {}
        }
    }

    override fun onConnect() {
        mediaPlayer = Constants.mTV?.getCapability(MediaPlayer::class.java)
    }

    override fun onDisconnect() {
        mediaPlayer = null
    }

    override fun onFail() {
        mediaPlayer = null
    }

    override fun onPlaying() {
        sendDataToActivity(ACTION_START)
    }

    override fun onError() {
        sendDataToActivity(ACTION_ERROR)
    }

    private fun sendDataToActivity(action: Int) {
        val intent = Intent("send_data_to_activity")
        intent.putExtra("typeModel", mTypeModel)
        intent.putExtra("action", action)
        intent.putExtra("isPlaying", isPlaying)
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }

    private fun nextFreePort(i: Int, i2: Int): Int {
        val random = Random()
        var nextInt: Int = random.nextInt(i2)
        while (true) {
            val i3 = nextInt + i
            if (isLocalPortFree(i3)) {
                return i3
            }
            nextInt = random.nextInt(i2)
        }
    }

    private fun isLocalPortFree(i: Int): Boolean {
        return try {
            ServerSocket(i).close()
            true
        } catch (unused: IOException) {
            false
        }
    }

    private fun stopService() {
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                stopForeground(true)
                stopSelf()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, 500)
    }

}