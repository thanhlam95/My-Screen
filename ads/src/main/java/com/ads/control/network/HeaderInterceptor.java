package com.ads.control.network;

import androidx.annotation.NonNull;

import com.ads.control.BuildConfig;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class HeaderInterceptor implements Interceptor {
    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request.Builder requestBuilder = chain.request().newBuilder();
        requestBuilder.addHeader("Content-Type", "application/json");
        requestBuilder.addHeader("X-Api-Key", BuildConfig.CURRENCY_API_KEY);
        return chain.proceed(requestBuilder.build());
    }
}
