package com.nisha.phishtrapx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nisha.phishtrapx.data.remote.model.ReconResponse
import com.nisha.phishtrapx.data.repository.ReconRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ReconViewModel : ViewModel() {

    private val repo = ReconRepository()

    private val _state = MutableStateFlow<ReconState>(ReconState.Empty)
    val state: StateFlow<ReconState> = _state

    fun recon(target: String) {
        viewModelScope.launch {
            try {
                _state.value = ReconState.Loading
                val response = repo.recon(target)
                _state.value = ReconState.Success(response)
            } catch (e: Exception) {
                _state.value = ReconState.Error(e.localizedMessage ?: "Unknown Error")
            }
        }
    }
}

sealed class ReconState {
    object Empty : ReconState()
    object Loading : ReconState()
    data class Success(val data: ReconResponse) : ReconState()
    data class Error(val message: String) : ReconState()
}