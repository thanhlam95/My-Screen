package com.casttv.api

import android.util.Log
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.ANRequest
import com.casttv.modle.GitResponse
import com.rxandroidnetworking.RxANRequest
import com.rxandroidnetworking.RxAndroidNetworking
import rx.Observable
import rx.android.schedulers.AndroidSchedulers
import rx.schedulers.Schedulers
import javax.inject.Inject 

fun <T> Observable<T>.runOnMain(): Observable<T> {
    return subscribeOn(Schedulers.io())
        .observeOn(AndroidSchedulers.mainThread())
}

fun ApiEndPoint.postRequest(): RxANRequest.PostRequestBuilder {
    return RxAndroidNetworking.post(url())
        .addHeaders("Content-Type", "application/json")
}

fun ApiEndPoint.getRequest(): RxANRequest.GetRequestBuilder {
    Log.d("ABC", url())
    return RxAndroidNetworking.get(url())
        .addHeaders("Content-Type", "application/json")
}

fun <T> RxANRequest.PostRequestBuilder.get(clazz: Class<T>): rx.Observable<T>? {
    return this.build()
        .getObjectObservable(clazz)
}

fun <T> RxANRequest.GetRequestBuilder.get(clazz: Class<T>): rx.Observable<T>? {
    return this.build()
        .getObjectObservable(clazz)
}


enum class ApiEndPoint(private val url: String) {

    GetRepoGit("search/repositories"),
    GetReHome("Home");

    fun url(): String {
        return "https://api.github.com/$url"
    }

}

class ApiHelper @Inject constructor() : IApiHelper {
    override fun getRepoGit(): Observable<GitResponse>? {
        return ApiEndPoint.GetRepoGit.getRequest()
            .addQueryParameter("q", "trending")
            .addQueryParameter("sort", "stars")
            .get(GitResponse::class.java)
    }
}