package com.casttv.connect_sdk_tv

import android.content.Intent
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.casttv.R
import com.casttv.adapter.DeviceConnectAdapter
import com.casttv.base.Base2Activity
import com.casttv.cast_video_audio.CastVideoAudioActivity
import com.casttv.databinding.ActivityDevicesScanningBinding
import com.casttv.local.PreferenceHelper
import com.casttv.utils.Constants
import com.casttv.utils.DialogUtils
import com.casttv.utils.Network
import com.connectsdk.core.Util
import com.connectsdk.device.ConnectableDevice
import com.connectsdk.discovery.DiscoveryManager
import com.connectsdk.discovery.DiscoveryManagerListener
import com.connectsdk.service.command.ServiceCommandError
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

class DevicesScanningActivity :
    Base2Activity<ActivityDevicesScanningBinding>(R.layout.activity_devices_scanning) {
    private lateinit var deviceConnectAdapter: DeviceConnectAdapter

    @Inject
    lateinit var preferenceHelper: PreferenceHelper

    companion object {
        private const val TAG = "DevicesScanningDialog"
    }

    override fun initView() {
        devicesDiscovery()
        binding.rcvTvList.layoutManager = LinearLayoutManager(this)
        deviceConnectAdapter = DeviceConnectAdapter(this, itemClick = {

            val data = Intent()
            data.putExtra(
                Constants.ACTION_CONNECT_DEVICES,
                it != Constants.mTV
            )
            if (it == Constants.mTV) {
                val deviceName: String = if (it.friendlyName != null) {
                    it.friendlyName
                } else {
                    it.modelName
                }
                DialogUtils.showConfirmDialog(
                    activity = this,
                    content = deviceName,
                    description = it.connectedServiceNames,
                    onNegativeClick = {

                    },
                    positive = getString(R.string.disconnect)
                ) {
                    CastVideoAudioActivity.DataVideoAudioHolder.dataDevice = null
                    Constants.connectableDevice = null
                    setResult(RESULT_OK, data)
                    this@DevicesScanningActivity.finish()
                }
            } else {
                CastVideoAudioActivity.DataVideoAudioHolder.dataDevice = it
                Constants.connectableDevice = it
                setResult(RESULT_OK, data)
                finish()
            }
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
        initAds()
    }

    private fun checkConnectNetwork() {
        if (!Network(this).isConnected()) {
            try {
                DialogUtils.showNoInternetDialog(
                    this,
                    onRetryClick = {
                        checkConnectNetwork()
                    },
                    onCancelClick = {
                        finish()
                    })
            } catch (ex: Exception) {
                ex.printStackTrace()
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

    private fun initAds() {
/*        if (!AppPurchase.getInstance().isPurchased
            && preferenceHelper.isShowBannerScan
            && isNetworkConnecting()
        ) {
            binding.frAds.toVisible()
            binding.vLineBot.toVisible()
            AperoAd.getInstance().loadBanner(
                this,
                BuildConfig.banner_scan,
            )
        } else {
            binding.frAds.toGone()
            binding.vLineBot.toGone()
        }*/
    }
}