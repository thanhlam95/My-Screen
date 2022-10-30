package com.ltl.myscreen;


import androidx.lifecycle.MutableLiveData;

import com.ads.control.ads.wrapper.ApInterstitialAd;
import com.ads.control.ads.wrapper.ApNativeAd;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.nativead.NativeAd;

public class StorageCommon {
    private ApInterstitialAd interstitialAd;
    private InterstitialAd tutorialInterstitialAd;
    private InterstitialAd tutorialInterstitialAdFinal;
    private ApInterstitialAd tutorialInterstitialViewFile;
    public MutableLiveData<NativeAd> nativeLanguage  = new MutableLiveData<>();
    public MutableLiveData<ApNativeAd> nativeMain  = new MutableLiveData<>();
    public ApInterstitialAd getInterstitialAd() {
        return interstitialAd;
    }

    public void setInterstitialAd(ApInterstitialAd interstitialAd) {
        this.interstitialAd = interstitialAd;
    }
    public boolean interViewIsLoaded(){
        return interstitialAd != null && interstitialAd.isReady();
    }

    public InterstitialAd getTutorialInterstitialAd() {
        return tutorialInterstitialAd;
    }

    public void setTutorialInterstitialAd(InterstitialAd tutorialInterstitialAd) {
        this.tutorialInterstitialAd = tutorialInterstitialAd;
    }

    public InterstitialAd getTutorialInterstitialAdFinal() {
        return tutorialInterstitialAdFinal;
    }

    public void setTutorialInterstitialAdFinal(InterstitialAd tutorialInterstitialAdFinal) {
        this.tutorialInterstitialAdFinal = tutorialInterstitialAdFinal;
    }

    public ApInterstitialAd getTutorialInterstitialViewFile() {
        return tutorialInterstitialViewFile;
    }

    public void setTutorialInterstitialViewFile(ApInterstitialAd tutorialInterstitialViewFile) {
        this.tutorialInterstitialViewFile = tutorialInterstitialViewFile;
    }
}
