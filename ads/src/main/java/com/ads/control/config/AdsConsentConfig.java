package com.ads.control.config;

/**
 * Created by lamlt on 02/11/2023.
 */
public class AdsConsentConfig {

    public AdsConsentConfig(Boolean enableUMP) {
        this.enableUMP = enableUMP;
    }

    private Boolean enableUMP;
    private Boolean enableDebug = false;
    private String testDevice = "";
    private Boolean resetData = false;

    public Boolean getEnableDebug() {
        return enableDebug;
    }

    public void setEnableDebug(Boolean enableDebug) {
        this.enableDebug = enableDebug;
    }

    public String getTestDevice() {
        return testDevice;
    }

    public void setTestDevice(String testDevice) {
        this.testDevice = testDevice;
    }

    public Boolean getResetData() {
        return resetData;
    }

    public void setResetData(Boolean resetData) {
        this.resetData = resetData;
    }
}
