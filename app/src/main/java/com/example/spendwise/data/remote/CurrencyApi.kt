package com.example.spendwise.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface CurrencyApi {

    @GET("latest")
    suspend fun getLatestRates(
        @Query("from") baseCurrency: String
    ): CurrencyResponse
}