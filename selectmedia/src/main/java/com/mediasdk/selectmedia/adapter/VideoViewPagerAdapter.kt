package com.mediasdk.selectmedia.adapter

import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.VideoView
import com.mediasdk.selectmedia.R
import com.mediasdk.selectmedia.model.StorageMedia
import com.mediasdk.selectmedia.utils.CustomVideoView
import com.mediasdk.selectmedia.utils.MediaUtils
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder

class VideoViewPagerAdapter :
    BaseQuickAdapter<StorageMedia, BaseViewHolder>(R.layout.item_preview_video) {
    var currentPreviewIndex = -1
    var currentTimePlaying = 0
    var mediaPlayer: MediaPlayer? = null
    var isOnPause = false
    var onErrorMedia: () -> Unit = {}
    var currentVideoView: VideoView? = null

    private val updateTimeHandler = Handler(Looper.getMainLooper())
    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            val seekbarTime = getViewByPosition(
                currentPreviewIndex, R.id.seekbarTime
            ) as SeekBar?
            val videoView = getViewByPosition(
                currentPreviewIndex, R.id.videoView
            ) as VideoView?
            seekbarTime?.progress = videoView?.currentPosition ?: 0
            updateTimeHandler.postDelayed(this, 50)
        }
    }

    override fun convert(holder: BaseViewHolder, item: StorageMedia) {
        val videoView = holder.getView<CustomVideoView>(R.id.videoView)
        val seekbarTime = holder.getView<SeekBar>(R.id.seekbarTime)
        videoView.apply {
            val mRotation = MediaUtils.rotationVideoFromMetaData(item.path)
            if (mRotation == 90f || mRotation == 270f) {
                setVideoSize(item.height.toInt(), item.width.toInt())
            } else {
                setVideoSize(item.width.toInt(), item.height.toInt())
            }
            setVideoPath(item.path)
            setOnPreparedListener {
                seekbarTime.max = it.duration
                holder.setGone(R.id.loadingMedia, true).setVisible(R.id.layoutVideo, true)
                if (currentPreviewIndex == holder.layoutPosition) {
                    mediaPlayer = it
                    if (isOnPause) {
                        it.seekTo(currentTimePlaying.toLong(), MediaPlayer.SEEK_CLOSEST)
                        seekbarTime.progress = currentTimePlaying
                        pause()
                        isOnPause = false
                        holder.setVisible(R.id.ivPlayVideo, true)
                    } else {
                        seekTo(0)
                        start()
                        currentVideoView = videoView
                        holder.setVisible(R.id.ivPlayVideo, false)
                        updateTimeHandler.post(updateTimeRunnable)
                    }
                } else {
                    pause()
                    holder.setVisible(R.id.ivPlayVideo, true)
                }
            }
            setOnErrorListener { _, _, _ ->
                if (holder.layoutPosition == currentPreviewIndex) {
                    onErrorMedia()
                    holder.setGone(R.id.loadingMedia, true)
                }
                true
            }
            holder.itemView.setOnClickListener {
                holder.setVisible(R.id.ivPlayVideo, isPlaying)
                updateTimeHandler.removeCallbacks(updateTimeRunnable)
                if (isPlaying) {
                    pause()
                } else {
                    start()
                    currentVideoView = videoView
                    updateTimeHandler.post(updateTimeRunnable)
                }
            }
            setOnCompletionListener {
                seekTo(0)
                start()
                currentVideoView = videoView
            }
        }
        seekbarTime.max = item.duration.toInt()
        seekbarTime.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar, progress: Int, isFromUser: Boolean
            ) {
                currentTimePlaying = progress
                if (isFromUser) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        mediaPlayer?.seekTo(progress.toLong(), MediaPlayer.SEEK_CLOSEST)
                    } else {
                        mediaPlayer?.seekTo(progress)
                    }
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                updateTimeHandler.removeCallbacks(updateTimeRunnable)
                videoView.pause()
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                updateTimeHandler.post(updateTimeRunnable)
                videoView.start()
                currentVideoView = videoView
                holder.setGone(R.id.ivPlayVideo, true)
            }
        })
        if (holder.layoutPosition != currentPreviewIndex) {
            videoView.stopPlayback()
        }
    }

    fun cancelHandleTime() {
        updateTimeHandler.removeCallbacks(updateTimeRunnable)
    }

    fun pauseVideo() {
        updateTimeHandler.removeCallbacks(updateTimeRunnable)
        isOnPause = true
    }

    fun resumeVideo() {
        currentVideoView?.seekTo(currentTimePlaying)
    }

    fun updateCurrentPreview(currentIndex: Int) {
        val lastIndex = currentPreviewIndex
        currentPreviewIndex = currentIndex
        notifyItemChanged(lastIndex)
        notifyItemChanged(currentIndex)
    }
}