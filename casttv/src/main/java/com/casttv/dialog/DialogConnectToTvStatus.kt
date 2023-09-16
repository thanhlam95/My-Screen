package com.casttv.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.apero.remotecontroller.R
import com.apero.remotecontroller.databinding.DialogConnectionStatusBinding
import com.connectsdk.device.ConnectableDevice
import com.casttv.utils.Constants

class DialogConnectToTvStatus(
    var activity: Context,
    var onReconnect: (ConnectableDevice) -> Unit,
) :
    Dialog(activity, R.style.BaseDialog) {
    var binding: DialogConnectionStatusBinding = DataBindingUtil.inflate(
        LayoutInflater.from(activity),
        R.layout.dialog_connection_status,
        null,
        false
    )
    lateinit var device: ConnectableDevice

    override fun show() {

        super.show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(binding.root)
        // init view
        binding.txtCancel.setOnClickListener {
            dismiss()
        }
        binding.txtRetryConnect.setOnClickListener {
            onReconnect.invoke(device)
        }
    }

    fun progressConnectStatus(status: Int) {
        when (status) {
            Constants.CONNECT_DEVICE_SUCCESS -> {
                binding.llConnectionSuccessfully.visibility = View.VISIBLE
                binding.llConnecting.visibility = View.GONE
                binding.clConnectError.visibility = View.GONE
                binding.llConnectionSuccessfully.postDelayed({
                    dismiss()
                }, 2000)
            }
            Constants.CONNECT_DEVICE_CONNECTING -> {
                binding.clConnectError.visibility = View.GONE
                binding.llConnectionSuccessfully.visibility = View.GONE
                binding.llConnecting.visibility = View.VISIBLE
                binding.llConnecting.postDelayed({
                    progressConnectStatus(Constants.CONNECT_DEVICE_FALSE)
                    Constants.mTV?.cancelPairing()
                }, 30000)
            }
            Constants.CONNECT_DEVICE_FALSE -> {
                binding.clConnectError.visibility = View.VISIBLE
                binding.llConnectionSuccessfully.visibility = View.GONE
                binding.llConnecting.visibility = View.GONE
                val deviceName: String = if (device.friendlyName != null) {
                    device.friendlyName
                } else {
                    device.modelName
                }
                binding.txtContentConnectionStatus.text =
                    String.format(context.getString(R.string.unable_to_connect_device), deviceName)
            }
        }
    }
}