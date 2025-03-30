package com.ads.control.model;

import android.util.Log;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

@Keep
public class ConvertCurrencyResponseModel {
    @SerializedName("new_amount")
    private double newAmount;
    @SerializedName("new_currency")
    private String targetCurrency;
    @SerializedName("old_currency")
    private String sourceCurrency;
    @SerializedName("old_amount")
    private double oldAmount;

    public double getNewAmount() {
        return newAmount;
    }

    public void setNewAmount(double newAmount) {
        this.newAmount = newAmount;
    }

    public String getTargetCurrency() {
        return targetCurrency;
    }

    public void setTargetCurrency(String targetCurrency) {
        this.targetCurrency = targetCurrency;
    }

    public String getSourceCurrency() {
        return sourceCurrency;
    }

    public void setSourceCurrency(String sourceCurrency) {
        this.sourceCurrency = sourceCurrency;
    }

    public double getOldAmount() {
        return oldAmount;
    }

    public void setOldAmount(double oldAmount) {
        this.oldAmount = oldAmount;
    }

    @NonNull
    @Override
    public String toString() {
        return "oldAmount: " + oldAmount + "" + sourceCurrency + " newAmount: " + newAmount + "" + targetCurrency;
    }
}
