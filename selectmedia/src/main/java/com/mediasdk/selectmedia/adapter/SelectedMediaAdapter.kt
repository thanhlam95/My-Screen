package com.mediasdk.selectmedia.adapter

import android.widget.ImageView
import com.mediasdk.selectmedia.R
import com.mediasdk.selectmedia.model.StorageMedia
import com.mediasdk.selectmedia.utils.ActionType
import com.bumptech.glide.Glide
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder
import java.text.DecimalFormat

class SelectedMediaAdapter(private val actionType: Int) :
    BaseQuickAdapter<StorageMedia, BaseViewHolder>(
        if (actionType == ActionType.SELECT_TEMPLATE) R.layout.item_selected_template_media
        else R.layout.item_selected_media
    ) {

    /** các biến cho case template **/
    var listDuration = mutableListOf<Long>()
    var mapInputMedia = mutableMapOf<Int, StorageMedia?>()
    var numberInput: Int = 0
    var onRequiredDuration: ((Long) -> Unit)? = null
    var onAddSuccess: ((Boolean) -> Unit)? = null

    override fun convert(holder: BaseViewHolder, item: StorageMedia) {
        if (actionType != ActionType.SELECT_TEMPLATE) {
            Glide.with(context).load(item.path).override(100)
                .into(holder.getView(R.id.ivSelected) as ImageView)
        } else {
            Glide.with(context).load(mapInputMedia[holder.layoutPosition]?.path).override(100)
                .into(holder.getView(R.id.ivSelected) as ImageView)
            holder.setText(
                R.id.tvRequiredDuration,
                DecimalFormat("#.#s").format(listDuration[holder.layoutPosition] / 1000f)
            ).setVisible(R.id.viewSelected, holder.layoutPosition == numberInput)
            val isSelectedMedia = mapInputMedia[holder.layoutPosition] != null
            holder.setVisible(R.id.ivRemoveMedia, isSelectedMedia)
                /*.setVisible(R.id.ivEdit, isSelectedMedia) //TODO: phase 2*/
                .setVisible(R.id.tvRequiredDuration, !isSelectedMedia)
        }
    }

    fun setInputData(listDuration: MutableList<Long>) {
        this.listDuration = listDuration
        val listItem = mutableListOf<StorageMedia>()
        repeat(listDuration.size) {
            listItem.add(StorageMedia.Builder().build())
            mapInputMedia[it] = null
        }
        setNewInstance(listItem)
    }

    fun addStorageMedia(storageMedia: StorageMedia) {
        if (numberInput < 0) return
        mapInputMedia[numberInput] = storageMedia
        notifyItemChanged(numberInput)
    }

    fun updateIndexInput() {
        if (numberInput < 0) return
        mapInputMedia.forEach { (index, storageMedia) ->
            if (storageMedia == null) {
                selectIndex(index)
                return
            }
        }
        val index = numberInput
        numberInput = -1
        notifyItemChanged(index)
        onAddSuccess?.invoke(true)
    }

    fun selectIndex(index: Int) {
        val oldIndex = numberInput
        numberInput = index
        notifyItemChanged(oldIndex)
        notifyItemChanged(numberInput)
        onRequiredDuration?.invoke(listDuration[numberInput])
        onAddSuccess?.invoke(false)
    }

    fun getAllMediaSelected(): MutableSet<String> {
        return mapInputMedia.map { (_, storageMedia) ->
            storageMedia?.path ?: ""
        }.toMutableSet()
    }
}