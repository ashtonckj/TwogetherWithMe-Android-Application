package com.ashtonckj.twogetherwithme.core.network

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class NetworkViewModel @Inject constructor(
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    val networkStatus: StateFlow<Boolean> = networkMonitor.isAvailable
}