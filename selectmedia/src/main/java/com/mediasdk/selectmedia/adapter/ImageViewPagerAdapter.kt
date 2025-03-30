package com.mediasdk.selectmedia.adapter

import android.graphics.drawable.Drawable
import com.mediasdk.selectmedia.R
import com.mediasdk.selectmedia.model.StorageMedia
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder

class ImageViewPagerAdapter :
    BaseQuickAdapter<StorageMedia, BaseViewHolder>(R.layout.item_preview_image) {
    override fun convert(holder: BaseViewHolder, item: StorageMedia) {
        Glide.with(context).load(item.path).listener(object : RequestListener<Drawable> {
            override fun onLoadFailed(
                e: GlideException?, model: Any?, target: Target<Drawable>?, isFirstResource: Boolean
            ): Boolean {
                holder.setGone(R.id.loadingMedia, true).setVisible(R.id.ivPreviewImage, true)
                return false
            }

            override fun onResourceReady(
                resource: Drawable?,
                model: Any?,
                target: Target<Drawable>?,
                dataSource: DataSource?,
                isFirstResource: Boolean
            ): Boolean {
                holder.setGone(R.id.loadingMedia, true).setVisible(R.id.ivPreviewImage, true)
                return false
            }
        }).into(holder.getView(R.id.ivPreviewImage))
    }
}