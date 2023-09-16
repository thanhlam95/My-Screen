package com.casttv.service;

import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import androidx.core.app.JobIntentService;

import com.connectsdk.discovery.DiscoveryManager;
import com.connectsdk.discovery.provider.CastDiscoveryProvider;
import com.connectsdk.discovery.provider.SSDPDiscoveryProvider;
import com.connectsdk.service.CastService;
import com.connectsdk.service.DLNAService;
import com.connectsdk.service.NetcastTVService;
import com.connectsdk.service.RokuService;
import com.connectsdk.service.WebOSTVService;

public class DeviceConnectService extends JobIntentService {
    public static final int JOB_ID = 1;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onHandleWork(Intent intent) {
    }

    public static void enqueueWork(Context context, Intent intent) {
        JobIntentService.enqueueWork(context, DeviceConnectService.class, 1, intent);
    }

    public void onCreate() {
        Class<SSDPDiscoveryProvider> cls = SSDPDiscoveryProvider.class;
        super.onCreate();
        if (DiscoveryManager.getInstance() == null) {
            DiscoveryManager.init(getApplicationContext());
        }
        if (DiscoveryManager.getInstance() != null) {
            DiscoveryManager.getInstance().registerDeviceService(CastService.class, CastDiscoveryProvider.class);
            DiscoveryManager.getInstance().registerDeviceService(RokuService.class, cls);
            DiscoveryManager.getInstance().registerDeviceService(DLNAService.class, cls);
            DiscoveryManager.getInstance().registerDeviceService(WebOSTVService.class, cls);
            DiscoveryManager.getInstance().registerDeviceService(NetcastTVService.class, cls);
            DiscoveryManager.getInstance().setPairingLevel(DiscoveryManager.PairingLevel.ON);
            DiscoveryManager.getInstance().start();
        }
    }
}
