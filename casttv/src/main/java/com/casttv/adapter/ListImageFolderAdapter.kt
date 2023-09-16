package com.casttv.adapter

import android.content.Context
import android.net.Uri
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.casttv.R
import com.casttv.base.BaseAdapter
import com.casttv.databinding.ItemImageBinding
import com.casttv.modle.TypeModel

class ListImageFolderAdapter(
    val context: Context,
    var onItemClick: (TypeModel) -> Unit,
    listImage: MutableList<TypeModel>,
) : BaseAdapter<ItemImageBinding, TypeModel>(listImage) {
    override val layoutRes: Int
        get() = R.layout.item_image

    override fun createVH(binding: ItemImageBinding): RecyclerView.ViewHolder =
        ImageViewHolder(binding)

    inner class ImageViewHolder(binding: ItemImageBinding) : BaseVH<Any?>(binding) {
        override fun onItemClickListener(data: TypeModel) {
            onItemClick.invoke(data)
        }

        override fun bind(data: TypeModel) {
            binding.model = data
            Glide.with(context).load(Uri.parse(data.image)).into(binding.imgPreview)
        }
    }
}