package com.example.spendwise.data.repository

import com.example.spendwise.data.remote.RetrofitClient

class CurrencyRepository {

    suspend fun getExchangeRate(
        from: String,
        to: String
    ): Result<Double> {

        return try {
            val response = RetrofitClient.currencyApi
                .getLatestRates(from)

            val rate = response.rates[to]
                ?: return Result.failure(
                    Exception("Currency rate not found")
                )

            Result.success(rate)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}