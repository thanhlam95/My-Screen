package com.ltl.myscreen.ui.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.ltl.myscreen.R
import com.ltl.myscreen.databinding.ItemVideoHomeBinding
import com.ltl.myscreen.model.Video
import com.ltl.myscreen.ui.listener.SavedViewAdapterListener
import com.ltl.myscreen.utils.Constants
import com.ltl.myscreen.utils.FileUtils
import com.ltl.myscreen.utils.Utils
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

class SavedVideoAdapter(
    private val context: Context,
    private val listener: SavedViewAdapterListener
): RecyclerView.Adapter<SavedVideoAdapter.SavedVideoViewHolder>() {
    var videoList: ArrayList<Video> = ArrayList()
        @SuppressLint("NotifyDataSetChanged")
        set(value) {
            videoList.clear()
            videoList.addAll(value)
            notifyDataSetChanged()
        }
    private val decimalFormat = DecimalFormat("###.##", DecimalFormatSymbols(Locale.US))
        .apply {
            this.roundingMode = RoundingMode.UP
        }

    inner class SavedVideoViewHolder(private val binding: ItemVideoHomeBinding) :
        RecyclerView.ViewHolder(binding.root) {

            fun onBind(model: Video, pos: Int) {
                binding.txtFileName.isSelected = true
//                binding.imgThumb.setImageURI(model.path)
                Glide.with(context)
                    .load(model.path)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(binding.imgThumb)
                binding.txtFileName.text = model.fileName
                binding.txtLastModified.text = Utils.getDate(model.lastModified, Constants.DATE_FORMAT_PATTERN)
                binding.txtOriginSize.text =
                    context.getString(R.string.file_size_megabyte, decimalFormat.format(model.originalSize))
                binding.txtDuration.text = FileUtils.formatDuration(model.duration )

                binding.root.setOnClickListener {
                    listener.onVideoClicked(model, pos )
                }
            }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedVideoViewHolder {
        return SavedVideoViewHolder(
            ItemVideoHomeBinding
                .inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: SavedVideoViewHolder, position: Int) {
        holder.onBind(videoList[position], position)
    }

    override fun getItemCount(): Int {
        return videoList.size
    }
}