package com.ltl.myscreen.ui.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.MediaPlayer
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ltl.myscreen.App
import com.ltl.myscreen.BuildConfig
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ActivityVideoViewBinding
import com.ltl.myscreen.extension.toGone
import com.ltl.myscreen.extension.toVisible
import com.ltl.myscreen.ui.base.BaseActivity
import com.ltl.myscreen.utils.FirebaseAnalyticUtils
import com.ltl.myscreen.utils.Utils
import java.io.File

class VideoViewActivity : BaseActivity<ActivityVideoViewBinding>(R.layout.activity_video_view) {

    companion object{
        const val URL_VIDEO = "url_video"
        const val TITLE_VIDEO = "title_video"
        const val TIME_VIDEO = "time_video"
        fun startView(context: Context, urlVideo:String, titleVideo:String,time:String){
            val intent = Intent(context,VideoViewActivity::class.java)
            intent.putExtra(URL_VIDEO, urlVideo)
            intent.putExtra(TITLE_VIDEO, titleVideo)
            intent.putExtra(TIME_VIDEO, time)
            context.startActivity(intent)
        }
    }

    private var pausePosition = 0
    val TAG = "VideoViewFragment"
    private var isPlay = false
    private var urlVideo = ""
    private var timeVideo = ""
    private var titleVideo = ""

    var mediaPlayer: MediaPlayer? = null
    private var thread: Thread? = null
    private val TIME_DELAY = 5000
    private var isFull = false
    private val runnable = Runnable {
        while (true) {
            try {
                binding.txtTimeCurrent.post {
                    binding.txtTimeCurrent.text =
                        Utils.formatTime(binding.videoView.currentPosition.toLong(), false)
                    binding.sbTimeLine.progress = binding.videoView.currentPosition
                }
                Thread.sleep(10)
            } catch (e: InterruptedException) {
                break
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseAnalyticUtils.logTrackingEventName("view_video")
            val decorView: View = window.decorView
            var systemUiVisibilityFlags: Int = decorView.systemUiVisibility
            systemUiVisibilityFlags =
                systemUiVisibilityFlags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            decorView.systemUiVisibility = systemUiVisibilityFlags
             window.statusBarColor =
                ContextCompat.getColor(this, R.color.colorAccent)

        urlVideo = intent?.getStringExtra(URL_VIDEO).toString()
        titleVideo = intent?.getStringExtra(TITLE_VIDEO).toString()
        timeVideo = intent?.getStringExtra(TIME_VIDEO).toString()
        binding.txtTitleVideo.text = titleVideo
        Log.d(TAG, "link video play: $urlVideo")
        initVideo()
        setEvent()

        AperoAd.getInstance().loadBanner(this, BuildConfig.ads_banner_video_view)
    }


    private fun setEvent() {

        binding.imgPlayVideo.setOnClickListener { executePlay() }
        binding.imgBackward5s.setOnClickListener { executePre() }
        binding.imgNextward5s.setOnClickListener { executeNext() }
        binding.imgCast.setOnClickListener {
            FirebaseAnalyticUtils.logTrackingEventName("click_cast_video")
            AperoAd.getInstance().forceShowInterstitial(
                this,
                App.getInstance().getStorageCommon().interstitialAdCastTv,
                object :
                    AperoAdCallback() {
                    override fun onNextAction() {
                        startActivity(Intent(this@VideoViewActivity, ConnectActivity::class.java))
                    }
                }, true
            )
        }

        binding.videoView.setOnClickListener {
            setFullVideo()
            isFull = !isFull
        }

        binding.imgClose.setOnClickListener {
            finish()
        }
    }

    private fun setFullVideo() {
        if (!isFull) {
            binding.ctlToolbar.toGone()
            binding.ctlControlVideo.toGone()
        } else {
            binding.ctlToolbar.toVisible()
            binding.ctlControlVideo.toVisible()
        }
    }



    override fun onDestroy() {

            val controllerCompat = WindowInsetsControllerCompat(window, window.decorView)
            controllerCompat.isAppearanceLightStatusBars = true
            window?.statusBarColor =
                ContextCompat.getColor(this, R.color.white)

        super.onDestroy()
    }



    @SuppressLint("SourceLockedOrientationActivity")
    private fun initVideo() {
        binding.txtTimeTotal.text = timeVideo
        binding.videoView.setVideoPath(urlVideo)
        binding.videoView.setOnPreparedListener {
            Log.d(TAG, "setOnPreparedListener: ")
            mediaPlayer = it
            mediaPlayer?.seekTo(pausePosition)
//            executePlay()
            updateUI()
        }
        binding.videoView.setOnCompletionListener {
            Log.d(TAG, "setOnCompletionListener: ")
            executePlay()
            binding.videoView.seekTo(0)
            pausePosition = 0
        }

    }

    private fun updateUI() {
        binding.imgPlayVideo.setImageResource(R.drawable.ic_editor_play)

        binding.sbTimeLine.progress = 0
        binding.sbTimeLine.max = binding.videoView.duration
        binding.txtTimeCurrent.text =
            Utils.formatTime(binding.videoView.duration.toLong(), false)
        binding.sbTimeLine.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    binding.videoView.seekTo(progress)
                    pausePosition = progress
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                pauseVideo()
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                playVideo()
            }
        })


        if (thread != null) {
            thread?.interrupt()
        }
        thread = Thread(runnable)
        thread?.start()
    }

    private fun executePlay() {
        if (isPlay) {
            pauseVideo()
        } else {
            playVideo()
        }
        isPlay = !isPlay
    }

    private fun executeNext() {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
            pausePosition = binding.videoView.currentPosition + TIME_DELAY
            mediaPlayer!!.seekTo(
                (binding.videoView.currentPosition + TIME_DELAY).toLong(),
                MediaPlayer.SEEK_CLOSEST
            )
        } else {
            pausePosition = binding.videoView.currentPosition - TIME_DELAY
            mediaPlayer!!.seekTo(binding.videoView.currentPosition + TIME_DELAY)
        }
    }

    private fun executePre() {
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
            pausePosition = binding.videoView.currentPosition - TIME_DELAY
            mediaPlayer!!.seekTo(
                (binding.videoView.currentPosition - TIME_DELAY).toLong(),
                MediaPlayer.SEEK_CLOSEST
            )
        } else {
            pausePosition = binding.videoView.currentPosition - TIME_DELAY
            mediaPlayer!!.seekTo(binding.videoView.currentPosition - TIME_DELAY)
        }
    }

    private fun playVideo() {
        try {
            binding.imgPlayVideo.setImageResource(R.drawable.ic_editor_pause)
            binding.videoView.start()
            if (pausePosition > 0) {
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
                    mediaPlayer?.seekTo(pausePosition.toLong(), MediaPlayer.SEEK_CLOSEST)
                } else {
                    mediaPlayer?.seekTo(pausePosition)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun pauseVideo() {
        try {
            binding.imgPlayVideo.setImageResource(R.drawable.ic_editor_play)
            binding.videoView.pause()
            pausePosition = binding.videoView.currentPosition
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}