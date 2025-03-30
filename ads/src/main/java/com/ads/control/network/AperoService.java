package com.ads.control.network;

import com.ads.control.model.ConvertCurrencyResponseModel;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Query;

public interface AperoService {
    @GET("/v1/convertcurrency")
    @Headers({"Accept: application/json", "Content-Type: application/json"})
    Call<ConvertCurrencyResponseModel> getAmountBySpecifyCurrency(
            @Query("have") String sourceCurrency,
            @Query("want") String targetCurrency,
            @Query("amount") double amount
    );
}
