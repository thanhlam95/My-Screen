package com.casttv.cast_photo.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.casttv.R
import com.casttv.databinding.ItemImageCastBinding
import com.casttv.modle.TypeModel
import java.util.ArrayList

class CastPhotoAdapter(
    private val activity: Activity,
    private val onItemClick: (TypeModel) -> Unit
) : RecyclerView.Adapter<CastPhotoAdapter.ImageViewHolder>() {

    var listItem = ArrayList<TypeModel>()
        set(value) {
            listItem.clear()
            field = value
            notifyDataSetChanged()
        }
    var selectedPos = -1

    inner class ImageViewHolder(val binding : ItemImageCastBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(url: String, isSelected: Boolean) {
             if (isSelected) {
                 binding.llItem.setBackgroundResource(R.drawable.bg_image_selected)
             } else {
                 binding.llItem.setBackgroundResource(0)
             }
            Glide.with(activity).load(url).into(binding.imgItem)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        return ImageViewHolder(
            ItemImageCastBinding.inflate(
                LayoutInflater.from(activity),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.itemView.setOnClickListener {
            onItemClick.invoke(listItem[position])
            notifyItemChanged(selectedPos)
            notifyItemChanged(position)
            selectedPos = position
        }
        holder.bind(listItem[position].path, position == selectedPos)
    }

    override fun getItemCount(): Int {
        return listItem.size
    }

    fun setSelectItem(position: Int) {
        val oldPosit = selectedPos
        selectedPos = position
        notifyItemChanged(oldPosit)
        notifyItemChanged(selectedPos)
    }
}
