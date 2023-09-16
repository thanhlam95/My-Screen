package com.casttv

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.connectsdk.device.ConnectableDevice
import com.connectsdk.device.ConnectableDeviceListener
import com.casttv.utils.Constants
import com.casttv.databinding.DialogDeviceConnectedBinding
import com.casttv.utils.Utils


class DialogUtil {
    companion object {
        fun showDialogDeviceConnected(context: Context, device: ConnectableDevice, onDisconnect: () -> Unit) {
            val dialog: Dialog
            val binding: DialogDeviceConnectedBinding = DataBindingUtil.inflate(
                LayoutInflater.from(context),
                R.layout.dialog_device_connected,
                null,
                false
            )
            dialog = createDialogView(binding.root, context)
            val titleDevice: String = if (device.friendlyName != null) {
                device.friendlyName
            } else {
                device.modelName
            }
            binding.txtTitleDevice.text = titleDevice
            binding.txtDeviceName.text = device.connectedServiceNames
            binding.txtDisconnect.setOnClickListener {
                onDisconnect()
                dialog.dismiss()
            }
            binding.txtCancel.setOnClickListener {
                dialog.dismiss()
            }
            dialog.window?.let { Utils.hideSystemNavigationDependRemote(it, context) }
            dialog.show()
        }

        private fun createDialogView(view: View, context: Context) : Dialog  {
            val dialog = Dialog(context)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setContentView(view)
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val width = (context.resources.displayMetrics.widthPixels * 0.90).toInt()
            dialog.window?.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
            dialog.window?.let { Utils.hideSystemNavigationDependRemote(it, context) }
            return  dialog
        }

        fun showDialogDisconnectTV(context: Context, deviceListener: ConnectableDeviceListener,iConnectTV: IConnectTV) {
            Constants.mTV?.let {
                showDialogDeviceConnected(context, it) {
                    Constants.mTV?.let {
                        if (Constants.mTV?.isConnected!!) {
                            Constants.mTV?.disconnect()
                        }
                        Constants.mTV?.removeListener(deviceListener)
                        Constants.mTV = null
                        Looper.getMainLooper()?.let {
                            Handler(it).post {
                                iConnectTV.onDisconnect()
                            }
                        }
                    }
                }
            }
        }

        fun showDialogDisconnectTV(context: Context, disconnect: () -> Unit) {
            Constants.mTV?.let {
                showDialogDeviceConnected(context, it) {
                    disconnect.invoke()
                }
            }
        }
    }
}