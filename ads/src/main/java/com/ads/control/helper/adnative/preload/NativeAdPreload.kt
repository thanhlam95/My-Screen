package com.ads.control.helper.adnative.preload

import android.app.Activity
import androidx.annotation.LayoutRes
import com.ads.control.ads.wrapper.ApNativeAd
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Created by KO Huyn on 12/12/2023.
 */
class NativeAdPreload private constructor() {

    private val executors: HashMap<String, NativeAdPreloadExecutor> = hashMapOf()

    fun preload(activity: Activity, adId: String, @LayoutRes layoutId: Int, buffer: Int) {
        if (executors.containsKey(adId) && executors[adId]?.isInProgress() == true) return
        val param = NativeAdPreloadParam(
            idAd = adId,
            activity = activity,
            layoutId = layoutId,
            buffer = buffer
        )
        val executor = NativeAdPreloadExecutor(param)
        executors[param.idAd] = executor
        executor.execute()
    }

    fun preload(activity: Activity, adId: String, @LayoutRes layoutId: Int) {
        preload(activity, adId, layoutId, 1)
    }

    fun getAdPreloadState(adId: String): StateFlow<NativePreloadState> {
        return executors[adId]?.getAdPreloadState()
            ?: MutableStateFlow(NativePreloadState.None)
    }

    fun pollAdNative(adId: String): ApNativeAd? {
        return executors[adId]?.pollAdNative()
    }

    suspend fun pollOrAwaitAdNative(adId: String): ApNativeAd? {
        return executors[adId]?.pollOrAwaitAdNative()
    }

    fun getAdNative(adId: String): ApNativeAd? {
        return executors[adId]?.getAdNative()
    }

    suspend fun getOrAwaitAdNative(adId: String): ApNativeAd? {
        return executors[adId]?.getOrAwaitAdNative()
    }

    fun isPreloadAvailable(adId: String): Boolean {
        return executors[adId]?.isPreloadAvailable() == true
    }

    fun isPreloadInProcess(adId: String): Boolean {
        return executors[adId]?.isInProgress() == true
    }

    fun getNativeAdBuffer(adId: String): List<ApNativeAd> {
        return executors[adId]?.getNativeAdBuffer() ?: emptyList()
    }

    companion object {
        @Volatile
        private var _instance: NativeAdPreload? = null

        @JvmStatic
        @Synchronized
        fun getInstance(): NativeAdPreload {
            return synchronized(this) {
                _instance ?: NativeAdPreload().also { _instance = it }
            }
        }
    }
}