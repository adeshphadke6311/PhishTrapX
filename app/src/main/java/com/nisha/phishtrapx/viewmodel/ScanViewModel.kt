package com.nisha.phishtrapx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nisha.phishtrapx.data.remote.model.AnalyzeResponse
import com.nisha.phishtrapx.data.repository.ScanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ScanViewModel : ViewModel() {

    private val repo = ScanRepository()

    private val _state = MutableStateFlow<ScanState>(ScanState.Empty)
    val state: StateFlow<ScanState> = _state

    fun scan(url: String) {
        viewModelScope.launch {
            try {
                _state.value = ScanState.Loading
                val response: AnalyzeResponse = repo.scanUrl(url)
                _state.value = ScanState.Success(response)
            } catch (e: Exception) {
                _state.value = ScanState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}

sealed class ScanState {
    object Empty : ScanState()
    object Loading : ScanState()
    data class Success(val data: AnalyzeResponse) : ScanState()
    data class Error(val message: String) : ScanState()
}