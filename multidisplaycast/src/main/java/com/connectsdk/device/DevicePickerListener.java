package com.connectsdk.device;

public interface DevicePickerListener {
    /**
     * Called when the user selects a device.
     * @param device
     */
    public void onPickDevice(ConnectableDevice device);

    /**
     * Called when the picker fails or was cancelled by the user.
     */
    public void onPickDeviceFailed(boolean canceled);
}
