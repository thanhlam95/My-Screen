package com.mediasdk.selectmedia.select

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.DialogFragment
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.mediasdk.selectmedia.R
import com.mediasdk.selectmedia.adapter.ImageViewPagerAdapter
import com.mediasdk.selectmedia.adapter.VideoViewPagerAdapter
import com.mediasdk.selectmedia.databinding.DialogPreviewMediaBinding
import com.mediasdk.selectmedia.model.StorageMedia
import com.mediasdk.selectmedia.utils.ActionType
import com.mediasdk.selectmedia.utils.MediaType
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder

class PreviewMediaDialogFragment(
    private val mediaIndex: Int,
    private val listMedia: MutableList<StorageMedia>,
    private val listSelectedMedia: MutableList<StorageMedia>,
    private val actionType: Int,
    private val onSelectMedia: (position: Int, media: StorageMedia) -> Unit
) : DialogFragment() {
    private lateinit var binding: DialogPreviewMediaBinding
    private lateinit var previewAdapter: BaseQuickAdapter<StorageMedia, BaseViewHolder>

    private var videoSelected: StorageMedia? = null
    private var isVideoType = false
    private var isScrolled = false
    private var videoPlayErrorDialog: VideoPlayErrorDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Theme_NoActionBar)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.requestFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.BLACK))
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = DialogPreviewMediaBinding.inflate(inflater, container, false)
        if (actionType == ActionType.EXTRACT_AUDIO_FROM_VIDEO && listSelectedMedia.isNotEmpty()) {
            videoSelected = listSelectedMedia[0]
        }
        binding.viewSelected.setOnClickListener {
            val position = binding.previewViewPager.currentItem
            if (actionType == ActionType.SELECT_MULTIPLE) {
                if (listSelectedMedia.contains(listMedia[position])) {
                    listSelectedMedia.remove(listMedia[position])
                } else {
                    listSelectedMedia.add(listMedia[position])
                }
            } else {
                videoSelected = if (videoSelected == listMedia[position]) {
                    null
                } else {
                    listMedia[position]
                }
            }

            setPreviewMedia()
            onSelectMedia(position, listMedia[position])
        }
        binding.ivClose.setOnClickListener {
            dismiss()
        }

        isVideoType = listMedia[0].type == MediaType.VIDEO
        previewAdapter = if (isVideoType) VideoViewPagerAdapter() else ImageViewPagerAdapter()
        binding.previewViewPager.adapter = previewAdapter
        previewAdapter.setNewInstance(listMedia)
        binding.previewViewPager.setCurrentItem(mediaIndex, false)
        binding.previewViewPager.registerOnPageChangeCallback(viewPagerListener)
        setPreviewMedia()
        (previewAdapter as? VideoViewPagerAdapter)?.let {
            binding.previewViewPager.offscreenPageLimit = 1
            it.updateCurrentPreview(mediaIndex)
            it.onErrorMedia = {
                if (videoPlayErrorDialog == null) {
                    videoPlayErrorDialog = VideoPlayErrorDialog(
                        requireContext(),
                        onNextVideo = {
                            val currentItem = binding.previewViewPager.currentItem
                            binding.previewViewPager.currentItem = currentItem + 1
                        }, onCancel = {
                            dismiss()
                        })
                }
                if (videoPlayErrorDialog!!.isShowing) videoPlayErrorDialog!!.dismiss()
                videoPlayErrorDialog!!.show()
            }
        }

        return binding.root
    }

    private fun setPreviewMedia() {
        var numberSelected: Int = -1
        var isSelected = false
        val media = listMedia[binding.previewViewPager.currentItem]
        if (actionType == ActionType.SELECT_MULTIPLE) {
            numberSelected = listSelectedMedia.indexOf(media)
            if (numberSelected < 0) {
                numberSelected = listSelectedMedia.size + 1
                isSelected = false
            } else {
                numberSelected += 1
                isSelected = true
            }
        } else if (actionType == ActionType.EXTRACT_AUDIO_FROM_VIDEO) {
            numberSelected = -1
            isSelected = media == videoSelected
        }
        if (numberSelected > 0) {
            binding.tvSelectedIndex.text = numberSelected.toString()
        }
        if (isSelected) binding.tvSelectedIndex.visibility = View.VISIBLE
        else binding.tvSelectedIndex.visibility = View.GONE
    }

    private val viewPagerListener: OnPageChangeCallback = object : OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            setPreviewMedia()

            /** view pager mặc định có position = 0, chặn việc mở từ phần tử đầu tiên được notify 2 lần, dẫn đến flickr*/
            if (mediaIndex != 0 || isScrolled) {
                binding.previewViewPager.post {
                    (previewAdapter as? VideoViewPagerAdapter)?.updateCurrentPreview(position)
                }
            }
            isScrolled = true
        }
    }

    override fun onPause() {
        super.onPause()
        (previewAdapter as? VideoViewPagerAdapter)?.pauseVideo()
    }

    override fun onResume() {
        super.onResume()
        (previewAdapter as? VideoViewPagerAdapter)?.resumeVideo()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.previewViewPager.unregisterOnPageChangeCallback(viewPagerListener)
        (previewAdapter as? VideoViewPagerAdapter)?.cancelHandleTime()
    }
}