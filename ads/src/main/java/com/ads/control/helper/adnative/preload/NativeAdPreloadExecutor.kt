package com.ads.control.helper.adnative.preload

import android.app.Activity
import android.util.Log
import androidx.annotation.IntRange
import androidx.annotation.LayoutRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ads.control.ads.AperoAd
import com.ads.control.ads.AperoAdCallback
import com.ads.control.ads.wrapper.ApAdError
import com.ads.control.ads.wrapper.ApNativeAd
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Created by KO Huyn on 12/12/2023.
 */

sealed class NativePreloadState {
    object None : NativePreloadState()
    object Start : NativePreloadState()
    data class Consume(val apNativeAd: ApNativeAd) : NativePreloadState()
    object Complete : NativePreloadState()
    object Error : NativePreloadState()
}

internal data class NativeAdPreloadParam(
    val idAd: String,
    val activity: Activity,
    @LayoutRes val layoutId: Int,
    @IntRange(from = 1, to = 10) val buffer: Int
)

internal class NativeAdPreloadExecutor(val param: NativeAdPreloadParam) {

    private val adPreloadState: MutableStateFlow<NativePreloadState> =
        MutableStateFlow(NativePreloadState.None)
    private val adPreloadLiveData: MutableLiveData<NativePreloadState> =
        MutableLiveData(NativePreloadState.None)

    private val queueNativeAd: ArrayDeque<ApNativeAd> = ArrayDeque()
    private val inProgress = AtomicBoolean(false)

    fun pollAdNative(): ApNativeAd? {
        return queueNativeAd.removeFirstOrNull().also {
            logD("POLL => $it")
            logSizeQueue()
        }
    }

    fun getAdNative(): ApNativeAd? {
        return queueNativeAd.firstOrNull().also {
            logD("GET => $it")
            logSizeQueue()
        }
    }

    suspend fun pollOrAwaitAdNative(): ApNativeAd? {
        return if (queueNativeAd.isEmpty()) {
            if (isInProgress()) {
                adPreloadState.map { state ->
                    when (state) {
                        is NativePreloadState.Consume, is NativePreloadState.Complete -> pollAdNative()
                        is NativePreloadState.None, is NativePreloadState.Start, is NativePreloadState.Error -> null
                    }
                }.firstOrNull()
            } else null
        } else {
            pollAdNative()
        }
    }

    suspend fun getOrAwaitAdNative(): ApNativeAd? {
        return if (queueNativeAd.isEmpty()) {
            if (isInProgress()) {
                adPreloadState.map { state ->
                    when (state) {
                        is NativePreloadState.Consume, is NativePreloadState.Complete -> getAdNative()
                        is NativePreloadState.None, is NativePreloadState.Start, is NativePreloadState.Error -> null
                    }
                }.firstOrNull()
            } else null
        } else {
            pollAdNative()
        }
    }

    fun isInProgress(): Boolean {
        return inProgress.get()
    }

    fun isPreloadAvailable(): Boolean {
        return isInProgress() || queueNativeAd.isNotEmpty()
    }

    fun getNativeAdBuffer(): List<ApNativeAd> {
        return queueNativeAd.toList()
    }

    private fun requestAd(action: (NativePreloadState) -> Unit) {
        if (inProgress.get()) return
        inProgress.set(true)
        action(NativePreloadState.Start)
        val counter = AtomicInteger(0)
        repeat(param.buffer) {
            AperoAd.getInstance().loadNativeAdResultCallback(param.activity,
                param.idAd,
                param.layoutId,
                object : AperoAdCallback() {
                    override fun onNativeAdLoaded(nativeAd: ApNativeAd) {
                        super.onNativeAdLoaded(nativeAd)
                        if (counter.get() <= param.buffer) {
                            queueNativeAd.addLast(nativeAd)
                            logSizeQueue()
                            action(NativePreloadState.Consume(nativeAd))
                            if (counter.incrementAndGet() == param.buffer) {
                                action(NativePreloadState.Complete)
                                inProgress.set(false)
                            }
                        }
                    }

                    override fun onAdFailedToLoad(adError: ApAdError?) {
                        super.onAdFailedToLoad(adError)
                        if (counter.get() <= param.buffer) {
                            if (counter.incrementAndGet() == param.buffer) {
                                action(NativePreloadState.Complete)
                                inProgress.set(false)
                            }
                        }
                    }
                })
        }
    }

    fun execute() {
        requestAd { state ->
            Log.d("${TAG}_STATE", "state execute =>> $state")
            adPreloadLiveData.postValue(state)
            adPreloadState.update { state }
        }
    }

    fun getAdPreloadState(): StateFlow<NativePreloadState> {
        return adPreloadState.asStateFlow()
    }

    fun getAdPreloadLiveData(): LiveData<NativePreloadState> {
        return adPreloadLiveData
    }

    fun release() {
        queueNativeAd.clear()
        adPreloadState.update { NativePreloadState.None }
        adPreloadLiveData.postValue(NativePreloadState.None)
    }

    private fun logD(message: String) {
        Log.d("${TAG}_INFO", messageLog(message))
    }

    private fun logSizeQueue() {
        logD("size of queue: ${queueNativeAd.size}")
    }

    private fun messageLog(message: String): String {
        return "[INFO] $message"
    }

    companion object {
        private const val TAG = "NativeAdPreload"
    }
}