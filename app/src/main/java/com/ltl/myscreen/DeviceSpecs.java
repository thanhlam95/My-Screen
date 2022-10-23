package com.ltl.myscreen;

import android.os.Build;
import android.os.Build.VERSION;

public class DeviceSpecs {

    public String getModel() {
        return Build.MODEL;
    }

    public String getProductName() {
        return Build.PRODUCT;
    }

    public String getOSVersion() {
        return VERSION.RELEASE;
    }

    public String getSDKVersion() {
        return VERSION.SDK;
    }

    public String getVersionCodename() {
        return VERSION.CODENAME;
    }

    public int getVersionSDKINT() {
        return VERSION.SDK_INT;
    }
}
