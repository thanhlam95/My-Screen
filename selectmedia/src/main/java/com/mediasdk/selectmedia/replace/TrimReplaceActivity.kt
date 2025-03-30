package com.mediasdk.selectmedia.replace

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import androidx.activity.result.ActivityResultLauncher
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.mediasdk.selectmedia.databinding.ActivityTrimReplaceBinding
import com.mediasdk.selectmedia.model.StorageMedia
import com.mediasdk.selectmedia.utils.MediaConstants
import com.mediasdk.selectmedia.utils.MediaUtils
import com.mediasdk.selectmedia.utils.TrimUtils
import com.google.gson.Gson
import java.text.DecimalFormat

class TrimReplaceActivity : AppCompatActivity() {
    private val TAG = TrimReplaceActivity::class.simpleName
    private lateinit var binding: ActivityTrimReplaceBinding
    private lateinit var viewModel: TrimReplaceViewModel
    private var requiredDuration = 0f
    private lateinit var inputVideo: StorageMedia
    private var startTrim = 0f
    private lateinit var translateAnimation: CustomTranslateAnimation
    private lateinit var trimTimeline: TrimTimeline
    private var currentPosition = 0

    private var isFling = true
    private var scrollChecker: Runnable? = null
    private var previousPosition = 0

    private lateinit var gestureDetector: GestureDetector

    companion object {
        @JvmStatic
        fun startActivity(
            context: Context,
            inputVideo: StorageMedia,
            requiredDuration: Float,
            launcher: ActivityResultLauncher<Intent>
        ) {
            val intent = Intent(context, TrimReplaceActivity::class.java)
            intent.putExtra(MediaConstants.MEDIA_DATA_KEY, Gson().toJson(inputVideo))
            intent.putExtra(MediaConstants.REQUIRED_DURATION_KEY, requiredDuration)
            launcher.launch(intent)
        }

        private const val DELAY_MILLIS = 100L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrimReplaceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initViewModel()
    }

    fun initView() {
        scrollChecker = Runnable {
            val position = binding.scrollTimeline.scrollX
            if (previousPosition - position == 0) {
                isFling = false
                binding.scrollTimeline.removeCallbacks(scrollChecker)
                seekVideo()
            } else {
                previousPosition = binding.scrollTimeline.scrollX
                binding.scrollTimeline.postDelayed(scrollChecker, DELAY_MILLIS)
            }
        }
        gestureDetector =
            GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    return true
                }

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    isFling = true
                    binding.scrollTimeline.post(scrollChecker)
                    return super.onFling(e1, e2, velocityX, velocityY)
                }
            })

        requiredDuration = intent?.getFloatExtra(MediaConstants.REQUIRED_DURATION_KEY, 0f) ?: 0f
        translateAnimation = CustomTranslateAnimation(
            0f,
            (TrimUtils.FRAME_PER_WIDTH_SCREEN - 1) * TrimUtils.calculateWidthOfThumbnail(),
            0f,
            0f
        ).apply {
            duration = requiredDuration.toLong()
            repeatCount = -1
            setView(binding.videoView, binding.viewCurrentSeek, binding.ivPlay)
            fillAfter = false
            interpolator = LinearInterpolator()
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {
                }

                override fun onAnimationEnd(animation: Animation?) {
                }

                override fun onAnimationRepeat(animation: Animation?) {
                    binding.videoView.seekTo(startTrim.toInt())
                }
            })
        }
        MediaUtils.getMediaFromIntent(intent)?.let { inputVideo = it }
        val rotation = MediaUtils.rotationVideoFromMetaData(inputVideo.path)
        if (rotation == 90f || rotation == 270f) {
            binding.videoView.setVideoSize(inputVideo.height.toInt(), inputVideo.width.toInt())
        } else {
            binding.videoView.setVideoSize(inputVideo.width.toInt(), inputVideo.height.toInt())
        }
        binding.videoView.setVideoPath(inputVideo.path)
        binding.videoView.setOnClickListener {
            if (translateAnimation.isPlaying) {
                translateAnimation.pause()
            } else {
                translateAnimation.play()
            }
        }

        binding.tvRequiredDuration.text = DecimalFormat("#.#s").format(requiredDuration / 1000f)

        binding.ivClose.setOnClickListener {
            finish()
        }
        binding.btnReplace.setOnClickListener {
            inputVideo.startTrim = startTrim.toLong()
            inputVideo.endTrim = (inputVideo.startTrim + requiredDuration).toLong()
            setResult(Activity.RESULT_OK, Intent().apply {
                val media2String = Gson().toJson(inputVideo)
                putExtra(MediaConstants.MEDIA_DATA_KEY, media2String)
            })
            finish()
        }

        binding.scrollTimeline.setOnTouchListener { _, ev ->
            gestureDetector.onTouchEvent(ev)
            if (ev?.action == MotionEvent.ACTION_UP && !isFling) {
                seekVideo()
            }
            false
        }
    }

    private fun initViewModel() {
        viewModel = ViewModelProvider(this)[TrimReplaceViewModel::class.java]
        viewModel.getThumbnailData(
            inputVideo,
            TrimUtils.calculateTimeOfThumbnail(requiredDuration),
            TrimUtils.calculateWidthOfThumbnail()
        )
        viewModel.bitmapList.observe(this) { bitmaps ->
            Log.d(TAG, "onCreateView: $bitmaps")
            if (viewModel.storageVideo == null) {
                viewModel.storageVideo = inputVideo
                /** lần load bitmap fake */
                trimTimeline = TrimTimeline(this).apply {
                    val widthTrimFrame =
                        TrimUtils.calculateWidthOfTrimFrame(requiredDuration, inputVideo.duration)
                    val sizeOfThumbnail = TrimUtils.calculateWidthOfThumbnail()
                    /** sizeOfThumbnail bù thêm 2 khoảng đen ở 2 đầu
                    mỗi khoảng có width bằng 1/2 sizeOfThumbnail */
                    this.sizeOfThumbnail = sizeOfThumbnail
                    widthMeasure = (widthTrimFrame + sizeOfThumbnail).toInt()
                    heightMeasure = sizeOfThumbnail.toInt()
                    setThumbnailData(bitmaps)
                }
                binding.loading.visibility = View.GONE
                binding.layoutVideo.visibility = View.VISIBLE
                binding.layoutTimeline.visibility = View.VISIBLE
                binding.flTimeline.addView(trimTimeline)
                translateAnimation.startAnim()
                viewModel.startLazyLoadThumbnail()
            } else {
                /** các lần load lazy */
                trimTimeline.setThumbnailData(bitmaps)
                trimTimeline.invalidate()
            }
        }
    }

    private fun seekVideo() {
        val maxScrollX = binding.flTimeline.width - binding.scrollTimeline.width
        val maxStartTrim = inputVideo.duration - requiredDuration
        startTrim = 1f * maxStartTrim * binding.scrollTimeline.scrollX / maxScrollX
        translateAnimation.startTrim = startTrim
        translateAnimation.resetAnim()
    }

    override fun onPause() {
        super.onPause()
        binding.videoView.pause()
        currentPosition = binding.videoView.currentPosition
        if (translateAnimation.isPlaying) {
            translateAnimation.pause()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.videoView.seekTo(currentPosition)
    }
}