package com.example.spendwise.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.repository.CurrencyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CurrencyState {
    data object Idle : CurrencyState
    data object Loading : CurrencyState
    data class Success(val convertedAmount: Double) : CurrencyState
    data class Error(val message: String) : CurrencyState
}

class CurrencyViewModel : ViewModel() {

    private val repository = CurrencyRepository()

    private val _currencyState =
        MutableStateFlow<CurrencyState>(CurrencyState.Idle)

    val currencyState: StateFlow<CurrencyState> =
        _currencyState.asStateFlow()

    fun convertCurrency(
        amount: Double,
        from: String,
        to: String
    ) {

        viewModelScope.launch {

            _currencyState.value = CurrencyState.Loading

            val result = repository.getExchangeRate(from, to)

            _currencyState.value = result.fold(
                onSuccess = { rate ->
                    CurrencyState.Success(amount * rate)
                },
                onFailure = {
                    CurrencyState.Error(
                        it.message ?: "Conversion failed"
                    )
                }
            )
        }
    }
}