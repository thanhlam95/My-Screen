package com.casttv.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.casttv.R
import com.casttv.databinding.ItemDeviceToConnectBinding
import com.casttv.utils.Constants
import com.connectsdk.device.ConnectableDevice

class DeviceConnectAdapter(
    val context: Context,
    val itemClick: (ConnectableDevice) -> Unit
) :
    RecyclerView.Adapter<DeviceConnectAdapter.DeviceConnectAdapterVH>() {
    private val listDeviceConnect: ArrayList<ConnectableDevice> = ArrayList()
    fun getListDevicesConnect(): ArrayList<ConnectableDevice> {
        return this.listDeviceConnect
    }

    inner class DeviceConnectAdapterVH(val binding: ItemDeviceToConnectBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceConnectAdapterVH {
        return DeviceConnectAdapterVH(
            ItemDeviceToConnectBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: DeviceConnectAdapterVH, position: Int) = with(holder) {
        val device = getItem(position)
        val deviceName: String = if (device.friendlyName != null) {
            device.friendlyName
        } else {
            device.modelName
        }
        binding.txtTitle.text = deviceName
        binding.txtDeviceName.text = device.connectedServiceNames
        itemView.setOnClickListener {
            itemClick(listDeviceConnect[position])
        }

        binding.txtConnected.isVisible = device == Constants.mTV

        binding.imgLogoV2.setImageDrawable(
            ContextCompat.getDrawable(
                binding.root.context,
                if (device == Constants.mTV) R.drawable.ic_connected_device_reskin
                else R.drawable.ic_not_connected_device_reskin
            )
        )

        binding.txtTitle.setTextColor(
            ContextCompat.getColor(
                binding.root.context,
                if(device == Constants.mTV) R.color.color_3083ff
                else R.color.white
            )
        )

        binding.txtDeviceName.setTextColor(
            ContextCompat.getColor(
                binding.root.context,
                if(device == Constants.mTV) R.color.white
                else R.color.color_ACAEB1,
            )
        )
    }

    override fun getItemCount(): Int = listDeviceConnect.size

    fun removeItem(position: Int) {
        listDeviceConnect.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, listDeviceConnect.size)
    }

    fun getItem(position: Int): ConnectableDevice {
        return listDeviceConnect[position]
    }

    fun addItem(device: ConnectableDevice) {
        listDeviceConnect.add(device)
        notifyItemChanged(listDeviceConnect.size - 1)
        notifyDataSetChanged()
    }

    fun insertItem(position: Int, device: ConnectableDevice) {
        listDeviceConnect.add(position, device)
        notifyItemInserted(position)
    }
}
