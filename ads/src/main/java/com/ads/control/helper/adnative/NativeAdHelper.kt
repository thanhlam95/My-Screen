package com.ads.control.helper.adnative

import android.app.Activity
import android.view.View
import android.widget.FrameLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApNativeAd
import com.ads.control.helper.AdOptionVisibility
import com.ads.control.helper.AdsHelper
import com.ads.control.helper.adnative.callback.NativeAdCallback
import com.ads.control.helper.adnative.params.AdNativeState
import com.ads.control.helper.adnative.params.NativeAdParam
import com.ads.control.helper.adnative.preload.NativeAdPreloadClientOption
import com.ads.control.helper.adnative.preload.NativeAdPreload
import com.facebook.shimmer.ShimmerFrameLayout
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

/**
 * Created by KO Huyn on 09/10/2023.
 */
class NativeAdHelper(
    private val activity: Activity,
    private val lifecycleOwner: LifecycleOwner,
    private val config: NativeAdConfig
) : AdsHelper<NativeAdConfig, NativeAdParam>(activity, lifecycleOwner, config) {
    private val nativeAdCallback = NativeAdCallback()
    private val preload = NativeAdPreload.getInstance()
    private val adNativeState: MutableStateFlow<AdNativeState> =
        MutableStateFlow(if (canRequestAds()) AdNativeState.None else AdNativeState.Fail)
    private val resumeCount: AtomicInteger = AtomicInteger(0)
    private var shimmerLayoutView: ShimmerFrameLayout? = null
    private var nativeContentView: FrameLayout? = null
    var adVisibility: AdOptionVisibility = AdOptionVisibility.GONE
    var nativeAd: ApNativeAd? = null
        private set
    var isEnablePreload: Boolean = false
        private set
    var preloadClientOption: NativeAdPreloadClientOption = NativeAdPreloadClientOption()
        private set

    init {
        registerAdListener(getDefaultCallback())
        lifecycleEventState.onEach {
            if (it == Lifecycle.Event.ON_CREATE) {
                if (!canRequestAds()) {
                    nativeContentView?.checkAdVisibility(false)
                    shimmerLayoutView?.checkAdVisibility(false)
                }
            }
            if (it == Lifecycle.Event.ON_RESUME) {
                if (!canShowAds() && isActiveState()) {
                    cancel()
                }
            }
        }.launchIn(lifecycleOwner.lifecycleScope)
        //Request when resume
        lifecycleEventState.debounce(300).onEach { event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeCount.incrementAndGet()
                logZ("Resume repeat ${resumeCount.get()} times")
            }
            if (event == Lifecycle.Event.ON_RESUME && resumeCount.get() > 1 && nativeAd != null && canRequestAds() && canReloadAd() && isActiveState()) {
                requestAds(NativeAdParam.Request)
            }
        }.launchIn(lifecycleOwner.lifecycleScope)
        //for action resume or init
        adNativeState
            .onEach { logZ("adNativeState(${it::class.java.simpleName})") }
            .launchIn(lifecycleOwner.lifecycleScope)

        adNativeState.onEach { adsParam ->
            handleShowAds(adsParam)
        }.launchIn(lifecycleOwner.lifecycleScope)
    }

    fun setShimmerLayoutView(shimmerLayoutView: ShimmerFrameLayout) = apply {
        kotlin.runCatching {
            this.shimmerLayoutView = shimmerLayoutView
            if (lifecycleOwner.lifecycle.currentState in Lifecycle.State.CREATED..Lifecycle.State.RESUMED) {
                if (!canRequestAds()) {
                    shimmerLayoutView.checkAdVisibility(false)
                }
            }
        }
    }

    fun setNativeContentView(nativeContentView: FrameLayout) = apply {
        kotlin.runCatching {
            this.nativeContentView = nativeContentView
            if (lifecycleOwner.lifecycle.currentState in Lifecycle.State.CREATED..Lifecycle.State.RESUMED) {
                if (!canRequestAds()) {
                    nativeContentView.checkAdVisibility(false)
                }
            }
        }
    }

    fun setEnablePreload(isEnable: Boolean) = apply {
        isEnablePreload = isEnable
    }

    fun setPreloadAdOption(option: NativeAdPreloadClientOption) = apply {
        this.preloadClientOption = option
    }

    private fun handleShowAds(adsParam: AdNativeState) {
        nativeContentView?.checkAdVisibility(adsParam !is AdNativeState.Cancel && canShowAds())
        shimmerLayoutView?.checkAdVisibility(adsParam is AdNativeState.Loading && nativeAd == null)
        when (adsParam) {
            is AdNativeState.Loaded -> {
                if (nativeContentView != null && shimmerLayoutView != null) {
                    AperoAd.getInstance().populateNativeAdView(
                        activity,
                        adsParam.adNative,
                        nativeContentView,
                        shimmerLayoutView
                    )
                }
                ensureEnablePreload { option ->
                    if (option.preloadAfterShow) {
                        if (preload.getNativeAdBuffer(config.idAds).isEmpty()) {
                            preload.preload(
                                activity,
                                config.idAds,
                                config.layoutId,
                                option.preloadBuffer
                            )
                        }
                    }
                }
            }

            else -> Unit
        }
    }

    private fun ensureEnablePreload(block: (option: NativeAdPreloadClientOption) -> Unit) {
        if (isEnablePreload) {
            block(preloadClientOption)
        }
    }

    @Deprecated("Using cancel()")
    fun resetState() {
        logZ("resetState()")
        cancel()
    }

    fun getAdNativeState(): StateFlow<AdNativeState> {
        return adNativeState.asStateFlow()
    }

    fun getNativeAdConfig(): NativeAdConfig {
        return config
    }

    private fun createNativeAds(activity: Activity) {
        if (canRequestAds()) {
            adNativeState.update { AdNativeState.Loading }
            AperoAd.getInstance().loadNativeAdResultCallback(
                activity,
                config.idAds,
                config.layoutId,
                nativeAdCallback.invokeListenerAdCallback()
            )
        }
    }

    private fun createOrGetAdPreload(activity: Activity) {
        if (isEnablePreload && preload.isPreloadAvailable(config.idAds)) {
            lifecycleOwner.lifecycleScope.launch {
                val nativeAd = preload.pollOrAwaitAdNative(config.idAds)
                if (nativeAd != null) {
                    if (preload.getNativeAdBuffer(config.idAds).isEmpty()) {
                        adNativeState.update { AdNativeState.Loading }
                    }
                    this@NativeAdHelper.nativeAd = nativeAd
                    adNativeState.emit(AdNativeState.Loaded(nativeAd))
                } else {
                    createNativeAds(activity)
                }
            }
        } else {
            createNativeAds(activity)
        }
    }


    private fun getDefaultCallback(): AperoAdCallback {
        return object : AperoAdCallback() {
            override fun onNativeAdLoaded(nativeAd: ApNativeAd) {
                super.onNativeAdLoaded(nativeAd)
                if (isActiveState()) {
                    this@NativeAdHelper.nativeAd = nativeAd
                    lifecycleOwner.lifecycleScope.launch {
                        adNativeState.emit(AdNativeState.Loaded(nativeAd))
                    }
                    logZ("onNativeAdLoaded")
                } else {
                    logInterruptExecute("onNativeAdLoaded")
                }
            }

            override fun onAdFailedToLoad(adError: ApAdError?) {
                super.onAdFailedToLoad(adError)
                if (isActiveState()) {
                    if (nativeAd == null) {
                        lifecycleOwner.lifecycleScope.launch {
                            adNativeState.emit(AdNativeState.Fail)
                        }
                    }
                    logZ("onAdFailedToLoad")
                } else {
                    logInterruptExecute("onAdFailedToLoad")
                }
            }
        }
    }

    override fun requestAds(param: NativeAdParam) {
        lifecycleOwner.lifecycleScope.launch {
            if (canRequestAds()) {
                logZ("requestAds($param)")
                when (param) {
                    is NativeAdParam.Request -> {
                        flagActive.compareAndSet(false, true)
                        createOrGetAdPreload(activity)
                    }

                    is NativeAdParam.Ready -> {
                        flagActive.compareAndSet(false, true)
                        nativeAd = param.nativeAd
                        adNativeState.emit(AdNativeState.Loaded(param.nativeAd))
                    }
                }
            } else {
                if (!isOnline() && nativeAd == null) {
                    cancel()
                }
            }
        }
    }

    override fun cancel() {
        logZ("cancel() called")
        flagActive.compareAndSet(true, false)
        lifecycleOwner.lifecycleScope.launch {
            adNativeState.emit(AdNativeState.Cancel)
        }
    }

    fun registerAdListener(adCallback: AperoAdCallback) {
        nativeAdCallback.registerAdListener(adCallback)
    }

    fun unregisterAdListener(adCallback: AperoAdCallback) {
        nativeAdCallback.unregisterAdListener(adCallback)
    }

    fun unregisterAllAdListener() {
        nativeAdCallback.unregisterAllAdListener()
    }

    private fun View.checkAdVisibility(isVisible: Boolean) {
        visibility = if (isVisible) View.VISIBLE
        else when (adVisibility) {
            AdOptionVisibility.GONE -> View.GONE
            AdOptionVisibility.INVISIBLE -> View.INVISIBLE
        }
    }
}
