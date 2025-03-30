package com.mediasdk.selectmedia.adapter

import android.widget.ImageView
import android.widget.LinearLayout
import com.mediasdk.selectmedia.R
import com.mediasdk.selectmedia.model.StorageMedia
import com.mediasdk.selectmedia.utils.ActionType
import com.mediasdk.selectmedia.utils.MediaType
import com.mediasdk.selectmedia.utils.MediaUtils
import com.bumptech.glide.GenericTransitionOptions
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder

class MediaAdapter(private val actionType: Int) :
    BaseQuickAdapter<StorageMedia, BaseViewHolder>(R.layout.item_storage_media) {
    /** chiều cao của phần layout chứa các item được chọn */
    var heightOfViewSelected = 0

    /** mảng để quản lý các item đã được chọn **/
    var selectedMedia = mutableListOf<StorageMedia>()
    var lastSelectedMediaPath = mutableSetOf<String>()
    var requiredDuration = 0f

    /** mảng để quản lý các index đã được chọn **/
    val selectedMediaIndex = mutableSetOf<Int>()
    var videoSelected: StorageMedia? = null
    init {
        addChildClickViewIds(R.id.layoutSelectedNotIndex)
    }

    override fun convert(holder: BaseViewHolder, item: StorageMedia) {
        Glide.with(context).load(item.path).override(500)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .transition(GenericTransitionOptions.with(R.anim.alpha_animation))
            .into(holder.getView(R.id.ivThumbnail) as ImageView)
        if (item.type == MediaType.VIDEO) {
            holder.setText(R.id.tvDuration, MediaUtils.formatDuration(item.duration))
        } else {
            holder.setText(R.id.tvDuration, "")
        }

        when (actionType) {
            ActionType.SELECT_SINGLE_AND_REPLACE -> {
                holder.setVisible(R.id.tvSelectedIndex, false)
                    .setVisible(
                        R.id.layoutSelectedIndex,
                        !MediaUtils.checkVideoLongerDuration(item, requiredDuration)
                    )
                    .setVisible(R.id.tvUsed, lastSelectedMediaPath.contains(item.path))
            }
            ActionType.EXTRACT_AUDIO_FROM_VIDEO -> {
                holder.setVisible(R.id.layoutSelectedNotIndex, true)
                    .setBackgroundResource(
                        R.id.viewSelectedNotIndex,
                        if (item.id == videoSelected?.id) R.drawable.bg_number_selected
                        else R.drawable.bg_number_not_selected
                    )
            }
            ActionType.SELECT_MULTIPLE -> {
                val selectedIndex = selectedMedia.indexOf(item)
                if (selectedIndex >= 0) {
                    selectedMediaIndex.add(holder.layoutPosition)
                    holder.setVisible(R.id.layoutSelectedIndex, true)
                        .setText(R.id.tvSelectedIndex, (selectedIndex + 1).toString())
                } else {
                    selectedMediaIndex.remove(holder.layoutPosition)
                    holder.setVisible(R.id.layoutSelectedIndex, false)
                }
                holder.setVisible(R.id.tvUsed, lastSelectedMediaPath.contains(item.path))
                    .setVisible(R.id.layoutSelectedNotIndex, true)
            }
            ActionType.SELECT_TEMPLATE -> {
                holder.setText(R.id.tvUsed, context.getString(R.string.added))
                    .setVisible(R.id.tvUsed, lastSelectedMediaPath.contains(item.path))
                    .setVisible(R.id.tvSelectedIndex, false)
                    .setVisible(
                        R.id.layoutSelectedIndex,
                        !MediaUtils.checkVideoLongerDuration(item, requiredDuration)
                    )

                val layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                )
                layoutParams.setMargins(
                    context.resources.getDimension(com.intuit.sdp.R.dimen._1sdp).toInt(),
                    0,
                    context.resources.getDimension(com.intuit.sdp.R.dimen._1sdp).toInt(),
                    if (holder.layoutPosition / 3 == data.lastIndex / 3) heightOfViewSelected
                    else context.resources.getDimension(com.intuit.sdp.R.dimen._2sdp).toInt()
                )
                holder.itemView.layoutParams = layoutParams
            }
        }
    }

    fun notifyListSelectedItem() {
        for (index in selectedMediaIndex) {
            notifyItemChanged(index)
        }
    }

    fun setRequiredDurationTemplate(requiredDuration: Long) {
        this.requiredDuration = requiredDuration.toFloat()
        notifyDataSetChanged()
    }
}