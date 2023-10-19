package com.casttv.connect_sdk_tv

import android.app.Dialog
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.casttv.R
import com.casttv.adapter.DeviceConnectAdapter
import com.casttv.base.Base2Activity
import com.casttv.base.BaseActivity
import com.casttv.cast_video_audio.CastVideoAudioActivity
import com.casttv.databinding.ActivityDevicesScanningBinding
import com.casttv.utils.Constants
import com.casttv.utils.DialogUtils
import com.casttv.utils.Network
import com.connectsdk.core.Util
import com.connectsdk.device.ConnectableDevice
import com.connectsdk.discovery.DiscoveryManager
import com.connectsdk.discovery.DiscoveryManagerListener
import com.connectsdk.service.command.ServiceCommandError

class DevicesScanningActivity : Base2Activity<ActivityDevicesScanningBinding>(R.layout.activity_devices_scanning) {
    private lateinit var deviceConnectAdapter: DeviceConnectAdapter
    private lateinit var dialogNoInternet: Dialog

    companion object {
        private const val TAG = "DevicesScanningDialog"
    }
    override fun initView() {
        devicesDiscovery()
        binding.rcvTvList.layoutManager = LinearLayoutManager(this)
        deviceConnectAdapter = DeviceConnectAdapter(this, itemClick = {
            CastVideoAudioActivity.DataVideoAudioHolder.dataDevice = it
            Constants.connectableDevice = it
            setResult(RESULT_OK)
            finish()
        })
        if (deviceConnectAdapter.getListDevicesConnect().size != 0) {
            binding.rcvTvList.visibility = View.VISIBLE
            binding.lottieLoading.visibility = View.GONE
        } else {
            binding.rcvTvList.visibility = View.GONE
            binding.lottieLoading.visibility = View.VISIBLE
        }
        binding.rcvTvList.adapter = deviceConnectAdapter
        binding.imgBack.setOnClickListener {
            onBackPressed()
        }
        checkConnectNetwork()
    }

    private fun checkConnectNetwork() {
        if (!Network(this).isConnected()) {
            if (!this::dialogNoInternet.isInitialized && !isFinishing) {
                dialogNoInternet = DialogUtils.showStatusDialog(
                    this,
                    DialogUtils.STATUS_NO_INTERNET,
                    "", {
                        finish()
                    }
                ) {
                    if (Network(this).isConnected()) {
                        dialogNoInternet.cancel()
                    }
                }
            }
            if ( !isFinishing && !dialogNoInternet.isShowing) {
                   dialogNoInternet.show()
            }
        }
    }

    private fun devicesDiscovery() {
        DiscoveryManager.getInstance().addListener(object : DiscoveryManagerListener {
            override fun onDeviceAdded(manager: DiscoveryManager?, device: ConnectableDevice?) {
                Util.runOnUI(Runnable {
                    var index = -1
                    for (i in 0 until deviceConnectAdapter.getListDevicesConnect().size) {
                        val d: ConnectableDevice = deviceConnectAdapter.getListDevicesConnect()[i]
                        var newDeviceName = device?.friendlyName
                        var dName = d.friendlyName
                        if (newDeviceName == null) {
                            newDeviceName = device?.modelName
                        }
                        if (dName == null) {
                            dName = d.modelName
                        }
                        if (d.ipAddress == device?.ipAddress
                            && d.friendlyName.equals(device?.friendlyName)
                            && !manager?.isServiceIntegrationEnabled!!
                            && d.serviceId.equals(
                                device?.serviceId
                            )
                        ) {
                            deviceConnectAdapter.getListDevicesConnect().remove(d)
                            if (device?.serviceId != "DIAL") {
                                if (device?.friendlyName?.contains("LG") == true && device.serviceId == "DLNA") {
                                } else {
                                    device?.let { deviceConnectAdapter.insertItem(i, it) }
                                }
                            }
                            return@Runnable
                        }
                        if (newDeviceName?.compareTo(dName, ignoreCase = true)!! < 0) {
                            index = i
                            if (device?.serviceId != "DIAL") {
                                if (device?.friendlyName?.contains("LG") == true && device.serviceId == "DLNA") {
                                } else {
                                    device?.let { deviceConnectAdapter.insertItem(index, it) }
                                }
                            }
                            break
                        }
                    }
                    if (index == -1) {
                        if (device?.serviceId != "DIAL") {
                            if (device?.friendlyName?.contains("LG") == true && device.serviceId == "DLNA") {
                            } else {
                                device?.let { deviceConnectAdapter.addItem(it) }
                            }
                        }
                        binding.rcvTvList.visibility = View.VISIBLE
                        binding.lottieLoading.visibility = View.GONE
                    }
                })
            }

            override fun onDeviceUpdated(manager: DiscoveryManager?, device: ConnectableDevice?) {
                Util.runOnUI {
                    deviceConnectAdapter.notifyDataSetChanged()
                    if (device != null) {
                        binding.rcvTvList.visibility = View.VISIBLE
                        binding.lottieLoading.visibility = View.GONE
                    }
                }
            }

            override fun onDeviceRemoved(manager: DiscoveryManager?, device: ConnectableDevice?) {
                Util.runOnUI {
                    checkConnectNetwork()
                    deviceConnectAdapter.getListDevicesConnect().indexOf(device)
                        .let {
                            if (it >= 0) {
                                deviceConnectAdapter.removeItem(it)
                            }
                        }
                    if (deviceConnectAdapter.itemCount == 0) {
                        binding.rcvTvList.visibility = View.GONE
                        binding.lottieLoading.visibility = View.VISIBLE
                    }
                }
            }

            override fun onDiscoveryFailed(
                manager: DiscoveryManager?,
                error: ServiceCommandError?
            ) {
                Util.runOnUI {
                    deviceConnectAdapter.getListDevicesConnect().clear()
                    binding.rcvTvList.visibility = View.GONE
                    binding.lottieLoading.visibility = View.VISIBLE
                }
            }

        })
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}