package com.mediasdk.selectmedia.adapter

import android.widget.ImageView
import com.mediasdk.selectmedia.R
import com.mediasdk.selectmedia.model.MediaFolder
import com.mediasdk.selectmedia.utils.MediaType
import com.bumptech.glide.GenericTransitionOptions
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder

class FolderAdapter : BaseQuickAdapter<MediaFolder, BaseViewHolder>(R.layout.item_media_folder) {
    var isExtractAudio = false
    override fun convert(holder: BaseViewHolder, item: MediaFolder) {
        if (item.medias.isNotEmpty()) {
            Glide.with(context).load(item.medias[0].path).override(400)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .transition(GenericTransitionOptions.with(R.anim.alpha_animation))
                .into(holder.getView(R.id.ivThumbnail) as ImageView)
        }
        holder.setText(R.id.tvFolderName, item.name)
            .setText(R.id.tvTotalVideo, item.medias.size.toString())
    }

    fun setFolderList(folderList: MutableList<MediaFolder>) {
        if (isExtractAudio) {
            val videoFolderList = mutableListOf<MediaFolder>()
            folderList.forEach { folder ->
                val videoList = folder.medias.filter { media ->
                    media.type == MediaType.VIDEO
                }.toMutableList()
                if (videoList.isNotEmpty()) {
                    videoFolderList.add(MediaFolder(folder.id, folder.name, videoList))
                }
            }
            setNewInstance(videoFolderList)
        } else {
            setNewInstance(folderList)
        }
    }
}