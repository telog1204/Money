package com.telog1204.kashikari.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telog1204.kashikari.data.RecordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.math.BigInteger

class MainViewModel(repository: RecordRepository) : ViewModel() {
    val balance: StateFlow<BigInteger> = repository.balance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BigInteger.ZERO)
}
